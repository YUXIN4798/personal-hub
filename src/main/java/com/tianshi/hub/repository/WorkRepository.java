package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Work;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkRepository extends JpaRepository<Work, Long> {
    List<Work> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);

    @Query("""
            select w from Work w
            where w.status = 'published'
              and (w.name like concat('%', :q, '%') escape '\\'
                or w.en like concat('%', :q, '%') escape '\\'
                or w.kind like concat('%', :q, '%') escape '\\'
                or w.meta like concat('%', :q, '%') escape '\\'
                or w.note like concat('%', :q, '%') escape '\\')
            order by w.sortOrder asc, w.id asc
            """)
    List<Work> search(@Param("q") String q, Pageable pageable);
}