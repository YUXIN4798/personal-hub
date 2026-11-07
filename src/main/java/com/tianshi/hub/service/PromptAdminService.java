package com.tianshi.hub.service;

import com.tianshi.hub.dto.PromptForm;
import com.tianshi.hub.entity.Prompt;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.PromptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PromptAdminService {
    private static final int PAGE_SIZE = 10;
    private final PromptRepository repository;
    public PromptAdminService(PromptRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<Prompt> findPrompts(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public List<Prompt> findPublishedPrompts(){return repository.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public Prompt findPrompt(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("提示词不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public Prompt create(PromptForm form){Prompt value=new Prompt(); apply(value,form); return repository.save(value);}
    @Transactional public Prompt update(Long id,PromptForm form){Prompt value=findPrompt(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findPrompt(id));}
    @Transactional(readOnly=true) public PromptForm toForm(Prompt value){PromptForm form=new PromptForm();form.setName(value.getName());form.setImage(value.getImage());form.setText(value.getText());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(Prompt value,PromptForm form){value.setName(trim(form.getName()));value.setImage(trim(form.getImage()));value.setText(trim(form.getText()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}