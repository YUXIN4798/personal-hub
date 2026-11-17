package com.tianshi.hub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class WorkForm {
    @NotBlank(message = "名称不能为空") @Size(max = 128, message = "名称不能超过 128 个字符")
    private String name;
    @NotBlank(message = "英文名不能为空") @Size(max = 128, message = "英文名不能超过 128 个字符")
    private String en;
    @NotBlank(message = "类型不能为空") @Size(max = 32, message = "类型不能超过 32 个字符")
    private String kind;
    @NotBlank(message = "图片不能为空") @Size(max = 500, message = "图片路径不能超过 500 个字符")
    private String image;
    @Size(max = 500, message = "视频路径不能超过 500 个字符") private String src;
    @Size(max = 255, message = "副标题不能超过 255 个字符") private String meta;
    @Size(max = 64, message = "详情面板不能超过 64 个字符") private String panel;
    @Size(max = 1000, message = "简介不能超过 1000 个字符") private String note;
    @NotBlank(message = "Slug 不能为空") @Size(max = 128, message = "Slug 不能超过 128 个字符") private String slug;
    @NotBlank(message = "状态不能为空") @Pattern(regexp = "published|draft", message = "状态不正确") private String status = "draft";
    @Min(value = 0, message = "排序号不能小于 0") private Integer sortOrder = 0;
    public String getSrc(){return src;} public void setSrc(String v){src=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEn(){return en;} public void setEn(String v){en=v;}
    public String getKind(){return kind;} public void setKind(String v){kind=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;}
    public String getMeta(){return meta;} public void setMeta(String v){meta=v;}
    public String getPanel(){return panel;} public void setPanel(String v){panel=v;}
    public String getNote(){return note;} public void setNote(String v){note=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
}