package com.tianshi.hub.controller;

import com.tianshi.hub.dto.MusicTrackForm;
import com.tianshi.hub.entity.MusicTrack;
import com.tianshi.hub.service.MusicAdminService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/music")
public class MusicAdminController {

    private final MusicAdminService service;

    public MusicAdminController(MusicAdminService service) {
        this.service = service;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<MusicTrack> tracks = service.findTracks(page);
        if (tracks.getTotalPages() > 0 && page >= tracks.getTotalPages()) {
            return "redirect:/admin/music?page=" + (tracks.getTotalPages() - 1);
        }
        model.addAttribute("tracks", tracks);
        model.addAttribute("pageTitle", "音乐管理");
        return "admin/music/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("musicForm", new MusicTrackForm());
        add(model, "新建曲目", "/admin/music/new");
        return "admin/music/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("musicForm") MusicTrackForm form, BindingResult result, Model model) {
        rejectSlug(form, null, result);
        if (result.hasErrors()) {
            add(model, "新建曲目", "/admin/music/new");
            return "admin/music/form";
        }
        try {
            service.create(form);
        } catch (DataIntegrityViolationException exception) {
            result.rejectValue("slug", "duplicate", "Slug 已存在");
            add(model, "新建曲目", "/admin/music/new");
            return "admin/music/form";
        }
        return "redirect:/admin/music";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        MusicTrack track = service.findTrack(id);
        model.addAttribute("musicForm", service.toForm(track));
        add(model, "编辑曲目", "/admin/music/" + id + "/edit");
        return "admin/music/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("musicForm") MusicTrackForm form,
                       BindingResult result, Model model) {
        rejectSlug(form, id, result);
        if (result.hasErrors()) {
            add(model, "编辑曲目", "/admin/music/" + id + "/edit");
            return "admin/music/form";
        }
        try {
            service.update(id, form);
        } catch (DataIntegrityViolationException exception) {
            result.rejectValue("slug", "duplicate", "Slug 已存在");
            add(model, "编辑曲目", "/admin/music/" + id + "/edit");
            return "admin/music/form";
        }
        return "redirect:/admin/music";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "redirect:/admin/music";
    }

    private void rejectSlug(MusicTrackForm form, Long excluded, BindingResult result) {
        if (form.getSlug() != null && service.slugExists(form.getSlug().trim(), excluded)) {
            result.rejectValue("slug", "duplicate", "Slug 已存在");
        }
    }

    private void add(Model model, String title, String action) {
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
    }
}
