package com.tianshi.hub.controller;

import com.tianshi.hub.entity.MusicTrack;
import com.tianshi.hub.service.MusicAdminService;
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

/** 前台音乐播放器的曲目列表。 */
@RestController
@RequestMapping("/api/music")
public class MusicApiController {

    private final MusicAdminService service;

    public MusicApiController(MusicAdminService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (MusicTrack track : service.findPublishedTracks()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", track.getSlug());
            item.put("title", track.getTitle());
            item.put("artist", track.getArtist());
            item.put("composer", track.getComposer());
            item.put("src", track.getSrc());
            item.put("isrc", track.getIsrc());
            items.add(item);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("data", items);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic())
                .body(body);
    }
}
