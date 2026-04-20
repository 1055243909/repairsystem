package com.community.repairsystem.dto;

import lombok.Data;

import java.util.List;

@Data
public class ForumDetailDTO {
    private ForumPostDTO post;
    private List<ForumCommentDTO> comments;
}

