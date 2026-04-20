package com.community.repairsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 接收通知的用户

    @Column(nullable = false, length = 200)
    private String title; // 通知标题

    @Column(columnDefinition = "TEXT")
    private String content; // 通知内容

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type; // 通知类型

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.UNREAD; // 通知状态

    @Column(name = "related_id")
    private Long relatedId; // 关联的业务ID（如报修ID）

    @Column(name = "create_time", nullable = false)
    private LocalDateTime createTime = LocalDateTime.now(); // 设置默认值

    // 通知类型枚举
    public enum NotificationType {
        REPAIR_CREATED,     // 报修创建
        REPAIR_APPROVED,    // 报修审批通过
        REPAIR_REJECTED,    // 报修审批拒绝
        REPAIR_STARTED,     // 开始维修
        REPAIR_COMPLETED,   // 维修完成
        REPAIR_ASSIGNED,    // 报修分配
        CHAT_MESSAGE,       // 新消息
        SYSTEM_ANNOUNCEMENT, // 系统公告
        REPAIR_DELETED //删除
    }

    // 通知状态枚举
    public enum NotificationStatus {
        UNREAD, // 未读
        READ    // 已读
    }

    // 无参构造函数
    public Notification() {}

    // 方便创建对象的构造函数
    public Notification(User user, String title, String content, NotificationType type, Long relatedId) {
        this.user = user;
        this.title = title;
        this.content = content;
        this.type = type;
        this.relatedId = relatedId;
        this.status = NotificationStatus.UNREAD;
        this.createTime = LocalDateTime.now();
    }
}