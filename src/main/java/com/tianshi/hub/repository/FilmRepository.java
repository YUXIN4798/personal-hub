package com.tianshi.hub.repository;
import com.tianshi.hub.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FilmRepository extends JpaRepository<Film,Long>{
    List<Film> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
}