package com.community.repairsystem.repository;

import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 通过用户名查找用户
    Optional<User> findByUsername(String username);

    // 检查用户名是否存在
    boolean existsByUsername(String username);

    // 根据角色查找用户（例如查找所有维修工）
    List<User> findByRole(UserRole role);
    List<User> findAllByOrderByIdDesc();
}