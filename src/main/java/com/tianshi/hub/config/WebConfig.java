package com.tianshi.hub.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);

    private final AdminInterceptor adminInterceptor;
    private final AppProperties appProperties;

    public WebConfig(AdminInterceptor adminInterceptor, AppProperties appProperties) {
        this.adminInterceptor = adminInterceptor;
        this.appProperties = appProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = Path.of(appProperties.getUploadDir()).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");

        // 唯一的 /** handler：classpath 在前，保证 /css /js /favicon.svg 不被遮蔽；
        // 前端产物只在校验通过后追加为最后的 location。
        var handler = registry.addResourceHandler("/**");
        handler.addResourceLocations(
                "classpath:/static/",
                "classpath:/public/",
                "classpath:/META-INF/resources/",
                "classpath:/resources/"
        );
        String configured = appProperties.getFrontendDir();
        if (configured != null && !configured.isBlank()) {
            Path frontendDir = Path.of(configured).toAbsolutePath().normalize();
            if (frontendDir.getParent() == null) {
                throw new IllegalStateException("APP_FRONTEND_DIR 不能是文件系统根目录: " + frontendDir);
            }
            if (!Files.isDirectory(frontendDir)) {
                log.warn("APP_FRONTEND_DIR 不是已存在目录，前端 SPA 不挂载: {}", frontendDir);
            } else if (!Files.isRegularFile(frontendDir.resolve("index.html"))) {
                log.warn("APP_FRONTEND_DIR 缺少 index.html，前端 SPA 不挂载: {}", frontendDir);
            } else {
                log.info("前端 SPA 静态目录: {}", frontendDir);
                handler.addResourceLocations("file:" + frontendDir + "/");
            }
        } else {
            log.warn("未配置 APP_FRONTEND_DIR，前端 SPA 不挂载，/ 回退旧首页");
        }
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}