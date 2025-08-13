package com.campuslostfoundplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversationDto {
    private OtherUserDto otherUser;
    private LastMessageDto lastMessage;
    private long unreadCount;
}