package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Prompt;
import com.tianshi.hub.service.PromptAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class PromptApiController {
    private final PromptAdminService service;
    public PromptApiController(PromptAdminService service){this.service=service;}
    @GetMapping("/api/prompts") public ResponseEntity<ApiResponse<List<PromptDto>>> prompts(){return cached(service.findPublishedPrompts().stream().map(PromptDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record PromptDto(String name,String image,String text){static PromptDto from(Prompt v){return new PromptDto(v.getName(),v.getImage(),v.getText());}}
}