package com.tianshi.hub.controller;

import com.tianshi.hub.entity.ResourceLink;
import com.tianshi.hub.service.ResourceLinkAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class ResourceLinkApiController {
    private final ResourceLinkAdminService service;
    public ResourceLinkApiController(ResourceLinkAdminService service){this.service=service;}
    @GetMapping("/api/resources") public ResponseEntity<ApiResponse<List<ResourceLinkDto>>> resources(){return cached(service.findPublishedLinks().stream().map(ResourceLinkDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ResourceLinkDto(String group,String name,String note,String url){static ResourceLinkDto from(ResourceLink v){return new ResourceLinkDto(v.getGroupName(),v.getName(),v.getNote(),v.getUrl());}}
}