package com.community.repairsystem.dto;

import com.community.repairsystem.entity.Notification;
import lombok.Data;

@Data
public class NotificationRequest {
    private Long userId;
    private String title;
    private String content;
    private Notification.NotificationType type;
    private Long relatedId;
}