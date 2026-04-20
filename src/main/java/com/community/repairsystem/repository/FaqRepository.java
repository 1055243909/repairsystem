package com.community.repairsystem.repository;

import com.community.repairsystem.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FaqRepository extends JpaRepository<Faq, Long> {
    List<Faq> findByIsActiveTrueOrderBySortOrderAscUpdateTimeDesc();

    List<Faq> findAllByOrderBySortOrderAscUpdateTimeDesc();
}

