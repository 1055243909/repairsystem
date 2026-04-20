package com.community.repairsystem.entity;

import com.community.repairsystem.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "users") // 使用"users"作为表名，避免与MySQL关键字"user"冲突
@Data // Lombok注解，自动生成getter, setter, toString, equals, hashCode等方法
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false) // 用户名唯一且不能为空
    private String username;

    @Column(nullable = false) // 密码不能为空
    private String password;

    @Enumerated(EnumType.STRING) // 将枚举存储为字符串
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private String name; // 用户真实姓名

    private String phone; // 联系电话
    private String address; // 住址（对居民和管理员更有意义）

    // 居民关联的报修记录
    @OneToMany(mappedBy = "resident", fetch = FetchType.LAZY)
    @JsonIgnore  // 防止JSON序列化时循环引用
    private List<Repair> residentRepairs;

    // 维修工关联的报修记录
    @OneToMany(mappedBy = "worker", fetch = FetchType.LAZY)
    @JsonIgnore  // 防止JSON序列化时循环引用
    private List<Repair> workerRepairs;

    // JPA需要一个无参构造函数
    public User() {
    }

    // 为了方便创建对象，可以有一个全参构造函数（Lombok的@AllArgsConstructor也可以，但显式写出来更清晰）
    public User(String username, String password, UserRole role, String name, String phone, String address) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.name = name;
        this.phone = phone;
        this.address = address;
    }
}