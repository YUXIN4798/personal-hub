package com.tianshi.hub.repository;

import com.tianshi.hub.entity.SystemStep;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SystemStepRepository extends JpaRepository<SystemStep, Long> {
    List<SystemStep> findByStatusOrderBySystemSortAscStepSortAscIdAsc(String status);
    List<SystemStep> findAllByOrderBySystemSortAscStepSortAscIdAsc();

    @Query("""
            select s from SystemStep s
            where s.status = 'published'
              and (lower(s.title) like lower(concat('%', :q, '%'))
                or lower(s.copyText) like lower(concat('%', :q, '%'))
                or lower(s.systemName) like lower(concat('%', :q, '%'))
                or lower(s.labels) like lower(concat('%', :q, '%')))
            order by s.systemSort asc, s.stepSort asc, s.id asc
            """)
    List<SystemStep> search(@Param("q") String q, Pageable pageable);
}
