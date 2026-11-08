package com.tianshi.hub.dto;

import java.util.ArrayList;
import java.util.List;

/** 与前台首屏（HomeIntro）和左侧章节导航对齐。 */
public class SiteConfigForm {

    private String nameFirst;
    private String nameLast;
    private String nameZh;
    private String focus1;
    private String focus2;
    private String focus3;
    private String slogan;
    private String internship;
    private List<ChapterField> chapters = new ArrayList<>();

    public String getNameFirst() {
        return nameFirst;
    }

    public void setNameFirst(String nameFirst) {
        this.nameFirst = nameFirst;
    }

    public String getNameLast() {
        return nameLast;
    }

    public void setNameLast(String nameLast) {
        this.nameLast = nameLast;
    }

    public String getNameZh() {
        return nameZh;
    }

    public void setNameZh(String nameZh) {
        this.nameZh = nameZh;
    }

    public String getFocus1() {
        return focus1;
    }

    public void setFocus1(String focus1) {
        this.focus1 = focus1;
    }

    public String getFocus2() {
        return focus2;
    }

    public void setFocus2(String focus2) {
        this.focus2 = focus2;
    }

    public String getFocus3() {
        return focus3;
    }

    public void setFocus3(String focus3) {
        this.focus3 = focus3;
    }

    public String getSlogan() {
        return slogan;
    }

    public void setSlogan(String slogan) {
        this.slogan = slogan;
    }

    public String getInternship() {
        return internship;
    }

    public void setInternship(String internship) {
        this.internship = internship;
    }

    public List<ChapterField> getChapters() {
        return chapters;
    }

    public void setChapters(List<ChapterField> chapters) {
        this.chapters = chapters == null ? new ArrayList<>() : chapters;
    }

    public static class ChapterField {

        private String code;
        private String name;

        public ChapterField() {
        }

        public ChapterField(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
