package com.tianshi.hub.service;

import com.tianshi.hub.dto.ResourceLinkForm;
import com.tianshi.hub.entity.ResourceLink;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.ResourceLinkRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ResourceLinkAdminService {
    private static final int PAGE_SIZE = 20;
    private final ResourceLinkRepository repository;
    public ResourceLinkAdminService(ResourceLinkRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<ResourceLink> findLinks(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public List<ResourceLink> findPublishedLinks(){return repository.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public ResourceLink findLink(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("资源不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public ResourceLink create(ResourceLinkForm form){ResourceLink value=new ResourceLink(); apply(value,form); return repository.save(value);}
    @Transactional public ResourceLink update(Long id,ResourceLinkForm form){ResourceLink value=findLink(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findLink(id));}
    @Transactional(readOnly=true) public ResourceLinkForm toForm(ResourceLink value){ResourceLinkForm form=new ResourceLinkForm();form.setGroupName(value.getGroupName());form.setName(value.getName());form.setNote(value.getNote());form.setUrl(value.getUrl());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(ResourceLink value,ResourceLinkForm form){value.setGroupName(trim(form.getGroupName()));value.setName(trim(form.getName()));value.setNote(trim(form.getNote()));value.setUrl(trim(form.getUrl()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}