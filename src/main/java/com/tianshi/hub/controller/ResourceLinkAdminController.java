package com.tianshi.hub.controller;

import com.tianshi.hub.dto.ResourceLinkForm;
import com.tianshi.hub.entity.ResourceLink;
import com.tianshi.hub.service.ResourceLinkAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/resource-links")
public class ResourceLinkAdminController {
    private final ResourceLinkAdminService service;
    public ResourceLinkAdminController(ResourceLinkAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<ResourceLink> links=service.findLinks(page);model.addAttribute("links",links);model.addAttribute("pageTitle","资源库管理");return "admin/resource-links/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("linkForm",new ResourceLinkForm());add(model,"新建资源","/admin/resource-links/new");return "admin/resource-links/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("linkForm") ResourceLinkForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建资源","/admin/resource-links/new");return "admin/resource-links/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建资源","/admin/resource-links/new");return "admin/resource-links/form";}return "redirect:/admin/resource-links";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){ResourceLink link=service.findLink(id);model.addAttribute("linkForm",service.toForm(link));add(model,"编辑资源","/admin/resource-links/"+id+"/edit");return "admin/resource-links/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("linkForm") ResourceLinkForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑资源","/admin/resource-links/"+id+"/edit");return "admin/resource-links/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑资源","/admin/resource-links/"+id+"/edit");return "admin/resource-links/form";}return "redirect:/admin/resource-links";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/resource-links";}
    private void rejectSlug(ResourceLinkForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}