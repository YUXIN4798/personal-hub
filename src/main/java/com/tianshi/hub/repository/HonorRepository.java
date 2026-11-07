package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Honor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HonorRepository extends JpaRepository<Honor, Long> {
    List<Honor> findAllByOrderBySortOrderAscIdAsc();
}