package com.tianshi.hub.repository;

import com.tianshi.hub.entity.Dossier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DossierRepository extends JpaRepository<Dossier, Long> {
    List<Dossier> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);

    @Query("""
            select d from Dossier d
            where d.status = 'published'
              and (lower(d.name) like lower(concat('%', :q, '%'))
                or lower(d.en) like lower(concat('%', :q, '%'))
                or lower(d.description) like lower(concat('%', :q, '%'))
                or lower(d.category) like lower(concat('%', :q, '%')))
            order by d.sortOrder asc, d.id asc
            """)
    List<Dossier> search(@Param("q") String q, Pageable pageable);
}