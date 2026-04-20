package com.community.repairsystem.controller;

import com.community.repairsystem.dto.AnnouncementDTO;
import com.community.repairsystem.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "http://localhost:3000")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    // 获取所有活跃公告（用户用）
    @GetMapping("/active")
    public ResponseEntity<List<AnnouncementDTO>> getActiveAnnouncements() {
        List<AnnouncementDTO> announcements = announcementService.getActiveAnnouncements();
        return ResponseEntity.ok(announcements);
    }

    // 获取所有公告（管理员用）
    @GetMapping("/admin/all")
    public ResponseEntity<List<AnnouncementDTO>> getAllAnnouncements() {
        List<AnnouncementDTO> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(announcements);
    }

    // 创建公告
    @PostMapping
    public ResponseEntity<?> createAnnouncement(@RequestBody Map<String, String> request) {
        try {
            String title = request.get("title");
            String content = request.get("content");

            if (title == null || title.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("标题不能为空");
            }

            AnnouncementDTO announcement = announcementService.createAnnouncement(title, content);
            return ResponseEntity.ok(announcement);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("创建公告失败: " + e.getMessage());
        }
    }

    // 更新公告
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAnnouncement(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            String title = (String) request.get("title");
            String content = (String) request.get("content");
            Boolean isActive = (Boolean) request.get("isActive");

            AnnouncementDTO announcement = announcementService.updateAnnouncement(id, title, content, isActive);
            return ResponseEntity.ok(announcement);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("更新公告失败: " + e.getMessage());
        }
    }

    // 删除公告
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Long id) {
        try {
            announcementService.deleteAnnouncement(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "公告已删除"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("删除公告失败: " + e.getMessage());
        }
    }

    // 获取公告详情
    @GetMapping("/{id}")
    public ResponseEntity<?> getAnnouncement(@PathVariable Long id) {
        try {
            AnnouncementDTO announcement = announcementService.getAnnouncementById(id);
            return ResponseEntity.ok(announcement);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("获取公告失败: " + e.getMessage());
        }
    }
}