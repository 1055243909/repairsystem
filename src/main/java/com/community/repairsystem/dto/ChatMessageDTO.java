package com.community.repairsystem.dto;

import com.community.repairsystem.entity.ChatMessage;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    private Long id;
    private Long repairId;
    private UserDTO sender;
    private UserDTO receiver;
    private String content;
    private ChatMessage.MessageStatus status;
    private LocalDateTime sendTime;

    public static ChatMessageDTO fromEntity(ChatMessage chatMessage) {
        if (chatMessage == null) {
            return null;
        }
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(chatMessage.getId());
        dto.setRepairId(chatMessage.getRepair().getId());
        dto.setSender(UserDTO.fromEntitySafe(chatMessage.getSender()));
        dto.setReceiver(UserDTO.fromEntitySafe(chatMessage.getReceiver()));
        dto.setContent(chatMessage.getContent());
        dto.setStatus(chatMessage.getStatus());
        dto.setSendTime(chatMessage.getSendTime());
        return dto;
    }
}