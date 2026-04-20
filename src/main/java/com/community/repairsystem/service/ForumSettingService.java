package com.community.repairsystem.service;

import com.community.repairsystem.dto.ForumReviewSettingDTO;
import com.community.repairsystem.entity.SystemSetting;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.SystemSettingRepository;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ForumSettingService {

    private static final String FORUM_REVIEW_ENABLED_KEY = "forum.review.enabled";

    @Autowired
    private SystemSettingRepository systemSettingRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public ForumReviewSettingDTO getReviewSetting() {
        ForumReviewSettingDTO dto = new ForumReviewSettingDTO();
        dto.setReviewEnabled(isReviewEnabled());
        return dto;
    }

    public ForumReviewSettingDTO updateReviewSetting(Long operatorId, Boolean reviewEnabled) {
        User operator = userRepository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (operator.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("只有管理员可以修改论坛审核开关");
        }
        if (reviewEnabled == null) {
            throw new IllegalArgumentException("审核开关状态不能为空");
        }

        SystemSetting setting = systemSettingRepository.findByConfigKey(FORUM_REVIEW_ENABLED_KEY)
                .orElseGet(() -> new SystemSetting(FORUM_REVIEW_ENABLED_KEY, "true"));
        setting.setConfigValue(Boolean.toString(reviewEnabled));
        systemSettingRepository.save(setting);

        ForumReviewSettingDTO dto = new ForumReviewSettingDTO();
        dto.setReviewEnabled(reviewEnabled);
        return dto;
    }

    @Transactional(readOnly = true)
    public boolean isReviewEnabled() {
        return systemSettingRepository.findByConfigKey(FORUM_REVIEW_ENABLED_KEY)
                .map(SystemSetting::getConfigValue)
                .map(Boolean::parseBoolean)
                .orElse(true);
    }
}

