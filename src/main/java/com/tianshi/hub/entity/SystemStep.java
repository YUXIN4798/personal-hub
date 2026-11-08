package com.tianshi.hub.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "system_steps")
@EntityListeners(AuditingEntityListener.class)
public class SystemStep {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "system_slug", nullable = false, length = 64) private String systemSlug;
    @Column(name = "system_name", nullable = false, length = 64) private String systemName;
    @Column(name = "system_en", nullable = false, length = 64) private String systemEn;
    @Column(name = "system_sort", nullable = false) private int systemSort;
    @Column(name = "step_en", nullable = false, length = 64) private String stepEn;
    @Column(nullable = false, length = 128) private String title;
    @Column(name = "copy_text", nullable = false, length = 1000) private String copyText;
    @Column(length = 255) private String labels;
    @Column(nullable = false, length = 500) private String image;
    @Column(length = 64) private String panel;
    @Column(name = "step_sort", nullable = false) private int stepSort;
    @Column(nullable = false, length = 32) private String status;
    @CreatedDate @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public String getSystemSlug() { return systemSlug; } public void setSystemSlug(String v) { systemSlug = v; }
    public String getSystemName() { return systemName; } public void setSystemName(String v) { systemName = v; }
    public String getSystemEn() { return systemEn; } public void setSystemEn(String v) { systemEn = v; }
    public int getSystemSort() { return systemSort; } public void setSystemSort(int v) { systemSort = v; }
    public String getStepEn() { return stepEn; } public void setStepEn(String v) { stepEn = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getCopyText() { return copyText; } public void setCopyText(String v) { copyText = v; }
    public String getLabels() { return labels; } public void setLabels(String v) { labels = v; }
    public String getImage() { return image; } public void setImage(String v) { image = v; }
    public String getPanel() { return panel; } public void setPanel(String v) { panel = v; }
    public int getStepSort() { return stepSort; } public void setStepSort(int v) { stepSort = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
}
