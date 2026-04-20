package com.community.repairsystem.enums;

public enum RepairStatus {
    PENDING,       // 待审批（居民提交后）
    APPROVED,      // 已批准（管理员审批通过）
    REJECTED,      // 已拒绝（管理员审批不通过）
    IN_PROGRESS,   // 维修中（维修工开始处理）
    COMPLETED,     // 已完成（维修工处理完毕）
    CANCELLED      // 已取消
}