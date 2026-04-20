package com.community.repairsystem.controller;

import com.community.repairsystem.dto.NotificationDTO;
import com.community.repairsystem.dto.NotificationStatsDTO;
import com.community.repairsystem.service.NotificationService;
import com.community.repairsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:3000")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    // 获取用户的所有通知
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserNotifications(@PathVariable Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            List<NotificationDTO> notifications = notificationService.getUserNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取通知失败: " + e.getMessage());
        }
    }

    // 获取用户的未读通知
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<?> getUserUnreadNotifications(@PathVariable Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            List<NotificationDTO> notifications = notificationService.getUserUnreadNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取未读通知失败: " + e.getMessage());
        }
    }

    // 获取通知统计信息
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<?> getUserNotificationStats(@PathVariable Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            NotificationStatsDTO stats = notificationService.getUserNotificationStats(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("totalCount", stats.getTotalCount());
            response.put("unreadCount", stats.getUnreadCount());
            response.put("userId", userId);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取通知统计失败: " + e.getMessage());
        }
    }

    // 标记通知为已读
    @PostMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId, @RequestParam Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            notificationService.markAsRead(notificationId, userId);
            return ResponseEntity.ok().body("通知已标记为已读");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("标记通知失败: " + e.getMessage());
        }
    }

    // 标记所有通知为已读
    @PostMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(@PathVariable Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok().body("所有通知已标记为已读");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("标记所有通知失败: " + e.getMessage());
        }
    }

    // 删除通知
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<?> deleteNotification(@PathVariable Long notificationId, @RequestParam Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            notificationService.deleteNotification(notificationId, userId);
            return ResponseEntity.ok().body("通知已删除");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("删除通知失败: " + e.getMessage());
        }
    }

    // 清空已读通知
    @DeleteMapping("/user/{userId}/clear-read")
    public ResponseEntity<?> clearReadNotifications(@PathVariable Long userId) {
        try {
            // 验证用户是否存在
            if (userService.getUserById(userId) == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            notificationService.clearReadNotifications(userId);
            return ResponseEntity.ok().body("已读通知已清空");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("清空通知失败: " + e.getMessage());
        }
    }
}