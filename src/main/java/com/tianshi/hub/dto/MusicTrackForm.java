package com.tianshi.hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MusicTrackForm {

    @NotBlank(message = "标题不能为空")
    @Size(max = 128, message = "标题过长")
    private String title;

    @NotBlank(message = "文件地址不能为空")
    @Size(max = 500, message = "文件地址过长")
    private String src;

    @Size(max = 128, message = "艺人名过长")
    private String artist;

    @Size(max = 128, message = "作曲过长")
    private String composer;

    @Size(max = 64, message = "ISRC 过长")
    private String isrc;

    @NotBlank(message = "Slug 不能为空")
    @Size(max = 128, message = "Slug 过长")
    private String slug;

    private String status;

    private Integer sortOrder;

    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getSrc() { return src; } public void setSrc(String v) { src = v; }
    public String getArtist() { return artist; } public void setArtist(String v) { artist = v; }
    public String getComposer() { return composer; } public void setComposer(String v) { composer = v; }
    public String getIsrc() { return isrc; } public void setIsrc(String v) { isrc = v; }
    public String getSlug() { return slug; } public void setSlug(String v) { slug = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
    public Integer getSortOrder() { return sortOrder; } public void setSortOrder(Integer v) { sortOrder = v; }
}
