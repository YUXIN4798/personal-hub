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
@Table(name="films")
@EntityListeners(AuditingEntityListener.class)
public class Film {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=128) private String name;
    @Column(name="title_en",nullable=false,length=255) private String titleEn;
    @Column(nullable=false,length=500) private String image;
    @Column(nullable=false,length=500) private String src;
    @Column(length=128) private String tag;
    @Column(nullable=false,unique=true,length=128) private String slug;
    @Column(nullable=false,length=32) private String status;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;} public String getTitleEn(){return titleEn;} public void setTitleEn(String v){titleEn=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;} public String getSrc(){return src;} public void setSrc(String v){src=v;} public String getTag(){return tag;} public void setTag(String v){tag=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}