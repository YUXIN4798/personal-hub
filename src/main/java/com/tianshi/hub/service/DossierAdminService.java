package com.tianshi.hub.service;

import com.tianshi.hub.dto.DossierForm;
import com.tianshi.hub.entity.Dossier;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.DossierRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DossierAdminService {
    private static final int PAGE_SIZE = 10;
    private final DossierRepository repository;
    public DossierAdminService(DossierRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<Dossier> findDossiers(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public List<Dossier> findPublishedDossiers(){return repository.findByStatusOrderBySortOrderAscIdAsc("published");}
    @Transactional(readOnly=true) public Dossier findDossier(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("项目档案不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public Dossier create(DossierForm form){Dossier value=new Dossier(); apply(value,form); return repository.save(value);}
    @Transactional public Dossier update(Long id,DossierForm form){Dossier value=findDossier(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findDossier(id));}
    @Transactional(readOnly=true) public DossierForm toForm(Dossier value){DossierForm form=new DossierForm();form.setName(value.getName());form.setEn(value.getEn());form.setSub(value.getSub());form.setImage(value.getImage());form.setCategory(value.getCategory());form.setDateLabel(value.getDateLabel());form.setRoleLabel(value.getRoleLabel());form.setDescription(value.getDescription());form.setPanel(value.getPanel());form.setIcon(value.getIcon());form.setPlaceholder(value.isPlaceholder());form.setSlug(value.getSlug());form.setStatus(value.getStatus());form.setSortOrder(value.getSortOrder());return form;}
    private void apply(Dossier value,DossierForm form){value.setName(trim(form.getName()));value.setEn(trim(form.getEn()));value.setSub(trim(form.getSub()));value.setImage(trim(form.getImage()));value.setCategory(trim(form.getCategory()));value.setDateLabel(trim(form.getDateLabel()));value.setRoleLabel(trim(form.getRoleLabel()));value.setDescription(trim(form.getDescription()));value.setPanel(trim(form.getPanel()));value.setIcon(trim(form.getIcon()));value.setPlaceholder(form.isPlaceholder());value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}