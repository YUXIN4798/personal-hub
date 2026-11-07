package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Capability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CapabilityRepository extends JpaRepository<Capability, Long> {
    List<Capability> findAllByOrderBySortOrderAscIdAsc();
}