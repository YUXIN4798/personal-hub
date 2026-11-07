package com.tianshi.hub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PromptForm {
    @NotBlank(message = "名称不能为空") @Size(max = 128, message = "名称不能超过 128 个字符") private String name;
    @NotBlank(message = "图片不能为空") @Size(max = 500, message = "图片路径不能超过 500 个字符") private String image;
    @NotBlank(message = "提示词不能为空") private String text;
    @NotBlank(message = "Slug 不能为空") @Size(max = 128, message = "Slug 不能超过 128 个字符") private String slug;
    @NotBlank(message = "状态不能为空") @Pattern(regexp = "published|draft", message = "状态不正确") private String status = "draft";
    @Min(value = 0, message = "排序号不能小于 0") private Integer sortOrder = 0;
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;}
    public String getText(){return text;} public void setText(String v){text=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
}