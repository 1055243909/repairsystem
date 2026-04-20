package com.community.repairsystem.repository;

import com.community.repairsystem.entity.Repair;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.RepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    // 根据居民查找报修记录
    List<Repair> findByResidentOrderByCreateTimeDesc(User resident);

    // 根据维修工查找报修记录
    List<Repair> findByWorkerOrderByCreateTimeDesc(User worker);

    // 根据状态查找报修记录
    List<Repair> findByStatusOrderByCreateTimeDesc(RepairStatus status);

    // 查找居民特定状态的报修记录
    List<Repair> findByResidentAndStatusOrderByCreateTimeDesc(User resident, RepairStatus status);

    // 查找维修工特定状态的报修记录
    List<Repair> findByWorkerAndStatusOrderByCreateTimeDesc(User worker, RepairStatus status);

    // 统计各种状态的报修数量（用于管理员仪表盘）
    long countByStatus(RepairStatus status);
    List<Repair> findAllByOrderByCreateTimeDesc();
}