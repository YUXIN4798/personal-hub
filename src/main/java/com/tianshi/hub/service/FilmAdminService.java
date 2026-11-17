package com.tianshi.hub.service;

import com.tianshi.hub.dto.FilmForm;
import com.tianshi.hub.entity.Film;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.FilmRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FilmAdminService {
    private static final int PAGE_SIZE = 50;
    private final FilmRepository repository;
    public FilmAdminService(FilmRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<Film> findFilms(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public Film findFilm(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("影像不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public Film create(FilmForm form){Film value=new Film(); apply(value,form); return repository.save(value);}
    @Transactional public Film update(Long id,FilmForm form){Film value=findFilm(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findFilm(id));}
    @Transactional(readOnly=true) public FilmForm toForm(Film value){FilmForm form=new FilmForm();form.setName(value.getName());form.setTitleEn(value.getTitleEn());form.setImage(value.getImage());form.setSrc(value.getSrc());form.setTag(value.getTag());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(Film value,FilmForm form){value.setName(trim(form.getName()));value.setTitleEn(trim(form.getTitleEn()));value.setImage(trim(form.getImage()));value.setSrc(trim(form.getSrc()));value.setTag(trim(form.getTag()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}
