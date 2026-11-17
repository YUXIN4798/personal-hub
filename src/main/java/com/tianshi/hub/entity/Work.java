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
@Table(name = "works")
@EntityListeners(AuditingEntityListener.class)
public class Work {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=128) private String name;
    @Column(nullable=false,length=128) private String en;
    @Column(nullable=false,length=32) private String kind;
    @Column(nullable=false,length=500) private String image;
    @Column(length=500) private String src;
    @Column(length=255) private String meta;
    @Column(length=64) private String panel;
    @Column(length=1000) private String note;
    @Column(nullable=false,unique=true,length=128) private String slug;
    @Column(nullable=false,length=32) private String status;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getEn(){return en;} public void setEn(String v){en=v;} public String getKind(){return kind;} public void setKind(String v){kind=v;}
    public String getImage(){return image;} public void setImage(String v){image=v;} public String getMeta(){return meta;} public void setMeta(String v){meta=v;}
    public String getSrc(){return src;} public void setSrc(String v){src=v;}
    public String getPanel(){return panel;} public void setPanel(String v){panel=v;} public String getNote(){return note;} public void setNote(String v){note=v;}
    public String getSlug(){return slug;} public void setSlug(String v){slug=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}