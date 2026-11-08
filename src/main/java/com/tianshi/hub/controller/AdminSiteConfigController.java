package com.tianshi.hub.controller;

import com.tianshi.hub.dto.SiteConfigForm;
import com.tianshi.hub.service.SiteConfigKeys;
import com.tianshi.hub.service.SiteConfigService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/site-config")
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    public AdminSiteConfigController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    @GetMapping
    public String editForm(Model model) {
        model.addAttribute("siteConfigForm", buildForm());
        model.addAttribute("pageTitle", "首页设置");
        return "admin/site-config/form";
    }

    @PostMapping
    public String update(@ModelAttribute("siteConfigForm") SiteConfigForm form, RedirectAttributes redirectAttributes) {
        siteConfigService.upsert(SiteConfigKeys.HERO_NAME_FIRST,
                value(form.getNameFirst(), SiteConfigKeys.DEFAULT_HERO_NAME_FIRST));
        siteConfigService.upsert(SiteConfigKeys.HERO_NAME_LAST,
                value(form.getNameLast(), SiteConfigKeys.DEFAULT_HERO_NAME_LAST));
        siteConfigService.upsert(SiteConfigKeys.HERO_NAME_ZH,
                value(form.getNameZh(), SiteConfigKeys.DEFAULT_HERO_NAME_ZH));
        siteConfigService.upsert(SiteConfigKeys.HERO_FOCUS_1, value(form.getFocus1(), SiteConfigKeys.DEFAULT_HERO_FOCUS_1));
        siteConfigService.upsert(SiteConfigKeys.HERO_FOCUS_2, value(form.getFocus2(), SiteConfigKeys.DEFAULT_HERO_FOCUS_2));
        siteConfigService.upsert(SiteConfigKeys.HERO_FOCUS_3, value(form.getFocus3(), SiteConfigKeys.DEFAULT_HERO_FOCUS_3));
        siteConfigService.upsert(SiteConfigKeys.HERO_SLOGAN, value(form.getSlogan(), SiteConfigKeys.DEFAULT_HERO_SLOGAN));
        siteConfigService.upsert(SiteConfigKeys.HERO_INTERNSHIP,
                value(form.getInternship(), SiteConfigKeys.DEFAULT_HERO_INTERNSHIP));

        List<SiteConfigForm.ChapterField> chapters = form.getChapters();
        for (int index = 0; index < SiteConfigKeys.CHAPTERS.size(); index++) {
            SiteConfigKeys.ChapterDefault chapter = SiteConfigKeys.CHAPTERS.get(index);
            SiteConfigForm.ChapterField submitted =
                    chapters != null && chapters.size() > index ? chapters.get(index) : null;
            siteConfigService.upsert(SiteConfigKeys.chapterNameKey(chapter.code()),
                    value(submitted == null ? null : submitted.getName(), chapter.name()));
        }

        redirectAttributes.addFlashAttribute("successMessage", "首页设置已保存");
        return "redirect:/admin/site-config";
    }

    private SiteConfigForm buildForm() {
        SiteConfigForm form = new SiteConfigForm();
        form.setNameFirst(siteConfigService.get(SiteConfigKeys.HERO_NAME_FIRST, SiteConfigKeys.DEFAULT_HERO_NAME_FIRST));
        form.setNameLast(siteConfigService.get(SiteConfigKeys.HERO_NAME_LAST, SiteConfigKeys.DEFAULT_HERO_NAME_LAST));
        form.setNameZh(siteConfigService.get(SiteConfigKeys.HERO_NAME_ZH, SiteConfigKeys.DEFAULT_HERO_NAME_ZH));
        form.setFocus1(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_1, SiteConfigKeys.DEFAULT_HERO_FOCUS_1));
        form.setFocus2(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_2, SiteConfigKeys.DEFAULT_HERO_FOCUS_2));
        form.setFocus3(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_3, SiteConfigKeys.DEFAULT_HERO_FOCUS_3));
        form.setSlogan(siteConfigService.get(SiteConfigKeys.HERO_SLOGAN, SiteConfigKeys.DEFAULT_HERO_SLOGAN));
        form.setInternship(
                siteConfigService.get(SiteConfigKeys.HERO_INTERNSHIP, SiteConfigKeys.DEFAULT_HERO_INTERNSHIP));

        List<SiteConfigForm.ChapterField> chapters = new ArrayList<>();
        for (SiteConfigKeys.ChapterDefault chapter : SiteConfigKeys.CHAPTERS) {
            chapters.add(new SiteConfigForm.ChapterField(
                    chapter.code(),
                    siteConfigService.get(SiteConfigKeys.chapterNameKey(chapter.code()), chapter.name())
            ));
        }
        form.setChapters(chapters);
        return form;
    }

    private String value(String submitted, String fallback) {
        return submitted == null || submitted.isBlank() ? fallback : submitted.trim();
    }
}
