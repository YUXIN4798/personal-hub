package com.tianshi.hub.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CSRF 只注册在 /admin/*，所以任何会改数据的映射都必须落在 /admin/**，
 * 否则将来新增一个 /api 写接口会静默失去 CSRF 保护。
 */
@SpringBootTest
@ActiveProfiles("test")
class WriteMappingScopeTest {

    @Autowired
    private RequestMappingHandlerMapping handlerMapping;

    @Test
    void nonGetMappingsAreUnderAdmin() {
        List<String> violations = new ArrayList<>();

        for (var entry : handlerMapping.getHandlerMethods().entrySet()) {
            RequestMappingInfo info = entry.getKey();
            Set<RequestMethod> methods = info.getMethodsCondition().getMethods();
            // 没有 methods 条件等于接受所有方法（含 POST），必须按可写处理
            boolean writes = methods.isEmpty() || methods.stream().anyMatch(method ->
                    method != RequestMethod.GET
                            && method != RequestMethod.HEAD
                            && method != RequestMethod.OPTIONS);
            if (!writes) {
                continue;
            }
            for (String pattern : info.getPatternValues()) {
                if ("/error".equals(pattern)) {
                    continue;
                }
                // 必须精确到 /admin/，/administrator/** 不受 CSRF 保护
                if (!pattern.startsWith("/admin/")) {
                    violations.add(methods + " " + pattern);
                }
            }
        }

        assertThat(violations)
                .as("非 GET 映射必须位于 /admin/**（CSRF 只保护该前缀）；如需放开请同时处理 CSRF 配置")
                .isEmpty();
    }
}
