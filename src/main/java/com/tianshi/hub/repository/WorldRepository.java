package com.tianshi.hub.repository;
import com.tianshi.hub.entity.World;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface WorldRepository extends JpaRepository<World,Long>{
    List<World> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
}