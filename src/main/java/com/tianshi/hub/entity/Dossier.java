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
@Table(name = "dossiers")
@EntityListeners(AuditingEntityListener.class)
public class Dossier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=128) private String name;
    @Column(nullable=false,length=128) private String en;
    @Column(nullable=false,length=255) private String sub;
    @Column(nullable=false,length=500) private String image;
    @Column(nullable=false,length=128) private String category;
    @Column(name="date_label",nullable=false,length=128) private String dateLabel;
    @Column(name="role_label",nullable=false,length=128) private String roleLabel;
    @Column(nullable=false,length=2000) private String description;
    @Column(length=64) private String panel;
    @Column(length=32) private String icon;
    @Column(nullable=false) private boolean placeholder;
    @Column(nullable=false,unique=true,length=128) private String slug;
    @Column(nullable=false,length=32) private String status;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getEn(){return en;} public void setEn(String v){en=v;} public String getSub(){return sub;} public void setSub(String v){sub=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;} public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getDateLabel(){return dateLabel;} public void setDateLabel(String v){dateLabel=v;} public String getRoleLabel(){return roleLabel;} public void setRoleLabel(String v){roleLabel=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getPanel(){return panel;} public void setPanel(String v){panel=v;}
    public String getIcon(){return icon;} public void setIcon(String v){icon=v;} public boolean isPlaceholder(){return placeholder;} public void setPlaceholder(boolean v){placeholder=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}