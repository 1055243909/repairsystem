package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class AiChatRequest {
    private Long userId;
    private String userRole;
    private String userName;
    private String message;
}

