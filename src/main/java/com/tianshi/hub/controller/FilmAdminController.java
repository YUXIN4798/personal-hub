package com.tianshi.hub.controller;

import com.tianshi.hub.dto.FilmForm;
import com.tianshi.hub.entity.Film;
import com.tianshi.hub.service.FilmAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/films")
public class FilmAdminController {
    private final FilmAdminService service;
    public FilmAdminController(FilmAdminService service){this.service=service;}
    @GetMapping public String list(@RequestParam(defaultValue="0") int page,Model model){Page<Film> films=service.findFilms(page);if(films.getTotalPages()>0&&page>=films.getTotalPages()){return "redirect:/admin/films?page="+(films.getTotalPages()-1);}model.addAttribute("films",films);model.addAttribute("pageTitle","动态影像管理");return "admin/films/list";}
    @GetMapping("/new") public String createForm(Model model){model.addAttribute("filmForm",new FilmForm());add(model,"新建动态影像","/admin/films/new");return "admin/films/form";}
    @PostMapping("/new") public String create(@Valid @ModelAttribute("filmForm") FilmForm form,BindingResult result,Model model){rejectSlug(form,null,result);if(result.hasErrors()){add(model,"新建动态影像","/admin/films/new");return "admin/films/form";}try{service.create(form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"新建动态影像","/admin/films/new");return "admin/films/form";}return "redirect:/admin/films";}
    @GetMapping("/{id}/edit") public String editForm(@PathVariable Long id,Model model){Film film=service.findFilm(id);model.addAttribute("filmForm",service.toForm(film));add(model,"编辑动态影像","/admin/films/"+id+"/edit");return "admin/films/form";}
    @PostMapping("/{id}/edit") public String edit(@PathVariable Long id,@Valid @ModelAttribute("filmForm") FilmForm form,BindingResult result,Model model){rejectSlug(form,id,result);if(result.hasErrors()){add(model,"编辑动态影像","/admin/films/"+id+"/edit");return "admin/films/form";}try{service.update(id,form);}catch(DataIntegrityViolationException ex){result.rejectValue("slug","duplicate","Slug 已存在");add(model,"编辑动态影像","/admin/films/"+id+"/edit");return "admin/films/form";}return "redirect:/admin/films";}
    @PostMapping("/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/admin/films";}
    private void rejectSlug(FilmForm form,Long excluded,BindingResult result){if(form.getSlug()!=null&&service.slugExists(form.getSlug().trim(),excluded))result.rejectValue("slug","duplicate","Slug 已存在");}
    private void add(Model model,String title,String action){model.addAttribute("pageTitle",title);model.addAttribute("formAction",action);}
}
