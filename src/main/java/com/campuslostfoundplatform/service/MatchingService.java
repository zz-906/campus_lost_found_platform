package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.entity.FoundItem;
import com.campuslostfoundplatform.entity.LostItem;
import com.campuslostfoundplatform.entity.Match;
import com.campuslostfoundplatform.entity.User; // <-- (MODIFIED) 导入 User 实体
import com.campuslostfoundplatform.repository.FoundItemRepository;
import com.campuslostfoundplatform.repository.LostItemRepository;
import com.campuslostfoundplatform.repository.MatchRepository;
import com.campuslostfoundplatform.repository.UserRepository; // <-- (MODIFIED) 导入 UserRepository
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class MatchingService {

    private final MatchRepository matchRepository;
    private final LostItemRepository lostItemRepository;
    private final FoundItemRepository foundItemRepository;
    private final EmailService emailService;
    private final MessageService messageService; // <-- (MODIFIED) 添加 MessageService 依赖
    private final UserRepository userRepository; // <-- (MODIFIED) 添加 UserRepository 依赖

    @Autowired
    public MatchingService(MatchRepository matchRepository,
                           LostItemRepository lostItemRepository,
                           FoundItemRepository foundItemRepository,
                           EmailService emailService,
                           MessageService messageService,      // <-- (MODIFIED) 注入 MessageService
                           UserRepository userRepository) {    // <-- (MODIFIED) 注入 UserRepository
        this.matchRepository = matchRepository;
        this.lostItemRepository = lostItemRepository;
        this.foundItemRepository = foundItemRepository;
        this.emailService = emailService;
        this.messageService = messageService;      // <-- (MODIFIED) 初始化
        this.userRepository = userRepository;      // <-- (MODIFIED) 初始化
    }

    public void matchNewLostItem(LostItem newLostItem) {
        List<FoundItem> allFoundItems = foundItemRepository.findByIsReturnedFalse();
        for (FoundItem foundItem : allFoundItems) {
            Optional<Match> existingMatch = matchRepository.findByLostItemAndFoundItem(newLostItem, foundItem);
            if (existingMatch.isEmpty()) {
                double score = calculateMatchScore(newLostItem, foundItem);
                if (score >= 50.0) {
                    saveMatch(newLostItem, foundItem, score, "New lost item matched with existing found item");
                }
            }
        }
    }

    public void matchNewFoundItem(FoundItem newFoundItem) {
        List<LostItem> allLostItems = lostItemRepository.findByIsFoundFalse();
        for (LostItem lostItem : allLostItems) {
            Optional<Match> existingMatch = matchRepository.findByLostItemAndFoundItem(lostItem, newFoundItem);
            if (existingMatch.isEmpty()) {
                double score = calculateMatchScore(lostItem, newFoundItem);
                if (score >= 50.0) {
                    saveMatch(lostItem, newFoundItem, score, "New found item matched with existing lost item");
                }
            }
        }
    }

    private double calculateMatchScore(LostItem lostItem, FoundItem foundItem) {
        double totalScore = 0;

        System.out.println(String.format(
                "\n--- Calculating Match Score: [%s](Lost) vs [%s](Found) ---",
                lostItem.getItemName(), foundItem.getItemName()
        ));

        // 1. Name Similarity (Levenshtein Distance) - Max 40 points
        String lostName = lostItem.getItemName() != null ? lostItem.getItemName().toLowerCase() : "";
        String foundName = foundItem.getItemName() != null ? foundItem.getItemName().toLowerCase() : "";

        int distance = levenshteinDistance(lostName, foundName);
        int maxLength = Math.max(lostName.length(), foundName.length());
        double nameSimilarity = (maxLength > 0) ? (1.0 - (double) distance / maxLength) : 0;
        double nameScore = nameSimilarity * 40;
        totalScore += nameScore;
        System.out.println(String.format(
                "    - Name Score: %.2f (Similarity: %.2f, Levenshtein Distance: %d)",
                nameScore, nameSimilarity, distance
        ));

        // 2. Category Matching - Max 20 points
        double categoryScore = 0;
        if (lostItem.getCategory() != null && foundItem.getCategory() != null &&
                lostItem.getCategory().equalsIgnoreCase(foundItem.getCategory())) {
            categoryScore = 20;
        }
        totalScore += categoryScore;
        System.out.println(String.format(
                "    - Category Score: %.2f (Match: %b)",
                categoryScore, (categoryScore > 0)
        ));

        // 3. Geospatial Matching (Haversine Distance) - Max 25 points
        double geospatialScore = 0;
        if (lostItem.getLatitude() != null && lostItem.getLongitude() != null &&
                foundItem.getLatitude() != null && foundItem.getLongitude() != null) {
            double distanceKm = calculateHaversineDistance(
                    lostItem.getLatitude(), lostItem.getLongitude(),
                    foundItem.getLatitude(), foundItem.getLongitude()
            );
            if (distanceKm < 0.5) {
                geospatialScore = 25;
            } else if (distanceKm < 1) {
                geospatialScore = 20;
            } else if (distanceKm < 2) {
                geospatialScore = 15;
            } else if (distanceKm < 5) {
                geospatialScore = 10;
            } else {
                geospatialScore = 0;
            }
            System.out.println(String.format(
                    "    - Geospatial Score: %.2f (Distance: %.2f km)",
                    geospatialScore, distanceKm
            ));
        } else {
            String lostLocation = Optional.ofNullable(lostItem.getLostLocation()).orElse("").toLowerCase();
            String foundLocation = Optional.ofNullable(foundItem.getFoundLocation()).orElse("").toLowerCase();
            if (!lostLocation.isEmpty() && !foundLocation.isEmpty()) {
                if (lostLocation.contains(foundLocation) || foundLocation.contains(lostLocation)) {
                    geospatialScore = 5;
                }
            }
            System.out.println(String.format(
                    "    - Geospatial Score (Fallback): %.2f (Location String Match: %b)",
                    geospatialScore, (geospatialScore > 0)
            ));
        }
        totalScore += geospatialScore;


        // 4. Time Proximity - Max 10 points
        double timeScore = 0;
        if (lostItem.getLostTime() != null && foundItem.getFoundTime() != null) {
            long minutesDiff = Math.abs(Duration.between(lostItem.getLostTime(), foundItem.getFoundTime()).toMinutes());
            if (minutesDiff <= 60) {
                timeScore = 10;
            } else if (minutesDiff <= 24 * 60) {
                timeScore = 7;
            } else if (minutesDiff <= 7 * 24 * 60) {
                timeScore = 3;
            } else {
                timeScore = 0;
            }
            System.out.println(String.format(
                    "    - Time Score: %.2f (Minutes Difference: %d)",
                    timeScore, minutesDiff
            ));
        } else {
            System.out.println("    - Time Score: 0.00 (Missing time data)");
        }
        totalScore += timeScore;

        // 5. Description Keyword Matching - Max 5 points
        double descriptionScore = 0;
        String lostDesc = Optional.ofNullable(lostItem.getDescription()).orElse("").toLowerCase();
        String foundDesc = Optional.ofNullable(foundItem.getDescription()).orElse("").toLowerCase();
        if (!lostDesc.isEmpty() && !foundDesc.isEmpty()) {
            if (lostDesc.contains(foundName) || foundDesc.contains(lostName)) {
                descriptionScore = 3;
            }
            if (lostDesc.contains("手机") && foundDesc.contains("手机")) {
                descriptionScore = Math.max(descriptionScore, 5);
            }
            if (lostDesc.contains("钥匙") && foundDesc.contains("钥匙")) {
                descriptionScore = Math.max(descriptionScore, 5);
            }
        }
        totalScore += descriptionScore;
        System.out.println(String.format(
                "    - Description Score: %.2f",
                descriptionScore
        ));

        System.out.println(String.format(
                "    --- Total Match Score: %.2f ---\n",
                totalScore
        ));

        return Math.min(totalScore, 100);
    }

    private int levenshteinDistance(String s1, String s2) {
        if (s1 == null || s1.isEmpty()) return s2 == null ? 0 : s2.length();
        if (s2 == null || s2.isEmpty()) return s1.length();

        int[] costs = new int[s2.length() + 1];
        for (int j = 0; j <= s2.length(); j++) {
            costs[j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            costs[0] = i;
            int lastValue = i - 1;
            for (int j = 1; j <= s2.length(); j++) {
                int currentValue = costs[j];
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    costs[j] = lastValue;
                } else {
                    costs[j] = Math.min(Math.min(currentValue, costs[j - 1]), lastValue) + 1;
                }
                lastValue = currentValue;
            }
        }
        return costs[s2.length()];
    }

    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    // ======================================================
    // == (MODIFIED) 方法已被重写 (This method has been rewritten) ==
    // ======================================================
    private void saveMatch(LostItem lostItem, FoundItem foundItem, double score, String reason) {
        Match match = new Match();
        match.setLostItem(lostItem);
        match.setFoundItem(foundItem);
        match.setMatchScore(score);
        match.setMatchReason(reason);
        match.setMatchTime(LocalDateTime.now());
        match.setIsNotified(false);
        Match savedMatch = matchRepository.save(match);

        System.out.println("Detected match: " + lostItem.getItemName() + " and " + foundItem.getItemName() + ", Score: " + score);

        // 1. (新) 发送站内信通知
        sendInAppMatchNotifications(savedMatch);

        // 2. (旧) 发送邮件通知
        emailService.sendMatchNotification(savedMatch);

        // 3. 将匹配项标记为已通知 (代表站内信和邮件都已处理)
        markMatchAsNotified(savedMatch.getId());
    }

    // ======================================================
    // == (NEW) 这里是新添加的辅助方法 (This is the newly added helper method) ==
    // ======================================================
    private void sendInAppMatchNotifications(Match match) {
        User adminSender = userRepository.findByUsername("admin")
                .orElseThrow(() -> new IllegalStateException("System user 'admin' not found in the database. Please ensure an admin user exists."));

        User lostItemUser = match.getLostItem().getUser();
        User foundItemUser = match.getFoundItem().getUser();

        String messageToLostUser = String.format(
                "【系统通知】你好，用户 %s 发布的招领帖「%s」似乎与你丢失的「%s」相匹配，请及时联系对方确认。",
                foundItemUser.getUsername(),
                match.getFoundItem().getItemName(),
                match.getLostItem().getItemName()
        );
        messageService.sendSystemMessage(adminSender, lostItemUser, messageToLostUser);

        String messageToFoundUser = String.format(
                "【系统通知】你好，你发布的招领帖「%s」已成功匹配到用户 %s 丢失的物品「%s」，请留意对方可能发来的消息。",
                match.getFoundItem().getItemName(),
                lostItemUser.getUsername(),
                match.getLostItem().getItemName()
        );
        messageService.sendSystemMessage(adminSender, foundItemUser, messageToFoundUser);

        System.out.println("Successfully sent in-app match notifications to " + lostItemUser.getUsername() + " and " + foundItemUser.getUsername());
    }

    public List<Match> getUnnotifiedMatches() {
        return matchRepository.findByIsNotifiedFalse();
    }

    public Optional<Match> markMatchAsNotified(Long matchId) {
        return matchRepository.findById(matchId).map(match -> {
            match.setIsNotified(true);
            return matchRepository.save(match);
        });
    }

    public MatchRepository getMatchRepository() {
        return matchRepository;
    }
}