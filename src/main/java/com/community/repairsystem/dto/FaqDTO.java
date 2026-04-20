package com.community.repairsystem.dto;

import com.community.repairsystem.entity.Faq;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FaqDTO {
    private Long id;
    private String question;
    private String answer;
    private Boolean isActive;
    private Integer sortOrder;
    private UserDTO createdBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static FaqDTO fromEntity(Faq faq) {
        if (faq == null) {
            return null;
        }
        FaqDTO dto = new FaqDTO();
        dto.setId(faq.getId());
        dto.setQuestion(faq.getQuestion());
        dto.setAnswer(faq.getAnswer());
        dto.setIsActive(faq.getIsActive());
        dto.setSortOrder(faq.getSortOrder());
        dto.setCreatedBy(UserDTO.fromEntitySafe(faq.getCreatedBy()));
        dto.setCreateTime(faq.getCreateTime());
        dto.setUpdateTime(faq.getUpdateTime());
        return dto;
    }
}

