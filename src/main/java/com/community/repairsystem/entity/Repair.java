package com.community.repairsystem.entity;

import com.community.repairsystem.enums.RepairStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "repairs")
@Data
public class Repair {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title; // 报修标题

    @Column(columnDefinition = "TEXT")
    private String description; // 报修详细描述

    @Column(nullable = false)
    private String location; // 报修地点

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RepairStatus status = RepairStatus.PENDING; // 默认状态为待审批

    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime; // 报修创建时间

    @Column(name = "update_time")
    private LocalDateTime updateTime; // 状态更新时间

    // 关联报修居民（多对一）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resident_id", nullable = false)
    private User resident;

    // 关联处理维修工（多对一，可为空）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id")
    private User worker;

    private String adminRemark; // 管理员审批备注
    private String workerRemark; // 维修工处理备注

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }

    // 无参构造函数
    public Repair() {
    }

    // 方便创建报修对象的构造函数
    public Repair(String title, String description, String location, User resident) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.resident = resident;
        this.status = RepairStatus.PENDING;
    }
}