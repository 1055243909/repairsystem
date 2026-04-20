package com.community.repairsystem.entity;

import com.community.repairsystem.enums.ForumReactionType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "forum_reactions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"post_id", "user_id", "reaction_type"}))
@Data
public class ForumReaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "reaction_type", nullable = false, length = 20)
    private ForumReactionType reactionType;

    @Column(nullable = false)
    private LocalDateTime createTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private ForumPost post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public ForumReaction() {
    }

    public ForumReaction(ForumPost post, User user, ForumReactionType reactionType) {
        this.post = post;
        this.user = user;
        this.reactionType = reactionType;
    }

    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}

