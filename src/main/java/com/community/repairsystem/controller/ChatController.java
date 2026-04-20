package com.community.repairsystem.controller;

import com.community.repairsystem.dto.ChatMessageDTO;
import com.community.repairsystem.dto.ChatMessageRequest;
import com.community.repairsystem.dto.ChatSessionDTO;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.service.ChatService;
import com.community.repairsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserService userService;

    // 发送消息
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody ChatMessageRequest request,
                                         @RequestParam Long senderId) {
        try {
            System.out.println("收到发送消息请求: " + request);
            System.out.println("发送者ID: " + senderId);

            User sender = userService.getUserById(senderId);
            if (sender == null) {
                System.out.println("发送者不存在: " + senderId);
                return ResponseEntity.badRequest().body("发送者不存在");
            }

            System.out.println("发送者信息: " + sender.getUsername());

            ChatMessageDTO message = chatService.sendMessage(request, sender);
            System.out.println("消息发送成功: " + message.getId());

            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException e) {
            System.out.println("发送消息参数错误: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.out.println("发送消息内部错误: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("发送消息失败: " + e.getMessage());
        }
    }

    // 获取报修单的聊天记录
    @GetMapping("/history/{repairId}")
    public ResponseEntity<?> getChatHistory(@PathVariable Long repairId,
                                            @RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            List<ChatMessageDTO> messages = chatService.getChatHistory(repairId, user);
            return ResponseEntity.ok(messages);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取聊天记录失败");
        }
    }

    // 获取用户的所有聊天会话
    @GetMapping("/sessions")
    public ResponseEntity<?> getUserChatSessions(@RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            List<ChatSessionDTO> sessions = chatService.getUserChatSessions(user);
            return ResponseEntity.ok(sessions);
        } catch (Exception e) {
            e.printStackTrace(); // 添加日志以便调试
            return ResponseEntity.internalServerError().body("获取聊天会话失败: " + e.getMessage());
        }
    }


    // 标记消息为已读
    @PostMapping("/mark-read/{repairId}")
    public ResponseEntity<?> markMessagesAsRead(@PathVariable Long repairId,
                                                @RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            chatService.markMessagesAsRead(repairId, user);
            return ResponseEntity.ok().body("消息已标记为已读");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("标记消息失败");
        }
    }

    // 获取用户的未读消息总数
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadMessageCount(@RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            long unreadCount = chatService.getUnreadMessageCount(user);
            Map<String, Object> response = new HashMap<>();
            response.put("unreadCount", unreadCount);
            response.put("userId", userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取未读消息数失败");
        }
    }

    // 获取特定报修单的未读消息数
    @GetMapping("/unread-count/{repairId}")
    public ResponseEntity<?> getUnreadMessageCountByRepair(@PathVariable Long repairId,
                                                           @RequestParam Long userId) {
        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                return ResponseEntity.badRequest().body("用户不存在");
            }

            long unreadCount = chatService.getUnreadMessageCountByRepair(user, repairId);
            Map<String, Object> response = new HashMap<>();
            response.put("unreadCount", unreadCount);
            response.put("repairId", repairId);
            response.put("userId", userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("获取未读消息数失败");
        }
    }
}