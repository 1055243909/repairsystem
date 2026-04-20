package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class ForumPostRequest {
    private Long authorId;
    private Long operatorId;
    private String title;
    private String content;
    private Boolean visible;
    private Boolean pinned;
    private String reviewStatus;
    private String reviewRemark;
}

