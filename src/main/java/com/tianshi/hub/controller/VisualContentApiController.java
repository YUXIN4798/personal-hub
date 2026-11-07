package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Film;
import com.tianshi.hub.entity.World;
import com.tianshi.hub.service.VisualContentService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class VisualContentApiController {
    private final VisualContentService service;
    public VisualContentApiController(VisualContentService service){this.service=service;}
    @GetMapping("/api/worlds") public ResponseEntity<ApiResponse<List<WorldDto>>> worlds(){return cached(service.findPublishedWorlds().stream().map(WorldDto::from).toList());}
    @GetMapping("/api/films") public ResponseEntity<ApiResponse<List<FilmDto>>> films(){return cached(service.findPublishedFilms().stream().map(FilmDto::from).toList());}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record WorldDto(String title,String name,String image,String note,String tint){static WorldDto from(World v){return new WorldDto(v.getTitleEn(),v.getName(),v.getImage(),v.getDescription(),v.getTint());}}
    public record FilmDto(String name,String en,String image,String src,String tag){static FilmDto from(Film v){return new FilmDto(v.getName(),v.getTitleEn(),v.getImage(),v.getSrc(),v.getTag());}}
}