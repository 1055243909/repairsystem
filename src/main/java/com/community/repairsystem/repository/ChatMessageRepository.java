package com.community.repairsystem.repository;

import com.community.repairsystem.entity.ChatMessage;
import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // 根据报修单获取聊天记录，按时间排序
    List<ChatMessage> findByRepairOrderBySendTimeAsc(Repair repair);

    // 获取用户的所有未读消息
    List<ChatMessage> findByReceiverAndStatus(User receiver, ChatMessage.MessageStatus status);

    // 获取用户相关的所有聊天记录
    List<ChatMessage> findByRepairIn(List<Repair> repairs);

    // 根据接收者和状态统计消息数量
    long countByReceiverAndStatus(User receiver, ChatMessage.MessageStatus status);

    // 根据接收者、报修单和状态统计消息数量
    long countByReceiverAndRepairAndStatus(User receiver, Repair repair, ChatMessage.MessageStatus status);
}