package com.tianshi.hub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ResourceLinkForm {
    @NotBlank(message = "分组不能为空") @Size(max = 64, message = "分组不能超过 64 个字符") private String groupName;
    @NotBlank(message = "名称不能为空") @Size(max = 128, message = "名称不能超过 128 个字符") private String name;
    @Size(max = 255, message = "说明不能超过 255 个字符") private String note;
    @Size(max = 500, message = "链接不能超过 500 个字符") @Pattern(regexp = "(?i)^$|^(https?://[^\\s\\\\]+|/(?!/)[^\\s\\\\]*)$", message = "链接只能使用 http://、https:// 或站内 / 开头路径，且不能含反斜杠") private String url;
    @NotBlank(message = "Slug 不能为空") @Size(max = 128, message = "Slug 不能超过 128 个字符") private String slug;
    @NotBlank(message = "状态不能为空") @Pattern(regexp = "published|draft", message = "状态不正确") private String status = "draft";
    @Min(value = 0, message = "排序号不能小于 0") private Integer sortOrder = 0;
    public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getNote(){return note;} public void setNote(String v){note=v;} public String getUrl(){return url;} public void setUrl(String v){url=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
}