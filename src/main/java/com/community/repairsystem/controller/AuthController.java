package com.community.repairsystem.controller;

import com.community.repairsystem.dto.AuthResponse;
import com.community.repairsystem.dto.LoginRequest;
import com.community.repairsystem.dto.UserDTO;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
/*@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}) // 允许Vue前端访问*/
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest loginRequest) {
        User user = userService.login(loginRequest);
        if (user != null) {
            UserDTO userDTO = UserDTO.fromEntity(user);
            return ResponseEntity.ok(AuthResponse.success("登录成功", userDTO));
        } else {
            return ResponseEntity.badRequest().body(AuthResponse.error("用户名或密码错误"));
        }
    }
}