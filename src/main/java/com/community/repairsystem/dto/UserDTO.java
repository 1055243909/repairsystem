package com.community.repairsystem.dto;

import com.community.repairsystem.enums.UserRole;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private UserRole role;
    private String name;
    private String phone;
    private String address;

    // 可以从User实体转换
    public static UserDTO fromEntity(com.community.repairsystem.entity.User user) {
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        return dto;
    }

    // 安全转换方法，处理懒加载代理
    public static UserDTO fromEntitySafe(com.community.repairsystem.entity.User user) {
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());

        // 安全地获取属性，避免懒加载异常
        try {
            dto.setUsername(user.getUsername());
        } catch (Exception e) {
            dto.setUsername("未知");
        }

        try {
            dto.setRole(user.getRole());
        } catch (Exception e) {
            dto.setRole(UserRole.RESIDENT);
        }

        try {
            dto.setName(user.getName());
        } catch (Exception e) {
            dto.setName("未知用户");
        }

        try {
            dto.setPhone(user.getPhone());
        } catch (Exception e) {
            dto.setPhone("未知");
        }

        try {
            dto.setAddress(user.getAddress());
        } catch (Exception e) {
            dto.setAddress("未知");
        }

        return dto;
    }
}