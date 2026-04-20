package com.community.repairsystem.repository;

import com.community.repairsystem.entity.ForumReaction;
import com.community.repairsystem.enums.ForumReactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ForumReactionRepository extends JpaRepository<ForumReaction, Long> {
    Optional<ForumReaction> findByPostIdAndUserIdAndReactionType(Long postId, Long userId, ForumReactionType reactionType);

    long countByPostIdAndReactionType(Long postId, ForumReactionType reactionType);

    boolean existsByPostIdAndUserIdAndReactionType(Long postId, Long userId, ForumReactionType reactionType);
}

