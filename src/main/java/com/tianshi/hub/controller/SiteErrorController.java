package com.tianshi.hub.controller;

import com.tianshi.hub.config.RequestPaths;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一错误形状：按请求路径判定，/api/** 一律 JSON，其余走站点错误页。
 * 不依赖 Accept 头，避免浏览器或代理的 Accept 把接口错误变成 HTML。
 */
@Controller
public class SiteErrorController implements ErrorController {

    private static final Logger log = LoggerFactory.getLogger(SiteErrorController.class);

    @RequestMapping("/error")
    public Object error(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = statusOf(request);
        String uri = stripContextPath(request,
                (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI));
        response.setStatus(status);

        if (status >= 500) {
            log.error("请求错误 status={} uri={}", status, uri);
        } else {
            log.warn("请求错误 status={} uri={}", status, uri);
        }

        if (RequestPaths.isApi(uri)) {
            return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(jsonBody(status));
        }

        model.addAttribute("message", messageFor(status));
        model.addAttribute("status", status);
        return viewFor(status);
    }

    /** ERROR_REQUEST_URI 含 context-path，判定前先剥掉。 */
    private String stripContextPath(HttpServletRequest request, String uri) {
        String context = request.getContextPath();
        if (uri != null && context != null && !context.isEmpty() && uri.startsWith(context)) {
            return uri.substring(context.length());
        }
        return uri;
    }

    private Map<String, Object> jsonBody(int status) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", codeFor(status));
        error.put("message", messageFor(status));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", error);
        return body;
    }

    private String codeFor(int status) {
        return switch (status) {
            case 400 -> "BAD_REQUEST";
            case 401 -> "UNAUTHORIZED";
            case 403 -> "FORBIDDEN";
            case 404 -> "NOT_FOUND";
            case 405 -> "METHOD_NOT_ALLOWED";
            case 413 -> "PAYLOAD_TOO_LARGE";
            case 415 -> "UNSUPPORTED_MEDIA_TYPE";
            default -> status >= 500 ? "INTERNAL_ERROR" : "REQUEST_ERROR";
        };
    }

    private String viewFor(int status) {
        return switch (status) {
            case 400 -> "error/400";
            case 404 -> "error/404";
            case 413 -> "error/413";
            default -> status >= 500 ? "error/500" : "error/4xx";
        };
    }

    private String messageFor(int status) {
        return switch (status) {
            case 400 -> "请求参数不正确，请检查后重试。";
            case 401 -> "登录状态已失效，请重新登录。";
            case 403 -> "没有权限访问该内容。";
            case 404 -> "页面不存在或已被移除。";
            case 405 -> "该请求方式不被支持。";
            case 413 -> "上传内容过大，请压缩后重试。";
            case 415 -> "不支持的请求格式。";
            default -> status >= 500 ? "系统暂时无法处理请求，请稍后再试。" : "请求无法完成。";
        };
    }

    private int statusOf(HttpServletRequest request) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (status == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR.value();
        }
        try {
            return Integer.parseInt(status.toString());
        } catch (NumberFormatException ignored) {
            return HttpStatus.INTERNAL_SERVER_ERROR.value();
        }
    }
}
