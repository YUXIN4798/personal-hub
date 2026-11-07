package com.tianshi.hub.controller;

import com.tianshi.hub.dto.JournalEntryForm;
import com.tianshi.hub.entity.JournalEntry;
import com.tianshi.hub.service.JournalEntryAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/journal")
public class JournalEntryAdminController {
    private final JournalEntryAdminService service;
    public JournalEntryAdminController(JournalEntryAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<JournalEntry> entries=service.findEntries(page);model.addAttribute("entries",entries);model.addAttribute("pageTitle","创作手记管理");return "admin/journal/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("journalForm",new JournalEntryForm());add(model,"新建创作手记","/admin/journal/new");return "admin/journal/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("journalForm") JournalEntryForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建创作手记","/admin/journal/new");return "admin/journal/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建创作手记","/admin/journal/new");return "admin/journal/form";}return "redirect:/admin/journal";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){JournalEntry entry=service.findEntry(id);model.addAttribute("journalForm",service.toForm(entry));add(model,"编辑创作手记","/admin/journal/"+id+"/edit");return "admin/journal/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("journalForm") JournalEntryForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑创作手记","/admin/journal/"+id+"/edit");return "admin/journal/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑创作手记","/admin/journal/"+id+"/edit");return "admin/journal/form";}return "redirect:/admin/journal";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/journal";}
    private void rejectSlug(JournalEntryForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}