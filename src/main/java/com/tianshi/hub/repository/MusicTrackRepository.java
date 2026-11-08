package com.tianshi.hub.repository;

import com.tianshi.hub.entity.MusicTrack;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MusicTrackRepository extends JpaRepository<MusicTrack, Long> {
    List<MusicTrack> findByStatusOrderBySortOrderAscIdAsc(String status);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
}
