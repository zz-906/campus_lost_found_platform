package com.campuslostfoundplatform.service;

import com.campuslostfoundplatform.dto.*;
import com.campuslostfoundplatform.entity.Message;
import com.campuslostfoundplatform.entity.User;
import com.campuslostfoundplatform.repository.MessageRepository;
import com.campuslostfoundplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final UserService userService;

    @Autowired
    public MessageService(MessageRepository messageRepository, UserRepository userRepository, EmailService emailService, UserService userService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.userService = userService;
    }

    @Transactional
    public MessageResponseDto sendMessage(MessageRequestDto requestDto) {
        User sender = userService.getCurrentAuthenticatedUser();
        User receiver = userRepository.findById(requestDto.getReceiverId())
                .orElseThrow(() -> new IllegalArgumentException("Receiver user not found"));

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Cannot send message to yourself.");
        }

        Message message = new Message(null, sender, receiver, requestDto.getContent(), LocalDateTime.now(), false);
        Message savedMessage = messageRepository.save(message);

        emailService.sendPrivateMessageNotification(receiver.getEmail(), sender.getUsername());

        return convertToDto(savedMessage);
    }

    // ======================================================
    // == (NEW) 这里是新添加的方法 (This is the newly added method) ==
    // ======================================================
    /**
     * 发送系统消息，允许指定发送方
     * @param sender 发送者 (例如 admin 用户)
     * @param receiver 接收者
     * @param content 消息内容
     */
    @Transactional
    public void sendSystemMessage(User sender, User receiver, String content) {
        if (sender == null || receiver == null) {
            // 在生产环境中，这里最好用日志记录错误
            System.err.println("Sender or receiver cannot be null for a system message.");
            return;
        }

        Message message = new Message(null, sender, receiver, content, LocalDateTime.now(), false);
        messageRepository.save(message);

        // 匹配成功的站内信通知，通常不需要再额外发送邮件提醒，所以这里注释掉了。
        // 如果您希望用户收到关于“您有一封新站内信”的邮件提醒，可以取消下面的注释。
        // emailService.sendPrivateMessageNotification(receiver.getEmail(), sender.getUsername());
    }
    // ======================================================

    @Transactional
    public List<MessageResponseDto> getConversation(Long otherUserId) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() -> new IllegalArgumentException("Other user not found"));

        // 在查看对话时，自动将对方发来的未读消息标记为已读
        messageRepository.markMessagesAsReadFromSender(currentUser, otherUser);

        List<Message> conversation = messageRepository.findConversationBetweenUsers(currentUser, otherUser);

        return conversation.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public long getUnreadMessageCount() {
        User currentUser = userService.getCurrentAuthenticatedUser();
        return messageRepository.countByReceiverAndIsReadFalse(currentUser);
    }

    /**
     * 获取当前用户的所有对话列表的业务逻辑
     */
    @Transactional(readOnly = true)
    public List<ConversationDto> getConversations() {
        User currentUser = userService.getCurrentAuthenticatedUser();

        List<Message> allMessages = messageRepository.findAllBySenderOrReceiverOrderBySentAtDesc(currentUser, currentUser);

        Map<Long, ConversationDto> conversationMap = new LinkedHashMap<>();

        for (Message message : allMessages) {
            User otherUser = message.getSender().getId().equals(currentUser.getId()) ? message.getReceiver() : message.getSender();

            // 如果这个对话还没被处理过，就处理它
            if (!conversationMap.containsKey(otherUser.getId())) {
                OtherUserDto otherUserDto = new OtherUserDto(otherUser.getId(), otherUser.getUsername());
                LastMessageDto lastMessageDto = new LastMessageDto(message.getContent(), message.getSentAt());
                long unreadCount = messageRepository.countByReceiverAndSenderAndIsReadFalse(currentUser, otherUser);

                conversationMap.put(otherUser.getId(), new ConversationDto(otherUserDto, lastMessageDto, unreadCount));
            }
        }

        return new ArrayList<>(conversationMap.values());
    }

    /**
     * 将与指定用户的对话标记为已读的业务逻辑
     */
    @Transactional
    public void markConversationAsRead(Long otherUserId) {
        User currentUser = userService.getCurrentAuthenticatedUser();
        User otherUser = userService.findUserById(otherUserId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + otherUserId));

        messageRepository.markMessagesAsReadFromSender(currentUser, otherUser);
    }

    private MessageResponseDto convertToDto(Message message) {
        return new MessageResponseDto(
                message.getId(),
                message.getSender().getId(),
                message.getSender().getUsername(),
                message.getReceiver().getId(),
                message.getReceiver().getUsername(),
                message.getContent(),
                message.getSentAt(),
                message.getIsRead()
        );
    }
}