package com.tianshi.hub.controller;

import com.tianshi.hub.service.SiteConfigKeys;
import com.tianshi.hub.service.SiteConfigService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** 首页文案：前端启动时拉取，覆盖 HomeIntro 与章节名。 */
@RestController
@RequestMapping("/api/site")
public class SiteApiController {

    private final SiteConfigService siteConfigService;

    public SiteApiController(SiteConfigService siteConfigService) {
        this.siteConfigService = siteConfigService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> site() {
        List<String> focus = new ArrayList<>();
        focus.add(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_1, SiteConfigKeys.DEFAULT_HERO_FOCUS_1));
        focus.add(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_2, SiteConfigKeys.DEFAULT_HERO_FOCUS_2));
        focus.add(siteConfigService.get(SiteConfigKeys.HERO_FOCUS_3, SiteConfigKeys.DEFAULT_HERO_FOCUS_3));

        Map<String, Object> name = new LinkedHashMap<>();
        name.put("first", siteConfigService.get(SiteConfigKeys.HERO_NAME_FIRST,
                SiteConfigKeys.DEFAULT_HERO_NAME_FIRST));
        name.put("last", siteConfigService.get(SiteConfigKeys.HERO_NAME_LAST,
                SiteConfigKeys.DEFAULT_HERO_NAME_LAST));
        name.put("zh", siteConfigService.get(SiteConfigKeys.HERO_NAME_ZH,
                SiteConfigKeys.DEFAULT_HERO_NAME_ZH));

        Map<String, Object> hero = new LinkedHashMap<>();
        hero.put("name", name);
        hero.put("focus", focus);
        hero.put("slogan", siteConfigService.get(SiteConfigKeys.HERO_SLOGAN, SiteConfigKeys.DEFAULT_HERO_SLOGAN));
        hero.put("internship",
                siteConfigService.get(SiteConfigKeys.HERO_INTERNSHIP, SiteConfigKeys.DEFAULT_HERO_INTERNSHIP));

        List<Map<String, String>> chapters = new ArrayList<>();
        for (SiteConfigKeys.ChapterDefault chapter : SiteConfigKeys.CHAPTERS) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("code", chapter.code());
            item.put("name", siteConfigService.get(
                    SiteConfigKeys.chapterNameKey(chapter.code()), chapter.name()));
            chapters.add(item);
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("hero", hero);
        data.put("chapters", chapters);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("data", data);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic())
                .body(body);
    }
}
