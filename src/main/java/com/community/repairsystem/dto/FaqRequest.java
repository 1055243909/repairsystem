package com.community.repairsystem.dto;

import lombok.Data;

@Data
public class FaqRequest {
    private Long operatorId;
    private String question;
    private String answer;
    private Boolean isActive;
    private Integer sortOrder;
}

