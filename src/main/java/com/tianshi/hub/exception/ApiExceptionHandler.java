package com.tianshi.hub.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.LinkedHashMap;
import java.util.Map;

/** 仅作用于 @RestController：异常一律返回 {ok:false,error}，不再落到 Thymeleaf 错误页。 */
@RestControllerAdvice(annotations = RestController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFound(ResourceNotFoundException exception) {
        return body(404, "NOT_FOUND", exception.getMessage() == null ? "资源不存在。" : exception.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, BindException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, Object>> badRequest(Exception exception) {
        log.warn("API 参数错误: {}", exception.getMessage());
        return body(400, "BAD_REQUEST", "请求参数不正确，请检查后重试。");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> tooLarge(MaxUploadSizeExceededException exception) {
        log.warn("API 上传超过限制: {}", exception.getMessage());
        return body(400, "PAYLOAD_TOO_LARGE", "上传内容过大。");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> internal(Exception exception) {
        log.error("API 未处理异常", exception);
        return body(500, "INTERNAL_ERROR", "服务暂时不可用，请稍后再试。");
    }

    private ResponseEntity<Map<String, Object>> body(int status, String code, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code);
        error.put("message", message);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("ok", false);
        payload.put("error", error);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(payload);
    }
}