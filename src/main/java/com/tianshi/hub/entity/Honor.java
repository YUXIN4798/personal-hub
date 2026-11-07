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
@Table(name = "honors")
@EntityListeners(AuditingEntityListener.class)
public class Honor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="year_label",nullable=false,length=64) private String yearLabel;
    @Column(name="title",nullable=false,length=200) private String title;
    @Column(name="level_label",length=64) private String levelLabel;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;}
    public String getYearLabel(){return yearLabel;} public void setYearLabel(String v){yearLabel=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getLevelLabel(){return levelLabel;} public void setLevelLabel(String v){levelLabel=v;}
    public int getSortOrder(){return sortOrder;} public void setSortOrder(int v){sortOrder=v;}
}