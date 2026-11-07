package com.tianshi.hub.controller;

import com.tianshi.hub.dto.PromptForm;
import com.tianshi.hub.entity.Prompt;
import com.tianshi.hub.service.PromptAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/prompts")
public class PromptAdminController {
    private final PromptAdminService service;
    public PromptAdminController(PromptAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<Prompt> prompts=service.findPrompts(page);model.addAttribute("prompts",prompts);model.addAttribute("pageTitle","提示词库管理");return "admin/prompts/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("promptForm",new PromptForm());add(model,"新建提示词","/admin/prompts/new");return "admin/prompts/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("promptForm") PromptForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建提示词","/admin/prompts/new");return "admin/prompts/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建提示词","/admin/prompts/new");return "admin/prompts/form";}return "redirect:/admin/prompts";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){Prompt prompt=service.findPrompt(id);model.addAttribute("promptForm",service.toForm(prompt));add(model,"编辑提示词","/admin/prompts/"+id+"/edit");return "admin/prompts/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("promptForm") PromptForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑提示词","/admin/prompts/"+id+"/edit");return "admin/prompts/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑提示词","/admin/prompts/"+id+"/edit");return "admin/prompts/form";}return "redirect:/admin/prompts";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/prompts";}
    private void rejectSlug(PromptForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}