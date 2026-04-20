package com.community.repairsystem.repository;

import com.community.repairsystem.entity.ForumComment;
import com.community.repairsystem.entity.ForumPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumCommentRepository extends JpaRepository<ForumComment, Long> {
    List<ForumComment> findByPostAndVisibleTrueOrderByCreateTimeAsc(ForumPost post);

    long countByPostAndVisibleTrue(ForumPost post);
}

