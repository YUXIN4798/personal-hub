package com.tianshi.hub.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "music_tracks")
@EntityListeners(AuditingEntityListener.class)
public class MusicTrack {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 128) private String slug;
    @Column(nullable = false, length = 128) private String title;
    @Column(nullable = false, length = 128) private String artist;
    @Column(length = 128) private String composer;
    @Column(nullable = false, length = 500) private String src;
    @Column(length = 64) private String isrc;
    @Column(nullable = false, length = 32) private String status;
    @Column(name = "sort_order", nullable = false) private int sortOrder;
    @CreatedDate @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public String getSlug() { return slug; } public void setSlug(String v) { slug = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getArtist() { return artist; } public void setArtist(String v) { artist = v; }
    public String getComposer() { return composer; } public void setComposer(String v) { composer = v; }
    public String getSrc() { return src; } public void setSrc(String v) { src = v; }
    public String getIsrc() { return isrc; } public void setIsrc(String v) { isrc = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
    public int getSortOrder() { return sortOrder; } public void setSortOrder(int v) { sortOrder = v; }
}
