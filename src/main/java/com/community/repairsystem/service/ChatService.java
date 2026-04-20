package com.community.repairsystem.service;

import com.community.repairsystem.dto.ChatMessageDTO;
import com.community.repairsystem.dto.ChatMessageRequest;
import com.community.repairsystem.dto.ChatSessionDTO;
import com.community.repairsystem.dto.UserDTO;
import com.community.repairsystem.entity.ChatMessage;
import com.community.repairsystem.entity.Notification;
import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.ChatMessageRepository;
import com.community.repairsystem.repository.RepairRepository;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private NotificationService notificationService;

    // 发送消息
    public ChatMessageDTO sendMessage(ChatMessageRequest request, User sender) {
        System.out.println("ChatService - 开始发送消息");
        System.out.println("请求参数: " + request);
        System.out.println("发送者: " + sender.getUsername());

        Repair repair = repairRepository.findById(request.getRepairId())
                .orElseThrow(() -> {
                    System.out.println("报修单不存在: " + request.getRepairId());
                    return new IllegalArgumentException("报修单不存在");
                });

        System.out.println("找到报修单: " + repair.getId());

        User receiver = userRepository.findById(request.getReceiverId())
                .orElseThrow(() -> {
                    System.out.println("接收者不存在: " + request.getReceiverId());
                    return new IllegalArgumentException("接收者不存在");
                });

        System.out.println("找到接收者: " + receiver.getUsername());

        // 验证发送者和接收者是否与报修单相关
        if (!isUserRelatedToRepair(sender, repair)) {
            System.out.println("发送者与报修单无关: " + sender.getId() + " - " + repair.getId());
            throw new IllegalArgumentException("发送者与该报修单无关");
        }

        if (!isUserRelatedToRepair(receiver, repair)) {
            System.out.println("接收者与报修单无关: " + receiver.getId() + " - " + repair.getId());
            throw new IllegalArgumentException("接收者与该报修单无关");
        }

        System.out.println("用户验证通过，创建聊天消息");

        ChatMessage chatMessage = new ChatMessage(repair, sender, receiver, request.getContent());
        ChatMessage savedMessage = chatMessageRepository.save(chatMessage);

        System.out.println("消息保存成功: " + savedMessage.getId());

        // 创建新消息通知
        try {
            String notificationTitle = "新消息 - " + sender.getName();
            String notificationContent = request.getContent().length() > 50
                    ? request.getContent().substring(0, 50) + "..."
                    : request.getContent();

            notificationService.createNotificationForUser(
                    receiver.getId(),
                    notificationTitle,
                    notificationContent,
                    Notification.NotificationType.CHAT_MESSAGE,
                    repair.getId()
            );
            System.out.println("新消息通知发送成功，接收者: " + receiver.getName());
        } catch (Exception e) {
            // 通知创建失败不影响主要业务
            System.err.println("创建新消息通知失败: " + e.getMessage());
        }

        return ChatMessageDTO.fromEntity(savedMessage);
    }

    // 获取报修单的聊天记录
    @Transactional(readOnly = true)
    public List<ChatMessageDTO> getChatHistory(Long repairId, User currentUser) {
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new IllegalArgumentException("报修单不存在"));

        if (!isUserRelatedToRepair(currentUser, repair)) {
            throw new IllegalArgumentException("用户无权查看此聊天记录");
        }

        List<ChatMessage> messages = chatMessageRepository.findByRepairOrderBySendTimeAsc(repair);
        return messages.stream()
                .map(ChatMessageDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取用户的所有聊天会话
    @Transactional(readOnly = true)
    public List<ChatSessionDTO> getUserChatSessions(User user) {
        List<Repair> userRepairs;

        if (user.getRole() == UserRole.RESIDENT) {
            // 居民：获取自己提交的所有报修单
            userRepairs = repairRepository.findByResidentOrderByCreateTimeDesc(user);
        } else if (user.getRole() == UserRole.WORKER) {
            // 维修工：获取分配给自己的所有报修单
            userRepairs = repairRepository.findByWorkerOrderByCreateTimeDesc(user);
        } else {
            // 管理员：获取所有报修单
            userRepairs = repairRepository.findAllByOrderByCreateTimeDesc();
        }

        List<ChatSessionDTO> sessions = new ArrayList<>();

        for (Repair repair : userRepairs) {
            // 获取聊天对象
            User otherUser = getOtherUserInChat(repair, user);
            if (otherUser == null) continue;

            // 获取聊天记录
            List<ChatMessage> messages = chatMessageRepository.findByRepairOrderBySendTimeAsc(repair);
            List<ChatMessageDTO> messageDTOs = messages.stream()
                    .map(ChatMessageDTO::fromEntity)
                    .collect(Collectors.toList());

            // 统计未读消息
            long unreadCount = chatMessageRepository.countByReceiverAndRepairAndStatus(
                    user, repair, ChatMessage.MessageStatus.UNREAD);

            ChatSessionDTO session = new ChatSessionDTO(
                    com.community.repairsystem.dto.RepairDTO.fromEntity(repair),
                    UserDTO.fromEntitySafe(otherUser),
                    messageDTOs,
                    unreadCount
            );
            sessions.add(session);
        }

        return sessions;
    }

    // 标记消息为已读
    public void markMessagesAsRead(Long repairId, User user) {
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new IllegalArgumentException("报修单不存在"));

        // 获取该报修单中用户的所有未读消息
        List<ChatMessage> unreadMessages = chatMessageRepository.findByReceiverAndStatus(
                user, ChatMessage.MessageStatus.UNREAD);

        List<ChatMessage> messagesToUpdate = unreadMessages.stream()
                .filter(message -> message.getRepair().getId().equals(repairId))
                .collect(Collectors.toList());

        for (ChatMessage message : messagesToUpdate) {
            message.setStatus(ChatMessage.MessageStatus.READ);
        }

        chatMessageRepository.saveAll(messagesToUpdate);

        // 同时标记相关的聊天消息通知为已读
        try {
            // 获取该报修单相关的未读聊天通知
            List<Notification> chatNotifications = notificationService.getUserUnreadNotifications(user.getId())
                    .stream()
                    .filter(notificationDTO ->
                            notificationDTO.getType() == Notification.NotificationType.CHAT_MESSAGE &&
                                    repairId.equals(notificationDTO.getRelatedId()))
                    .map(notificationDTO -> {
                        // 这里需要将NotificationDTO转换回Notification实体
                        // 由于我们只有DTO，需要从数据库重新获取
                        return notificationService.getNotificationById(notificationDTO.getId());
                    })
                    .collect(Collectors.toList());

            // 标记这些通知为已读
            for (Notification notification : chatNotifications) {
                notificationService.markAsRead(notification.getId(), user.getId());
            }

            System.out.println("标记了 " + chatNotifications.size() + " 条聊天消息通知为已读");
        } catch (Exception e) {
            System.err.println("标记聊天消息通知为已读失败: " + e.getMessage());
        }
    }

    // 获取用户的未读消息总数
    @Transactional(readOnly = true)
    public long getUnreadMessageCount(User user) {
        return chatMessageRepository.countByReceiverAndStatus(user, ChatMessage.MessageStatus.UNREAD);
    }

    // 获取特定报修单的未读消息数
    @Transactional(readOnly = true)
    public long getUnreadMessageCountByRepair(User user, Long repairId) {
        Repair repair = repairRepository.findById(repairId)
                .orElseThrow(() -> new IllegalArgumentException("报修单不存在"));

        return chatMessageRepository.countByReceiverAndRepairAndStatus(
                user, repair, ChatMessage.MessageStatus.UNREAD);
    }

    // 辅助方法：检查用户是否与报修单相关
    private boolean isUserRelatedToRepair(User user, Repair repair) {
        return repair.getResident().getId().equals(user.getId()) ||
                (repair.getWorker() != null && repair.getWorker().getId().equals(user.getId()));
    }

    // 辅助方法：获取聊天中的对方用户
    private User getOtherUserInChat(Repair repair, User currentUser) {
        if (currentUser.getRole() == UserRole.RESIDENT) {
            // 居民视角，对方是维修工
            return repair.getWorker();
        } else if (currentUser.getRole() == UserRole.WORKER) {
            // 维修工视角，对方是居民
            return repair.getResident();
        } else {
            // 管理员视角，优先显示维修工，如果没有维修工则显示居民
            return repair.getWorker() != null ? repair.getWorker() : repair.getResident();
        }
    }
}