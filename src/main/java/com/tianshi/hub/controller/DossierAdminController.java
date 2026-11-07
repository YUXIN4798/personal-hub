package com.tianshi.hub.controller;

import com.tianshi.hub.dto.DossierForm;
import com.tianshi.hub.entity.Dossier;
import com.tianshi.hub.service.DossierAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/dossiers")
public class DossierAdminController {
    private final DossierAdminService service;
    public DossierAdminController(DossierAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<Dossier> dossiers=service.findDossiers(page);model.addAttribute("dossiers",dossiers);model.addAttribute("pageTitle","项目档案管理");return "admin/dossiers/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("dossierForm",new DossierForm());add(model,"新建项目档案","/admin/dossiers/new");return "admin/dossiers/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("dossierForm") DossierForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建项目档案","/admin/dossiers/new");return "admin/dossiers/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建项目档案","/admin/dossiers/new");return "admin/dossiers/form";}return "redirect:/admin/dossiers";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){Dossier dossier=service.findDossier(id);model.addAttribute("dossierForm",service.toForm(dossier));add(model,"编辑项目档案","/admin/dossiers/"+id+"/edit");return "admin/dossiers/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("dossierForm") DossierForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑项目档案","/admin/dossiers/"+id+"/edit");return "admin/dossiers/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑项目档案","/admin/dossiers/"+id+"/edit");return "admin/dossiers/form";}return "redirect:/admin/dossiers";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/dossiers";}
    private void rejectSlug(DossierForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}