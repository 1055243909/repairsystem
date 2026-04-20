package com.community.repairsystem.controller;

import com.community.repairsystem.dto.UserDTO;
import com.community.repairsystem.dto.UserRequest;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.service.UserManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserManagementController {

    @Autowired
    private UserManagementService userManagementService;

    // 获取所有用户
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userManagementService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    // 根据角色获取用户
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserDTO>> getUsersByRole(@PathVariable UserRole role) {
        List<UserDTO> users = userManagementService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    // 创建用户
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserRequest userRequest) {
        try {
            // 验证必要字段
            if (userRequest.getUsername() == null || userRequest.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("用户名不能为空");
            }
            if (userRequest.getPassword() == null || userRequest.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("密码不能为空");
            }
            if (userRequest.getName() == null || userRequest.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("姓名不能为空");
            }
            if (userRequest.getRole() == null) {
                return ResponseEntity.badRequest().body("角色不能为空");
            }

            UserDTO user = userManagementService.createUser(userRequest);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 更新用户
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Long userId, @RequestBody UserRequest userRequest) {
        try {
            // 验证必要字段
            if (userRequest.getUsername() == null || userRequest.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("用户名不能为空");
            }
            if (userRequest.getName() == null || userRequest.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("姓名不能为空");
            }
            if (userRequest.getRole() == null) {
                return ResponseEntity.badRequest().body("角色不能为空");
            }

            UserDTO user = userManagementService.updateUser(userId, userRequest);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 删除用户
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        try {
            userManagementService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("success", true, "message", "用户删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 获取用户详情
    @GetMapping("/{userId}")
    public ResponseEntity<?> getUserById(@PathVariable Long userId) {
        try {
            UserDTO user = userManagementService.getUserById(userId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}