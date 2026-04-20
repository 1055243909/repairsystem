package com.community.repairsystem.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_settings")
@Data
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    @Column(name = "config_value", nullable = false, length = 100)
    private String configValue;

    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    public SystemSetting() {
    }

    public SystemSetting(String configKey, String configValue) {
        this.configKey = configKey;
        this.configValue = configValue;
    }

    @PrePersist
    @PreUpdate
    protected void onWrite() {
        updateTime = LocalDateTime.now();
    }
}

