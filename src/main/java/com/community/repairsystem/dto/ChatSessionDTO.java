package com.community.repairsystem.dto;

import lombok.Data;
import java.util.List;

@Data
public class ChatSessionDTO {
    private RepairDTO repair;
    private UserDTO otherUser;
    private List<ChatMessageDTO> messages;
    private long unreadCount;

    public ChatSessionDTO(RepairDTO repair, UserDTO otherUser, List<ChatMessageDTO> messages, long unreadCount) {
        this.repair = repair;
        this.otherUser = otherUser;
        this.messages = messages;
        this.unreadCount = unreadCount;
    }
}