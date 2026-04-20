package com.community.repairsystem.service;

import com.community.repairsystem.dto.LoginRequest;
import com.community.repairsystem.dto.ProfileUpdateRequest;
import com.community.repairsystem.dto.UserDTO;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 用户登录验证
    public User login(LoginRequest loginRequest) {
        Optional<User> userOptional = userRepository.findByUsername(loginRequest.getUsername());
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return user; // 登录成功
            }
        }
        return null; // 登录失败
    }

    // 根据角色获取用户列表
    public List<UserDTO> getUsersByRole(UserRole role) {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取所有维修工
    public List<UserDTO> getAllWorkers() {
        return getUsersByRole(UserRole.WORKER);
    }

    // 根据ID获取用户
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // 检查用户名是否存在
    public boolean isUsernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    // 获取个人资料
    public UserDTO getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        return UserDTO.fromEntity(user);
    }

    // 更新个人资料
    public UserDTO updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("姓名不能为空");
        }

        user.setName(request.getName().trim());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword().trim()));
        }

        return UserDTO.fromEntity(userRepository.save(user));
    }
}