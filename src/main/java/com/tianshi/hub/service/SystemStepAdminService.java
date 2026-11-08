package com.tianshi.hub.service;

import com.tianshi.hub.dto.SystemStepForm;
import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.exception.ResourceNotFoundException;
import com.tianshi.hub.repository.SystemStepRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemStepAdminService {

    private static final int PAGE_SIZE = 20;
    private final SystemStepRepository repository;

    public SystemStepAdminService(SystemStepRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<SystemStep> findSteps(int page) {
        return repository.findAll(PageRequest.of(Math.max(0, page), PAGE_SIZE));
    }

    @Transactional(readOnly = true)
    public List<SystemStep> findPublishedSteps() {
        return repository.findByStatusOrderBySystemSortAscStepSortAscIdAsc("published");
    }

    @Transactional(readOnly = true)
    public SystemStep findStep(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("创作系统步骤不存在"));
    }

    @Transactional
    public SystemStep create(SystemStepForm form) {
        SystemStep step = new SystemStep();
        apply(step, form);
        return repository.save(step);
    }

    @Transactional
    public SystemStep update(Long id, SystemStepForm form) {
        SystemStep step = findStep(id);
        apply(step, form);
        return repository.save(step);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findStep(id));
    }

    @Transactional(readOnly = true)
    public SystemStepForm toForm(SystemStep step) {
        SystemStepForm form = new SystemStepForm();
        form.setSystemSlug(step.getSystemSlug());
        form.setSystemName(step.getSystemName());
        form.setSystemEn(step.getSystemEn());
        form.setSystemSort(step.getSystemSort());
        form.setStepEn(step.getStepEn());
        form.setTitle(step.getTitle());
        form.setCopyText(step.getCopyText());
        form.setLabels(step.getLabels());
        form.setImage(step.getImage());
        form.setPanel(step.getPanel());
        form.setStepSort(step.getStepSort());
        form.setStatus(step.getStatus());
        return form;
    }

    private void apply(SystemStep step, SystemStepForm form) {
        step.setSystemSlug(trim(form.getSystemSlug()));
        step.setSystemName(trim(form.getSystemName()));
        step.setSystemEn(trim(form.getSystemEn()));
        step.setSystemSort(form.getSystemSort() == null || form.getSystemSort() < 0 ? 0 : form.getSystemSort());
        step.setStepEn(trim(form.getStepEn()));
        step.setTitle(trim(form.getTitle()));
        step.setCopyText(trim(form.getCopyText()));
        step.setLabels(trim(form.getLabels()));
        step.setImage(trim(form.getImage()));
        step.setPanel(trim(form.getPanel()));
        step.setStepSort(form.getStepSort() == null || form.getStepSort() < 0 ? 0 : form.getStepSort());
        step.setStatus("published".equals(form.getStatus()) ? "published" : "draft");
    }

    private String trim(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
