package com.tianshi.hub.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

/** 统一 404/500 形状：浏览器拿站点错误页，/api/** 拿 JSON 包络。 */
@Controller
public class SiteErrorController implements ErrorController {

    @RequestMapping(value = "/error", produces = MediaType.TEXT_HTML_VALUE)
    public String htmlError(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = statusOf(request);
        response.setStatus(status);
        if (status == HttpStatus.NOT_FOUND.value()) {
            model.addAttribute("message", "页面不存在或已被移除。");
            return "error/404";
        }
        model.addAttribute("message", "系统暂时无法处理请求，请稍后再试。");
        return "error/500";
    }

    @RequestMapping("/error")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> jsonError(HttpServletRequest request) {
        int status = statusOf(request);
        boolean notFound = status == HttpStatus.NOT_FOUND.value();
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", notFound ? "NOT_FOUND" : "INTERNAL_ERROR");
        error.put("message", notFound ? "接口不存在。" : "服务暂时不可用，请稍后再试。");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", false);
        body.put("error", error);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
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