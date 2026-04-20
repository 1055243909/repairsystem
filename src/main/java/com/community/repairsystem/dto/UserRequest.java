package com.community.repairsystem.dto;

import com.community.repairsystem.enums.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String username;
    private String password;
    private String name;
    private String phone;
    private String address;
    private UserRole role;
}