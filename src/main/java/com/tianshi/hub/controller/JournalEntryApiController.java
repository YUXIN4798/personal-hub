package com.tianshi.hub.controller;

import com.tianshi.hub.entity.JournalEntry;
import com.tianshi.hub.service.JournalEntryAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class JournalEntryApiController {
    private final JournalEntryAdminService service;
    public JournalEntryApiController(JournalEntryAdminService service){this.service=service;}
    @GetMapping("/api/journal") public ResponseEntity<ApiResponse<List<JournalDto>>> journal(){return cached(service.findPublishedEntries().stream().map(JournalDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record JournalDto(String date,String tag,String title,String image,String description,String panel){static JournalDto from(JournalEntry v){return new JournalDto(v.getDateLabel(),v.getTag(),v.getTitle(),v.getImage(),v.getDescription(),v.getPanel());}}
}