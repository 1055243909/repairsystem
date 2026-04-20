package com.community.repairsystem.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ForumPostDTO {
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Boolean visible;
    private Boolean pinned;
    private String reviewStatus;
    private String reviewRemark;
    private Long likeCount;
    private Long favoriteCount;
    private Long commentCount;
    private Boolean likedByCurrentUser;
    private Boolean favoritedByCurrentUser;
    private UserDTO author;

    public static ForumPostDTO fromEntity(com.community.repairsystem.entity.ForumPost post) {
        if (post == null) {
            return null;
        }
        ForumPostDTO dto = new ForumPostDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setCreateTime(post.getCreateTime());
        dto.setUpdateTime(post.getUpdateTime());
        dto.setVisible(post.getVisible());
        dto.setPinned(post.getPinned());
        dto.setReviewStatus(post.getReviewStatus() == null ? null : post.getReviewStatus().name());
        dto.setReviewRemark(post.getReviewRemark());
        dto.setAuthor(UserDTO.fromEntitySafe(post.getAuthor()));
        return dto;
    }
}

