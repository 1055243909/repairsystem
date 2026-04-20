package com.community.repairsystem.entity;

import com.community.repairsystem.enums.ForumReviewStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "forum_posts")
@Data
public class ForumPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(nullable = false)
    private LocalDateTime createTime;

    @Column(nullable = false)
    private LocalDateTime updateTime;

    @Column(nullable = false)
    private Boolean visible = true;

    @Column(nullable = false)
    private Boolean pinned = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ForumReviewStatus reviewStatus = ForumReviewStatus.APPROVED;

    @Column(columnDefinition = "TEXT")
    private String reviewRemark;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    public ForumPost() {
    }

    public ForumPost(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.visible = true;
        this.pinned = false;
        this.reviewStatus = ForumReviewStatus.APPROVED;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

