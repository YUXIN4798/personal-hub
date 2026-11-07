package com.tianshi.hub.service;

import com.tianshi.hub.dto.WorldForm;
import com.tianshi.hub.entity.World;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.WorldRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorldAdminService {
    private static final int PAGE_SIZE = 10;
    private final WorldRepository repository;
    public WorldAdminService(WorldRepository repository){this.repository=repository;}
    @Transactional(readOnly=true) public Page<World> findWorlds(int page){return repository.findAll(PageRequest.of(Math.max(0,page),PAGE_SIZE,Sort.by(Sort.Direction.ASC,"sortOrder").and(Sort.by(Sort.Direction.ASC,"id"))));}
    @Transactional(readOnly=true) public World findWorld(Long id){return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("视觉世界不存在"));}
    @Transactional(readOnly=true) public boolean slugExists(String slug,Long excludedId){return excludedId==null?repository.existsBySlug(slug):repository.existsBySlugAndIdNot(slug,excludedId);}
    @Transactional public World create(WorldForm form){World value=new World(); apply(value,form); return repository.save(value);}
    @Transactional public World update(Long id,WorldForm form){World value=findWorld(id); apply(value,form); return repository.save(value);}
    @Transactional public void delete(Long id){repository.delete(findWorld(id));}
    @Transactional(readOnly=true) public WorldForm toForm(World value){WorldForm form=new WorldForm(); form.setName(value.getName()); form.setTitleEn(value.getTitleEn()); form.setDescription(value.getDescription()); form.setImage(value.getImage()); form.setTint(value.getTint()); form.setSlug(value.getSlug()); form.setStatus(value.getStatus()); form.setSortOrder(value.getSortOrder()); return form;}
    private void apply(World value,WorldForm form){value.setName(trim(form.getName()));value.setTitleEn(trim(form.getTitleEn()));value.setDescription(trim(form.getDescription()));value.setImage(trim(form.getImage()));value.setTint(trim(form.getTint()));value.setSlug(trim(form.getSlug()));value.setStatus("published".equals(form.getStatus())?"published":"draft");value.setSortOrder(form.getSortOrder()==null||form.getSortOrder()<0?0:form.getSortOrder());}
    private String trim(String value){return value==null||value.isBlank()?null:value.trim();}
}
