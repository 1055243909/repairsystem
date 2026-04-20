package com.community.repairsystem.dto;

import lombok.Data;

import java.util.List;

@Data
public class ForumPageDTO {
    private List<ForumPostDTO> items;
    private long total;
    private int page;
    private int size;
    private int totalPages;
}

