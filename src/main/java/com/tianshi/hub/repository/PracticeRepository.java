package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Practice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PracticeRepository extends JpaRepository<Practice, Long> {
    List<Practice> findAllByOrderBySortOrderAscIdAsc();
}