package com.community.repairsystem.service;

import com.community.repairsystem.dto.NotificationDTO;
import com.community.repairsystem.dto.NotificationRequest;
import com.community.repairsystem.dto.NotificationStatsDTO;
import com.community.repairsystem.entity.Notification;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.repository.NotificationRepository;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    // 创建通知
    public NotificationDTO createNotification(NotificationRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        Notification notification = new Notification(
                user,
                request.getTitle(),
                request.getContent(),
                request.getType(),
                request.getRelatedId()
        );

        Notification savedNotification = notificationRepository.save(notification);
        return NotificationDTO.fromEntity(savedNotification);
    }

    // 为用户创建通知（简化方法）
    public NotificationDTO createNotificationForUser(Long userId, String title, String content,
                                                     Notification.NotificationType type, Long relatedId) {
        NotificationRequest request = new NotificationRequest();
        request.setUserId(userId);
        request.setTitle(title);
        request.setContent(content);
        request.setType(type);
        request.setRelatedId(relatedId);

        return createNotification(request);
    }

    // 获取用户的所有通知
    @Transactional(readOnly = true)
    public List<NotificationDTO> getUserNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        List<Notification> notifications = notificationRepository.findByUserOrderByCreateTimeDesc(user);
        return notifications.stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取用户的未读通知
    @Transactional(readOnly = true)
    public List<NotificationDTO> getUserUnreadNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        List<Notification> notifications = notificationRepository.findByUserAndStatusOrderByCreateTimeDesc(
                user, Notification.NotificationStatus.UNREAD);
        return notifications.stream()
                .map(NotificationDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取通知统计信息
    @Transactional(readOnly = true)
    public NotificationStatsDTO getUserNotificationStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        long totalCount = notificationRepository.findByUserOrderByCreateTimeDesc(user).size();
        long unreadCount = notificationRepository.countByUserAndStatus(user, Notification.NotificationStatus.UNREAD);

        return new NotificationStatsDTO(totalCount, unreadCount);
    }

    // 标记通知为已读
    public void markAsRead(Long notificationId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("通知不存在"));

        // 验证通知属于该用户
        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此通知");
        }

        notification.setStatus(Notification.NotificationStatus.READ);
        notificationRepository.save(notification);
    }

    // 标记所有通知为已读
    public void markAllAsRead(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        List<Notification> unreadNotifications = notificationRepository.findByUserAndStatusOrderByCreateTimeDesc(
                user, Notification.NotificationStatus.UNREAD);

        for (Notification notification : unreadNotifications) {
            notification.setStatus(Notification.NotificationStatus.READ);
        }

        notificationRepository.saveAll(unreadNotifications);
    }

    // 删除通知
    public void deleteNotification(Long notificationId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("通知不存在"));

        // 验证通知属于该用户
        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此通知");
        }

        notificationRepository.delete(notification);
    }

    // 清空用户的所有已读通知
    public void clearReadNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        notificationRepository.deleteByUserAndStatus(user, Notification.NotificationStatus.READ);
    }
    // 根据ID获取通知
    @Transactional(readOnly = true)
    public Notification getNotificationById(Long notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("通知不存在"));
    }
}