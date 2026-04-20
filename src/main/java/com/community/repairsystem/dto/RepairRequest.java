package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class RepairRequest {
    private String title;
    private String description;
    private String location;

    // 确保有无参构造函数
    public RepairRequest() {}

    // 可选：添加全参构造函数
    public RepairRequest(String title, String description, String location) {
        this.title = title;
        this.description = description;
        this.location = location;
    }
}