package com.tianshi.hub.repository;

import com.tianshi.hub.entity.SystemStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SystemStepRepository extends JpaRepository<SystemStep, Long> {
    List<SystemStep> findByStatusOrderBySystemSortAscStepSortAscIdAsc(String status);
    List<SystemStep> findAllByOrderBySystemSortAscStepSortAscIdAsc();
}
