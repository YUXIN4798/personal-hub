package com.tianshi.hub.controller;

import com.tianshi.hub.dto.WorldForm;
import com.tianshi.hub.entity.World;
import com.tianshi.hub.service.WorldAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/worlds")
public class WorldAdminController {
    private final WorldAdminService service;
    public WorldAdminController(WorldAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<World> worlds=service.findWorlds(page);model.addAttribute("worlds",worlds);model.addAttribute("pageTitle","视觉世界管理");return "admin/worlds/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("worldForm",new WorldForm());add(model,"新建视觉世界","/admin/worlds/new");return "admin/worlds/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("worldForm") WorldForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建视觉世界","/admin/worlds/new");return "admin/worlds/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建视觉世界","/admin/worlds/new");return "admin/worlds/form";}return "redirect:/admin/worlds";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){World world=service.findWorld(id);model.addAttribute("worldForm",service.toForm(world));add(model,"编辑视觉世界","/admin/worlds/"+id+"/edit");return "admin/worlds/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("worldForm") WorldForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑视觉世界","/admin/worlds/"+id+"/edit");return "admin/worlds/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑视觉世界","/admin/worlds/"+id+"/edit");return "admin/worlds/form";}return "redirect:/admin/worlds";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/worlds";}
    private void rejectSlug(WorldForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}
