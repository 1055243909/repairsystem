package com.community.repairsystem.repository;

import com.community.repairsystem.entity.Notification;
import com.community.repairsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 根据用户ID获取通知，按创建时间倒序排列
    List<Notification> findByUserOrderByCreateTimeDesc(User user);

    // 根据用户ID和状态获取通知
    List<Notification> findByUserAndStatusOrderByCreateTimeDesc(User user, Notification.NotificationStatus status);

    // 根据用户ID和类型获取通知
    List<Notification> findByUserAndTypeOrderByCreateTimeDesc(User user, Notification.NotificationType type);

    // 统计用户的未读通知数量
    long countByUserAndStatus(User user, Notification.NotificationStatus status);

    // 根据关联ID获取通知
    List<Notification> findByRelatedId(Long relatedId);

    // 根据用户和状态删除通知
    void deleteByUserAndStatus(User user, Notification.NotificationStatus status);
}