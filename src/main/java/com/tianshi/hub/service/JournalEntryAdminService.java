package com.tianshi.hub.service;

import com.tianshi.hub.dto.JournalEntryForm;
import com.tianshi.hub.entity.JournalEntry;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.JournalEntryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JournalEntryAdminService {
    private static final int PAGE_SIZE = 10;
    private final JournalEntryRepository repository;
    public JournalEntryAdminService(JournalEntryRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<JournalEntry> findEntries(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public List<JournalEntry> findPublishedEntries(){return repository.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public JournalEntry findEntry(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("创作手记不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public JournalEntry create(JournalEntryForm form){JournalEntry value=new JournalEntry(); apply(value,form); return repository.save(value);}
    @Transactional public JournalEntry update(Long id,JournalEntryForm form){JournalEntry value=findEntry(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findEntry(id));}
    @Transactional(readOnly=true) public JournalEntryForm toForm(JournalEntry value){JournalEntryForm form=new JournalEntryForm();form.setTitle(value.getTitle());form.setDateLabel(value.getDateLabel());form.setTag(value.getTag());form.setImage(value.getImage());form.setDescription(value.getDescription());form.setPanel(value.getPanel());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(JournalEntry value,JournalEntryForm form){value.setTitle(trim(form.getTitle()));value.setDateLabel(trim(form.getDateLabel()));value.setTag(trim(form.getTag()));value.setImage(trim(form.getImage()));value.setDescription(trim(form.getDescription()));value.setPanel(trim(form.getPanel()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}