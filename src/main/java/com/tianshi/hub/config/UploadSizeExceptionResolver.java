package com.tianshi.hub.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;

/**
 * multipart 超限发生在参数绑定之前，@ExceptionHandler 与 /error 都接不到，
 * 最终由 DefaultHandlerExceptionResolver 返回空 413。这里抢在它前面写出 JSON 包络。
 *
 * 只接管上传接口与 /api/**；其他页面仍走站点错误页。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UploadSizeExceptionResolver implements HandlerExceptionResolver {

    private static final String BODY =
            "{\"ok\":false,\"error\":{\"code\":\"PAYLOAD_TOO_LARGE\","
                    + "\"message\":\"上传内容过大，请压缩后重试。\"}}";

    @Override
    public ModelAndView resolveException(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception
    ) {
        if (!(exception instanceof MaxUploadSizeExceededException)) {
            return null;
        }
        String uri = request.getRequestURI();
        boolean jsonClient = uri != null
                && (uri.equals("/admin/upload") || uri.equals("/api") || uri.startsWith("/api/"));
        try {
            if (jsonClient) {
                response.setStatus(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(BODY);
            } else {
                // 交给容器走 /error，由 SiteErrorController 渲染 error/413
                response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            }
        } catch (IOException ignored) {
            // 响应已断开时无需再处理
        }
        return new ModelAndView();
    }
}
