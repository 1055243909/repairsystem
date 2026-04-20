package com.community.repairsystem.service;

import com.community.repairsystem.dto.AnnouncementDTO;
import com.community.repairsystem.entity.Announcement;
import com.community.repairsystem.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 添加这个导入

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    // 获取所有活跃公告
    public List<AnnouncementDTO> getActiveAnnouncements() {
        List<Announcement> announcements = announcementRepository.findByIsActiveTrueOrderByUpdateTimeDesc();
        return announcements.stream()
                .map(AnnouncementDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 获取所有公告（管理员用）
    public List<AnnouncementDTO> getAllAnnouncements() {
        List<Announcement> announcements = announcementRepository.findAllByOrderByUpdateTimeDesc();
        return announcements.stream()
                .map(AnnouncementDTO::fromEntity)
                .collect(Collectors.toList());
    }

    // 创建公告
    public AnnouncementDTO createAnnouncement(String title, String content) {
        Announcement announcement = new Announcement(title, content);
        Announcement saved = announcementRepository.save(announcement);
        return AnnouncementDTO.fromEntity(saved);
    }

    // 更新公告
    public AnnouncementDTO updateAnnouncement(Long id, String title, String content, Boolean isActive) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));

        announcement.setTitle(title);
        announcement.setContent(content);
        if (isActive != null) {
            announcement.setIsActive(isActive);
        }

        Announcement updated = announcementRepository.save(announcement);
        return AnnouncementDTO.fromEntity(updated);
    }

    // 删除公告（软删除）
    public void deleteAnnouncement(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        announcement.setIsActive(false);
        announcementRepository.save(announcement);
    }

    // 获取公告详情
    public AnnouncementDTO getAnnouncementById(Long id) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("公告不存在"));
        return AnnouncementDTO.fromEntity(announcement);
    }
}