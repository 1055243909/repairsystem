package com.community.repairsystem.dto;

import com.community.repairsystem.enums.UserRole;
import lombok.Data;

@Data
public class AuthResponse {
    private boolean success;
    private String message;
    private UserDTO user;
    private String token; // 后续可以添加JWT token

    public AuthResponse(boolean success, String message, UserDTO user) {
        this.success = success;
        this.message = message;
        this.user = user;
    }

    public static AuthResponse success(String message, UserDTO user) {
        return new AuthResponse(true, message, user);
    }

    public static AuthResponse error(String message) {
        return new AuthResponse(false, message, null);
    }
}