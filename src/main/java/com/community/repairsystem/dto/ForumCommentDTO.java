package com.community.repairsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class ForumCommentDTO {
    private Long id;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean visible;
    private UserDTO author;
    private Long parentCommentId;
    private List<ForumCommentDTO> replies = new ArrayList<>();

    public static ForumCommentDTO fromEntity(com.community.repairsystem.entity.ForumComment comment) {
        if (comment == null) {
            return null;
        }
        ForumCommentDTO dto = new ForumCommentDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setCreateTime(comment.getCreateTime());
        dto.setUpdateTime(comment.getUpdateTime());
        dto.setVisible(comment.getVisible());
        dto.setAuthor(UserDTO.fromEntitySafe(comment.getAuthor()));
        dto.setParentCommentId(comment.getParentComment() == null ? null : comment.getParentComment().getId());
        return dto;
    }
}

