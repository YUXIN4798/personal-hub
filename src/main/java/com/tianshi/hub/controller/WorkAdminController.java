package com.tianshi.hub.controller;

import com.tianshi.hub.dto.WorkForm;
import com.tianshi.hub.entity.Work;
import com.tianshi.hub.service.WorkAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/works")
public class WorkAdminController {
    private final WorkAdminService service;
    public WorkAdminController(WorkAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<Work> works=service.findWorks(page);model.addAttribute("works",works);model.addAttribute("pageTitle","作品目录管理");return "admin/works/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("workForm",new WorkForm());add(model,"新建作品","/admin/works/new");return "admin/works/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("workForm") WorkForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建作品","/admin/works/new");return "admin/works/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建作品","/admin/works/new");return "admin/works/form";}return "redirect:/admin/works";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){Work work=service.findWork(id);model.addAttribute("workForm",service.toForm(work));add(model,"编辑作品","/admin/works/"+id+"/edit");return "admin/works/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("workForm") WorkForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑作品","/admin/works/"+id+"/edit");return "admin/works/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑作品","/admin/works/"+id+"/edit");return "admin/works/form";}return "redirect:/admin/works";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/works";}
    private void rejectSlug(WorkForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}