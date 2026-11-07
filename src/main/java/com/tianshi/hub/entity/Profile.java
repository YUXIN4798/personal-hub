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
@Table(name = "profiles")
@EntityListeners(AuditingEntityListener.class)
public class Profile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="name",nullable=false,length=64) private String name;
    @Column(name="focus",length=128) private String focus;
    @Column(name="school",length=128) private String school;
    @Column(name="major",length=128) private String major;
    @Column(name="education",length=64) private String education;
    @Column(name="period",length=64) private String period;
    @Column(name="github",length=255) private String github;
    @Column(name="gpa",length=16) private String gpa;
    @Column(name="available",length=64) private String available;
    @Column(name="icp",length=64) private String icp;
    @Column(name="police",length=64) private String police;
    @CreatedDate @Column(name="created_at",nullable=false,updatable=false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getFocus(){return focus;} public void setFocus(String v){focus=v;}
    public String getSchool(){return school;} public void setSchool(String v){school=v;}
    public String getMajor(){return major;} public void setMajor(String v){major=v;}
    public String getEducation(){return education;} public void setEducation(String v){education=v;}
    public String getPeriod(){return period;} public void setPeriod(String v){period=v;}
    public String getGithub(){return github;} public void setGithub(String v){github=v;}
    public String getGpa(){return gpa;} public void setGpa(String v){gpa=v;}
    public String getAvailable(){return available;} public void setAvailable(String v){available=v;}
    public String getIcp(){return icp;} public void setIcp(String v){icp=v;}
    public String getPolice(){return police;} public void setPolice(String v){police=v;}
}