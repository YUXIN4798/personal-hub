package com.tianshi.hub.config;

import jakarta.servlet.http.HttpServletRequest;

/** 请求路径判定的唯一入口：统一处理 context-path 与 ;jsessionid=。 */
public final class RequestPaths {

    private RequestPaths() {
    }

    /** /api 与 /api/** 视为接口。 */
    public static boolean isApi(String path) {
        String value = normalize(path);
        return value.equals("/api") || value.startsWith("/api/");
    }

    public static boolean isUpload(HttpServletRequest request) {
        return "/admin/upload".equals(currentPath(request));
    }

    /** 当前请求路径：优先 servletPath（已剥 context-path），并去掉 ;jsessionid= 等路径参数。 */
    public static String currentPath(HttpServletRequest request) {
        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            path = request.getRequestURI();
            String context = request.getContextPath();
            if (path != null && context != null && !context.isEmpty() && path.startsWith(context)) {
                path = path.substring(context.length());
            }
        }
        return normalize(path);
    }

    private static String normalize(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }
        int semicolon = path.indexOf(';');
        return semicolon >= 0 ? path.substring(0, semicolon) : path;
    }
}
