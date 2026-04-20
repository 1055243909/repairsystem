package com.community.repairsystem.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repair_id", nullable = false)
    private Repair repair; // 关联的报修单

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender; // 发送者

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver; // 接收者

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content; // 消息内容

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageStatus status = MessageStatus.UNREAD; // 消息状态

    @Column(name = "send_time", nullable = false)
    private LocalDateTime sendTime; // 发送时间

    @PrePersist
    protected void onCreate() {
        sendTime = LocalDateTime.now();
    }

    public enum MessageStatus {
        UNREAD, // 未读
        READ    // 已读
    }

    // 无参构造函数
    public ChatMessage() {}

    // 方便创建对象的构造函数
    public ChatMessage(Repair repair, User sender, User receiver, String content) {
        this.repair = repair;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.status = MessageStatus.UNREAD;
        this.sendTime = LocalDateTime.now(); // 确保时间被设置
    }
}