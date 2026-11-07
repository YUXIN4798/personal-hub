package com.tianshi.hub.controller;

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
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.LinkedHashMap;
import java.util.Map;

/** 统一错误形状：浏览器拿站点错误页，接口拿 JSON 包络；状态码按真实状态映射。 */
@Controller
public class SiteErrorController implements ErrorController {

    private static final Logger log = LoggerFactory.getLogger(SiteErrorController.class);

    @RequestMapping(value = "/error", produces = MediaType.TEXT_HTML_VALUE)
    public String htmlError(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = statusOf(request);
        String uri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        response.setStatus(status);
        if (status >= 500) {
            log.error("页面错误 status={} uri={}", status, uri);
        } else {
            log.warn("页面错误 status={} uri={}", status, uri);
        }
        model.addAttribute("message", messageFor(status));
        if (status == HttpStatus.BAD_REQUEST.value()) {
            return "error/400";
        }
        if (status == HttpStatus.NOT_FOUND.value()) {
            return "error/404";
        }
        return "error/500";
    }

    @RequestMapping("/error")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> jsonError(HttpServletRequest request) {
        int status = statusOf(request);
        String uri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String code = switch (status) {
            case 400 -> "BAD_REQUEST";
            case 403 -> "FORBIDDEN";
            case 404 -> "NOT_FOUND";
            default -> status >= 500 ? "INTERNAL_ERROR" : "REQUEST_ERROR";
        };
        if (status >= 500) {
            log.error("接口错误 status={} uri={}", status, uri);
        } else {
            log.warn("接口错误 status={} uri={}", status, uri);
        }
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", messageFor(status));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", error);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }

    private String messageFor(int status) {
        return switch (status) {
            case 400 -> "请求参数不正确，请检查后重试。";
            case 403 -> "没有权限访问该内容。";
            case 404 -> "页面不存在或已被移除。";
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