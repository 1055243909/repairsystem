package com.community.repairsystem.repository;

import com.community.repairsystem.entity.ForumPost;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.ForumReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumPostRepository extends JpaRepository<ForumPost, Long> {
    List<ForumPost> findByVisibleTrueOrderByPinnedDescUpdateTimeDesc();

    List<ForumPost> findAllByOrderByPinnedDescUpdateTimeDesc();

    List<ForumPost> findByAuthorOrderByUpdateTimeDesc(User author);

    List<ForumPost> findByAuthorAndVisibleTrueOrderByUpdateTimeDesc(User author);

    Page<ForumPost> findByVisibleTrueAndReviewStatusOrderByPinnedDescUpdateTimeDesc(ForumReviewStatus reviewStatus, Pageable pageable);

    @Query("""
            SELECT p FROM ForumPost p
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY p.pinned DESC, p.updateTime DESC
            """)
    Page<ForumPost> searchAllPosts(@Param("keyword") String keyword, Pageable pageable);

    @Query("""
            SELECT p FROM ForumPost p
            WHERE p.visible = true AND p.reviewStatus = com.community.repairsystem.enums.ForumReviewStatus.APPROVED
            AND (:keyword IS NULL OR :keyword = ''
                OR LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY p.pinned DESC, p.updateTime DESC
            """)
    Page<ForumPost> searchPublicPosts(@Param("keyword") String keyword, Pageable pageable);
}

