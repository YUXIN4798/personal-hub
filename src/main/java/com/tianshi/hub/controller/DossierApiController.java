package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Dossier;
import com.tianshi.hub.service.DossierAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class DossierApiController {
    private final DossierAdminService service;
    public DossierApiController(DossierAdminService service){this.service=service;}
    @GetMapping("/api/dossiers") public ResponseEntity<ApiResponse<List<DossierDto>>> dossiers(){return cached(service.findPublishedDossiers().stream().map(DossierDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record DossierDto(String name,String en,String sub,String image,String category,String date,String role,String description,String panel,String icon,boolean placeholder){static DossierDto from(Dossier v){return new DossierDto(v.getName(),v.getEn(),v.getSub(),v.getImage(),v.getCategory(),v.getDateLabel(),v.getRoleLabel(),v.getDescription(),v.getPanel(),v.getIcon(),v.isPlaceholder());}}
}