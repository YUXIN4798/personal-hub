package com.tianshi.hub.repository;

import com.tianshi.hub.entity.ResourceLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResourceLinkRepository extends JpaRepository<ResourceLink, Long> {
    List<ResourceLink> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
}