package com.community.repairsystem.controller;

import com.community.repairsystem.dto.*;
import com.community.repairsystem.enums.ForumReactionType;
import com.community.repairsystem.service.ForumSettingService;
import com.community.repairsystem.service.ForumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/forums")
@CrossOrigin(origins = "http://localhost:3000")
public class ForumController {

    @Autowired
    private ForumService forumService;

    @Autowired
    private ForumSettingService forumSettingService;

    @GetMapping("/review-setting")
    public ResponseEntity<ForumReviewSettingDTO> getReviewSetting() {
        return ResponseEntity.ok(forumSettingService.getReviewSetting());
    }

    @PutMapping("/review-setting")
    public ResponseEntity<?> updateReviewSetting(@RequestBody ForumReviewSettingUpdateRequest request) {
        try {
            return ResponseEntity.ok(forumSettingService.updateReviewSetting(request.getOperatorId(), request.getReviewEnabled()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/public")
    public ResponseEntity<ForumPageDTO> getPublicPosts(@RequestParam(required = false) String keyword,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size,
                                                       @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(forumService.getPublicPosts(keyword, page, size, userId));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<ForumPageDTO> getAllPosts(@RequestParam(required = false) String keyword,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(required = false) Long userId) {
        return ResponseEntity.ok(forumService.getAllPosts(keyword, page, size, userId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getPostsByUser(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(forumService.getPostsByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPostById(@PathVariable Long id,
                                         @RequestParam(required = false) Long userId) {
        try {
            return ResponseEntity.ok(forumService.getPostDetail(id, userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody ForumPostRequest request) {
        try {
            return ResponseEntity.ok(forumService.createPost(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody ForumPostRequest request) {
        try {
            return ResponseEntity.ok(forumService.updatePost(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/review")
    public ResponseEntity<?> reviewPost(@PathVariable Long id, @RequestBody ForumPostRequest request) {
        try {
            return ResponseEntity.ok(forumService.reviewPost(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/pin")
    public ResponseEntity<?> togglePinned(@PathVariable Long id,
                                          @RequestBody Map<String, Object> request) {
        try {
            Long operatorId = request.get("operatorId") == null ? null : Long.valueOf(request.get("operatorId").toString());
            Boolean pinned = request.get("pinned") == null ? Boolean.TRUE : Boolean.valueOf(request.get("pinned").toString());
            return ResponseEntity.ok(forumService.togglePinned(id, operatorId, pinned));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/visibility")
    public ResponseEntity<?> toggleVisible(@PathVariable Long id,
                                           @RequestBody Map<String, Object> request) {
        try {
            Long operatorId = request.get("operatorId") == null ? null : Long.valueOf(request.get("operatorId").toString());
            Boolean visible = request.get("visible") == null ? Boolean.TRUE : Boolean.valueOf(request.get("visible").toString());
            return ResponseEntity.ok(forumService.toggleVisible(id, operatorId, visible));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody ForumCommentRequest request) {
        try {
            return ResponseEntity.ok(forumService.addComment(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<?> toggleLike(@PathVariable Long id, @RequestBody ForumReactionRequest request) {
        try {
            return ResponseEntity.ok(forumService.toggleReaction(id, request.getUserId(), ForumReactionType.LIKE));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/{id}/favorite")
    public ResponseEntity<?> toggleFavorite(@PathVariable Long id, @RequestBody ForumReactionRequest request) {
        try {
            return ResponseEntity.ok(forumService.toggleReaction(id, request.getUserId(), ForumReactionType.FAVORITE));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, @RequestParam Long userId) {
        try {
            forumService.deletePost(id, userId);
            return ResponseEntity.ok(Map.of("success", true, "message", "帖子已删除"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

