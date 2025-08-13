package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.entity.Match;
import com.campuslostfoundplatform.entity.User;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${spring.mail.properties.mail.smtp.from-personal:校园失物招领平台}")
    private String senderPersonal;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * 发送匹配成功通知邮件
     */
    @Async // 异步执行，避免阻塞主线程
    public void sendMatchNotification(Match match) {
        User lostItemUser = match.getLostItem().getUser();
        User foundItemUser = match.getFoundItem().getUser();

        // 向失物发布者发送通知
        if (lostItemUser != null && lostItemUser.getEmail() != null) {
            String subject = "【校园失物招领】您的失物可能有匹配项！";
            String content = String.format(
                    "尊敬的 %s 用户：<br><br>" +
                            "您发布的失物“<b>%s</b>”可能找到了匹配项！<br>" +
                            "一个拾物“<b>%s</b>”与您的物品高度相似（匹配分数: %.2f）。<br><br>" +
                            "请尽快登录平台查看详情并联系对方。<br><br>" +
                            "校园失物招领平台",
                    lostItemUser.getUsername(),
                    match.getLostItem().getItemName(),
                    match.getFoundItem().getItemName(),
                    match.getMatchScore()
            );
            sendEmail(lostItemUser.getEmail(), subject, content);
        }

        // 向拾物发布者发送通知
        if (foundItemUser != null && foundItemUser.getEmail() != null) {
            String subject = "【校园失物招领】您的拾物可能有匹配项！";
            String content = String.format(
                    "尊敬的 %s 用户：<br><br>" +
                            "您发布的拾物“<b>%s</b>”可能找到了匹配项！<br>" +
                            "一个失物“<b>%s</b>”与您的物品高度相似（匹配分数: %.2f）。<br><br>" +
                            "请尽快登录平台查看详情并联系对方。<br><br>" +
                            "校园失物招领平台",
                    foundItemUser.getUsername(),
                    match.getFoundItem().getItemName(),
                    match.getLostItem().getItemName(),
                    match.getMatchScore()
            );
            sendEmail(foundItemUser.getEmail(), subject, content);
        }
    }

    /**
     * 发送私信通知邮件
     */
    @Async
    public void sendPrivateMessageNotification(String recipientEmail, String senderUsername) {
        String subject = "【校园失物招领】您收到一条新私信！";
        String content = String.format(
                "尊敬的用户：<br><br>" +
                        "您收到来自用户 <b>%s</b> 的一条新私信。<br><br>" +
                        "请登录平台查看并回复。<br><br>" +
                        "校园失物招领平台",
                senderUsername
        );
        sendEmail(recipientEmail, subject, content);
    }

    /**
     * 实际发送邮件的私有方法
     */
    private void sendEmail(String to, String subject, String content) {
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(senderEmail, senderPersonal);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true); // true表示支持HTML

            mailSender.send(message);
            System.out.println("邮件发送成功至: " + to);
        } catch (MessagingException | UnsupportedEncodingException | MailException e) {
            System.err.println("邮件发送失败至: " + to + ", 错误: " + e.getMessage());
        }
    }
}