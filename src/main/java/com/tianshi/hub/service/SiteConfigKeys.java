package com.tianshi.hub.service;

import java.util.List;
import java.util.Locale;

public final class SiteConfigKeys {

    /** 新首页首屏：三行焦点文案、实习标签、标语。 */
    public static final String HERO_NAME_FIRST = "homepage.hero.name.first";
    public static final String HERO_NAME_LAST = "homepage.hero.name.last";
    public static final String HERO_NAME_ZH = "homepage.hero.name.zh";
    public static final String HERO_FOCUS_1 = "homepage.hero.focus1";
    public static final String HERO_FOCUS_2 = "homepage.hero.focus2";
    public static final String HERO_FOCUS_3 = "homepage.hero.focus3";
    public static final String HERO_SLOGAN = "homepage.hero.slogan";
    public static final String HERO_INTERNSHIP = "homepage.hero.internship";

    public static final String CHAPTER_PREFIX = "homepage.chapter.";

    /** 与前端 content.jsx 的章节顺序保持一致。 */
    public record ChapterDefault(String code, String name) {
    }

    public static final List<ChapterDefault> CHAPTERS = List.of(
            new ChapterDefault("SURFACE", "起点"),
            new ChapterDefault("PROFILE", "个人履历"),
            new ChapterDefault("COLLECTION", "作品目录"),
            new ChapterDefault("PROJECTS", "项目档案"),
            new ChapterDefault("WORLDS", "视觉世界"),
            new ChapterDefault("MOTION", "动态影像"),
            new ChapterDefault("SYSTEMS", "创作系统"),
            new ChapterDefault("JOURNAL", "创作手记")
    );

    public static String chapterNameKey(String code) {
        return CHAPTER_PREFIX + code.toLowerCase(Locale.ROOT) + ".name";
    }

    public static final String DEFAULT_HERO_NAME_FIRST = "Cao";
    public static final String DEFAULT_HERO_NAME_LAST = "Mingxuan";
    public static final String DEFAULT_HERO_NAME_ZH = "曹铭轩";
    public static final String DEFAULT_HERO_FOCUS_1 = "Java 全栈开发 / AI 应用开发";
    public static final String DEFAULT_HERO_FOCUS_2 = "AIGC 全流程创作、AI Agent 部署、Python / Vibcoding";
    public static final String DEFAULT_HERO_FOCUS_3 = "AI 应用落地 + MySQL 数据库 / ComfyUI 自研节点 / BeefTV……";
    public static final String DEFAULT_HERO_SLOGAN = "逻辑为骨，创意为形。";
    public static final String DEFAULT_HERO_INTERNSHIP = "2027 届 · 实习 / INTERNSHIP";

    /** 旧站首页字段，保留兼容；新首页设置不再编辑它们。 */
    public static final String HERO_TITLE = "homepage.hero.title";
    public static final String HERO_SUBTITLE = "homepage.hero.subtitle";
    public static final String PROJECTS_COUNT = "homepage.projects.count";
    public static final String NOTES_COUNT = "homepage.notes.count";
    public static final String RESOURCES_COUNT = "homepage.resources.count";
    public static final String DEFAULT_HERO_TITLE = "把想法\n做成系统。";
    public static final String DEFAULT_HERO_SUBTITLE = "曹铭轩 · Java 后端方向 · AI 应用实践者\n在真实项目里磨代码，在每次迭代里练判断。";
    public static final int DEFAULT_SECTION_COUNT = 3;

    private SiteConfigKeys() {
    }
}
