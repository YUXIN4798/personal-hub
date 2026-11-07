package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findAllByOrderBySortOrderAscIdAsc();
}