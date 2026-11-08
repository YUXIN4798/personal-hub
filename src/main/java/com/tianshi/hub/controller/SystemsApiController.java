package com.tianshi.hub.controller;

import com.tianshi.hub.entity.SystemStep;
import com.tianshi.hub.service.SystemStepAdminService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** 前台「创作系统」章节的数据源，按系统分组输出。 */
@RestController
@RequestMapping("/api/systems")
public class SystemsApiController {

    private final SystemStepAdminService service;

    public SystemsApiController(SystemStepAdminService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> list() {
        Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();
        for (SystemStep step : service.findPublishedSteps()) {
            Map<String, Object> system = grouped.computeIfAbsent(step.getSystemSlug(), key -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("slug", step.getSystemSlug());
                item.put("name", step.getSystemName());
                item.put("en", step.getSystemEn());
                item.put("steps", new ArrayList<Map<String, Object>>());
                return item;
            });
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> steps = (List<Map<String, Object>>) system.get("steps");
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("en", step.getStepEn());
            item.put("title", step.getTitle());
            item.put("copy", step.getCopyText());
            item.put("labels", step.getLabels() == null ? List.of()
                    : Arrays.stream(step.getLabels().split("[,，]")).map(String::trim).filter(v -> !v.isEmpty()).toList());
            item.put("image", step.getImage());
            item.put("panel", step.getPanel());
            steps.add(item);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("data", new ArrayList<>(grouped.values()));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic())
                .body(body);
    }
}
