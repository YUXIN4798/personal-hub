package com.tianshi.hub.controller;

import com.tianshi.hub.dto.SystemStepForm;
import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.service.SystemStepAdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/systems")
public class SystemAdminController {

    private final SystemStepAdminService service;

    public SystemAdminController(SystemStepAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<SystemStep> steps = service.findSteps(page);
        if (steps.getTotalPages() > 0 && page >= steps.getTotalPages()) {
            return "redirect:/admin/systems?page=" + (steps.getTotalPages() - 1);
        }
        model.addAttribute("steps", steps);
        model.addAttribute("pageTitle", "创作系统");
        return "admin/systems/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("systemForm", new SystemStepForm());
        add(model, "新建流程步骤", "/admin/systems/new");
        return "admin/systems/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("systemForm") SystemStepForm form, BindingResult result, Model model) {
        if (result.hasErrors()) {
            add(model, "新建流程步骤", "/admin/systems/new");
            return "admin/systems/form";
        }
        try {
            service.create(form);
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            result.rejectValue("stepEn", "duplicate", "同一系统下该步骤标识已存在");
            add(model, "新建流程步骤", "/admin/systems/new");
            return "admin/systems/form";
        }
        return "redirect:/admin/systems";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        SystemStep step = service.findStep(id);
        model.addAttribute("systemForm", service.toForm(step));
        add(model, "编辑流程步骤", "/admin/systems/" + id + "/edit");
        return "admin/systems/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("systemForm") SystemStepForm form,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            add(model, "编辑流程步骤", "/admin/systems/" + id + "/edit");
            return "admin/systems/form";
        }
        try {
            service.update(id, form);
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            result.rejectValue("stepEn", "duplicate", "同一系统下该步骤标识已存在");
            add(model, "编辑流程步骤", "/admin/systems/" + id + "/edit");
            return "admin/systems/form";
        }
        return "redirect:/admin/systems";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/admin/systems";
    }

    private void add(Model model, String title, String action) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
    }
}
