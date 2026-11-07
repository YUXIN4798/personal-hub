package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Prompt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PromptRepository extends JpaRepository<Prompt, Long> {
    List<Prompt> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);

    @Query("""
            select p from Prompt p
            where p.status = 'published'
              and (p.name like concat('%', :q, '%') escape '\\'
                or p.text like concat('%', :q, '%') escape '\\')
            order by p.sortOrder asc, p.id asc
            """)
    List<Prompt> search(@Param("q") String q, Pageable pageable);
}