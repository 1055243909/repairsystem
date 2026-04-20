package com.community.repairsystem.repository;

import com.community.repairsystem.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    // 查找所有活跃的公告，按更新时间倒序
    List<Announcement> findByIsActiveTrueOrderByUpdateTimeDesc();

    // 查找最新的活跃公告（限制数量）
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true ORDER BY a.updateTime DESC")
    List<Announcement> findLatestActiveAnnouncements();
    List<Announcement> findAllByOrderByUpdateTimeDesc();
}