package com.tianshi.hub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SystemStepForm {

    @NotBlank(message = "系统标识不能为空")
    @Size(max = 64)
    private String systemSlug;

    @NotBlank(message = "系统名称不能为空")
    @Size(max = 64)
    private String systemName;

    @NotBlank(message = "系统英文名不能为空")
    @Size(max = 64)
    private String systemEn;

    private Integer systemSort;

    @NotBlank(message = "步骤标识不能为空")
    @Size(max = 64)
    private String stepEn;

    @NotBlank(message = "步骤标题不能为空")
    @Size(max = 128)
    private String title;

    @NotBlank(message = "步骤说明不能为空")
    @Size(max = 1000)
    private String copyText;

    @Size(max = 255)
    private String labels;

    @NotBlank(message = "配图不能为空")
    @Size(max = 500)
    private String image;

    @Size(max = 64)
    private String panel;

    private Integer stepSort;

    private String status;

    public String getSystemSlug() { return systemSlug; } public void setSystemSlug(String v) { systemSlug = v; }
    public String getSystemName() { return systemName; } public void setSystemName(String v) { systemName = v; }
    public String getSystemEn() { return systemEn; } public void setSystemEn(String v) { systemEn = v; }
    public Integer getSystemSort() { return systemSort; } public void setSystemSort(Integer v) { systemSort = v; }
    public String getStepEn() { return stepEn; } public void setStepEn(String v) { stepEn = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getCopyText() { return copyText; } public void setCopyText(String v) { copyText = v; }
    public String getLabels() { return labels; } public void setLabels(String v) { labels = v; }
    public String getImage() { return image; } public void setImage(String v) { image = v; }
    public String getPanel() { return panel; } public void setPanel(String v) { panel = v; }
    public Integer getStepSort() { return stepSort; } public void setStepSort(Integer v) { stepSort = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
}
