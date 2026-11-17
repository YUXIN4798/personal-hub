package com.tianshi.hub.service;

import com.tianshi.hub.dto.WorkForm;
import com.tianshi.hub.entity.Work;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.WorkRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkAdminService {
    private static final int PAGE_SIZE = 10;
    private final WorkRepository repository;
    public WorkAdminService(WorkRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<Work> findWorks(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public List<Work> findPublishedWorks(){return repository.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public Work findWork(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("作品不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public Work create(WorkForm form){Work value=new Work(); apply(value,form); return repository.save(value);}
    @Transactional public Work update(Long id,WorkForm form){Work value=findWork(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findWork(id));}
    @Transactional(readOnly=true) public WorkForm toForm(Work value){WorkForm form=new WorkForm();form.setName(value.getName());form.setEn(value.getEn());form.setKind(value.getKind());form.setImage(value.getImage());form.setMeta(value.getMeta());form.setPanel(value.getPanel());form.setNote(value.getNote());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(Work value,WorkForm form){value.setName(trim(form.getName()));value.setEn(trim(form.getEn()));value.setKind(trim(form.getKind()));value.setImage(trim(form.getImage()));value.setSrc(trim(form.getSrc()));value.setMeta(trim(form.getMeta()));value.setPanel(trim(form.getPanel()));value.setNote(trim(form.getNote()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}