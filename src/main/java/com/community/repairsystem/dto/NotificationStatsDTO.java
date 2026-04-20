package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class NotificationStatsDTO {
    private long totalCount;
    private long unreadCount;

    public NotificationStatsDTO(long totalCount, long unreadCount) {
        this.totalCount = totalCount;
        this.unreadCount = unreadCount;
    }
}