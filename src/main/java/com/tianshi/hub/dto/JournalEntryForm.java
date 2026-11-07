package com.tianshi.hub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class JournalEntryForm {
    @NotBlank(message = "标题不能为空") @Size(max = 200, message = "标题不能超过 200 个字符") private String title;
    @NotBlank(message = "日期不能为空") @Size(max = 64, message = "日期不能超过 64 个字符") private String dateLabel;
    @NotBlank(message = "标签不能为空") @Size(max = 64, message = "标签不能超过 64 个字符") private String tag;
    @NotBlank(message = "图片不能为空") @Size(max = 500, message = "图片路径不能超过 500 个字符") private String image;
    @NotBlank(message = "描述不能为空") @Size(max = 1000, message = "描述不能超过 1000 个字符") private String description;
    @Size(max = 64, message = "详情面板不能超过 64 个字符") private String panel;
    @NotBlank(message = "Slug 不能为空") @Size(max = 128, message = "Slug 不能超过 128 个字符") private String slug;
    @NotBlank(message = "状态不能为空") @Pattern(regexp = "published|draft", message = "状态不正确") private String status = "draft";
    @Min(value = 0, message = "排序号不能小于 0") private Integer sortOrder = 0;
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDateLabel(){return dateLabel;} public void setDateLabel(String v){dateLabel=v;}
    public String getTag(){return tag;} public void setTag(String v){tag=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getPanel(){return panel;} public void setPanel(String v){panel=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
}