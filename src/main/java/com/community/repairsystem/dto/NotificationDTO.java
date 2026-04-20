package com.community.repairsystem.dto;

import com.community.repairsystem.entity.Notification;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Long id;
    private UserDTO user;
    private String title;
    private String content;
    private Notification.NotificationType type;
    private Notification.NotificationStatus status;
    private Long relatedId;
    private LocalDateTime createTime;

    public static NotificationDTO fromEntity(Notification notification) {
        if (notification == null) {
            return null;
        }
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setUser(UserDTO.fromEntitySafe(notification.getUser()));
        dto.setTitle(notification.getTitle());
        dto.setContent(notification.getContent());
        dto.setType(notification.getType());
        dto.setStatus(notification.getStatus());
        dto.setRelatedId(notification.getRelatedId());
        dto.setCreateTime(notification.getCreateTime());
        return dto;
    }
}