package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Post;
import com.tianshi.hub.service.PostService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** 旧站笔记：供新站创作手记页的「全部笔记」弹层使用。 */
@RestController
@RequestMapping("/api/posts")
public class PostsApiController {

    /** 与 PostService 的分页上限保持一致；超过部分需要后续分页能力。 */
    private static final int MAX_ITEMS = 24;

    private final PostService postService;

    public PostsApiController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list() {
        var page = postService.findPublishedPosts(0, MAX_ITEMS);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Post post : page.getContent()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", post.getId());
            item.put("title", post.getTitle());
            item.put("slug", post.getSlug());
            item.put("summary", post.getSummary());
            item.put("publishedAt", post.getPublishedAt() == null ? null : post.getPublishedAt().toLocalDate().toString());
            items.add(item);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("data", items);
        body.put("total", page.getTotalElements());
        body.put("hasMore", page.getTotalElements() > items.size());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic())
                .body(body);
    }
}
