package com.tianshi.hub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "practices")
@EntityListeners(AuditingEntityListener.class)
public class Practice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="period_label",nullable=false,length=64) private String periodLabel;
    @Column(name="role_label",length=64) private String roleLabel;
    @Column(name="title",nullable=false,length=128) private String title;
    @Column(name="kind",length=128) private String kind;
    @Column(name="description",length=500) private String description;
    @Column(name="tools",length=255) private String tools;
    @Column(name="href",length=500) private String href;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;}
    public String getPeriodLabel(){return periodLabel;} public void setPeriodLabel(String v){periodLabel=v;}
    public String getRoleLabel(){return roleLabel;} public void setRoleLabel(String v){roleLabel=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getKind(){return kind;} public void setKind(String v){kind=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getTools(){return tools;} public void setTools(String v){tools=v;}
    public String getHref(){return href;} public void setHref(String v){href=v;}
    public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}