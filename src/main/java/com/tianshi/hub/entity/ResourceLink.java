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
@Table(name = "resource_links")
@EntityListeners(AuditingEntityListener.class)
public class ResourceLink {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="group_name",nullable=false,length=64) private String groupName;
    @Column(nullable=false,length=128) private String name;
    @Column(length=255) private String note;
    @Column(length=500) private String url;
    @Column(nullable=false,unique=true,length=128) private String slug;
    @Column(nullable=false,length=32) private String status;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
    public String getName(){return name;} public void setName(String v){name=v;} public String getNote(){return note;} public void setNote(String v){note=v;} public String getUrl(){return url;} public void setUrl(String v){url=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}