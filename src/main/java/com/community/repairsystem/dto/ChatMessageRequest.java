package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class ChatMessageRequest {
    private Long repairId;
    private Long receiverId;
    private String content;
}