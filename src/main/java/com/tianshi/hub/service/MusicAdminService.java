package com.tianshi.hub.service;

import com.tianshi.hub.dto.MusicTrackForm;
import com.tianshi.hub.entity.MusicTrack;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.MusicTrackRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MusicAdminService {

    private static final int PAGE_SIZE = 10;
    private final MusicTrackRepository repository;

    public MusicAdminService(MusicTrackRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<MusicTrack> findTracks(int page) {
        return repository.findAll(PageRequest.of(Math.max(0, page), PAGE_SIZE,
                Sort.by(Sort.Direction.ASC, "sortOrder").and(Sort.by(Sort.Direction.ASC, "id"))));
    }

    @Transactional(readOnly = true)
    public List<MusicTrack> findPublishedTracks() {
        return repository.findByStatusOrderBySortOrderAscIdAsc("published");
    }

    @Transactional(readOnly = true)
    public MusicTrack findTrack(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("曲目不存在"));
    }

    @Transactional(readOnly = true)
    public boolean slugExists(String slug, Long excludedId) {
        return excludedId == null ? repository.existsBySlug(slug) : repository.existsBySlugAndIdNot(slug, excludedId);
    }

    @Transactional
    public MusicTrack create(MusicTrackForm form) {
        MusicTrack track = new MusicTrack();
        apply(track, form);
        return repository.save(track);
    }

    @Transactional
    public MusicTrack update(Long id, MusicTrackForm form) {
        MusicTrack track = findTrack(id);
        apply(track, form);
        return repository.save(track);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findTrack(id));
    }

    @Transactional(readOnly = true)
    public MusicTrackForm toForm(MusicTrack track) {
        MusicTrackForm form = new MusicTrackForm();
        form.setTitle(track.getTitle());
        form.setSrc(track.getSrc());
        form.setArtist(track.getArtist());
        form.setComposer(track.getComposer());
        form.setIsrc(track.getIsrc());
        form.setSlug(track.getSlug());
        form.setStatus(track.getStatus());
        form.setSortOrder(track.getSortOrder());
        return form;
    }

    private void apply(MusicTrack track, MusicTrackForm form) {
        track.setTitle(trim(form.getTitle()));
        track.setSrc(trim(form.getSrc()));
        track.setArtist(trim(form.getArtist()) == null ? "" : trim(form.getArtist()));
        track.setComposer(trim(form.getComposer()));
        track.setIsrc(trim(form.getIsrc()));
        track.setSlug(trim(form.getSlug()));
        track.setStatus("published".equals(form.getStatus()) ? "published" : "draft");
        track.setSortOrder(form.getSortOrder() == null || form.getSortOrder() < 0 ? 0 : form.getSortOrder());
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
