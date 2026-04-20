package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class ForumCommentRequest {
    private Long authorId;
    private Long operatorId;
    private String content;
    private Long parentCommentId;
}

