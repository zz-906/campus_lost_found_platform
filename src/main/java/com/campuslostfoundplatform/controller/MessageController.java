package com.campuslostfoundplatform.controller;

import com.campuslostfoundplatform.dto.ConversationDto; // 导入新的DTO
import com.campuslostfoundplatform.dto.MessageRequestDto;
import com.campuslostfoundplatform.dto.MessageResponseDto;
import com.campuslostfoundplatform.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
@PreAuthorize("isAuthenticated()") // 将认证要求统一提到类级别，更简洁
public class MessageController {

    private final MessageService messageService;

    @Autowired
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // === 新增接口开始 ===

    /**
     * API: 获取当前登录用户的所有对话列表
     */
    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDto>> getConversations() {
        List<ConversationDto> conversations = messageService.getConversations();
        return ResponseEntity.ok(conversations);
    }

    /**
     * API: 将与otherUserId的对话标记为已读
     */
    @PutMapping("/read/{otherUserId}")
    public ResponseEntity<Void> markConversationAsRead(@PathVariable Long otherUserId) {
        messageService.markConversationAsRead(otherUserId);
        return ResponseEntity.noContent().build(); // 成功，返回204 No Content状态码
    }

    // === 新增接口结束 ===


    // === 以下是原有的接口 ===

    @PostMapping
    public ResponseEntity<MessageResponseDto> sendMessage(@Valid @RequestBody MessageRequestDto requestDto) {
        MessageResponseDto responseDto = messageService.sendMessage(requestDto);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<List<MessageResponseDto>> getConversation(@PathVariable Long otherUserId) {
        List<MessageResponseDto> conversation = messageService.getConversation(otherUserId);
        return ResponseEntity.ok(conversation);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadMessageCount() {
        long count = messageService.getUnreadMessageCount();
        return ResponseEntity.ok(count);
    }
}