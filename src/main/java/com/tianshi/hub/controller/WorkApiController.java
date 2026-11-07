package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Work;
import com.tianshi.hub.service.WorkAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class WorkApiController {
    private final WorkAdminService service;
    public WorkApiController(WorkAdminService service){this.service=service;}
    @GetMapping("/api/works") public ResponseEntity<ApiResponse<List<WorkDto>>> works(){return cached(service.findPublishedWorks().stream().map(WorkDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record WorkDto(String id,String name,String en,String kind,String index,String image,String meta,String panel,String note){static WorkDto from(Work v){return new WorkDto(v.getSlug(),v.getName(),v.getEn(),v.getKind(),String.format("%02d",v.getSortOrder()+1),v.getImage(),v.getMeta(),v.getPanel(),v.getNote());}}
}