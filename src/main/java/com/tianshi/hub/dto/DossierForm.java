package com.tianshi.hub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DossierForm {
    @NotBlank(message = "名称不能为空") @Size(max = 128, message = "名称不能超过 128 个字符") private String name;
    @NotBlank(message = "英文名不能为空") @Size(max = 128, message = "英文名不能超过 128 个字符") private String en;
    @NotBlank(message = "副标题不能为空") @Size(max = 255, message = "副标题不能超过 255 个字符") private String sub;
    @NotBlank(message = "图片不能为空") @Size(max = 500, message = "图片路径不能超过 500 个字符") private String image;
    @NotBlank(message = "领域不能为空") @Size(max = 128, message = "领域不能超过 128 个字符") private String category;
    @NotBlank(message = "时间不能为空") @Size(max = 128, message = "时间不能超过 128 个字符") private String dateLabel;
    @NotBlank(message = "参与角色不能为空") @Size(max = 128, message = "参与角色不能超过 128 个字符") private String roleLabel;
    @NotBlank(message = "描述不能为空") @Size(max = 2000, message = "描述不能超过 2000 个字符") private String description;
    @Size(max = 64, message = "详情面板不能超过 64 个字符") private String panel;
    @Size(max = 32, message = "图标不能超过 32 个字符") private String icon;
    private boolean placeholder;
    @NotBlank(message = "Slug 不能为空") @Size(max = 128, message = "Slug 不能超过 128 个字符") private String slug;
    @NotBlank(message = "状态不能为空") @Pattern(regexp = "published|draft", message = "状态不正确") private String status = "draft";
    @Min(value = 0, message = "排序号不能小于 0") private Integer sortOrder = 0;
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEn(){return en;} public void setEn(String v){en=v;}
    public String getSub(){return sub;} public void setSub(String v){sub=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDateLabel(){return dateLabel;} public void setDateLabel(String v){dateLabel=v;}
    public String getRoleLabel(){return roleLabel;} public void setRoleLabel(String v){roleLabel=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getPanel(){return panel;} public void setPanel(String v){panel=v;}
    public String getIcon(){return icon;} public void setIcon(String v){icon=v;}
    public boolean isPlaceholder(){return placeholder;} public void setPlaceholder(boolean v){placeholder=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Integer getSortOrder(){return sortOrder;} public void setSortOrder(Integer v){sortOrder=v;}
}