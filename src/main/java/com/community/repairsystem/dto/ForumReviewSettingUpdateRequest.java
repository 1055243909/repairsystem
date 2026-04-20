package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class ForumReviewSettingUpdateRequest {
    private Long operatorId;
    private Boolean reviewEnabled;
}

