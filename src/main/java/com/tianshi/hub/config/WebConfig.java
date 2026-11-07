package com.tianshi.hub.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;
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
        if (Files.isDirectory(uploadDir)) {
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations("file:" + uploadDir + "/")
                    .resourceChain(true)
                    .addResolver(new ContainedResolver());
        }

        // 唯一的 /** handler：classpath 在前，前端产物只在校验通过后追加为最后的 location。
        var handler = registry.addResourceHandler("/**")
                .addResourceLocations(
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
        handler.resourceChain(true).addResolver(new ContainedResolver());
    }

    /** file: location 解析后必须仍在 location 目录内，挡住符号链接越界；classpath: 不干预。 */
    static class ContainedResolver extends PathResourceResolver {
        @Override
        protected Resource getResource(String resourcePath, Resource location) throws IOException {
            Resource resource = super.getResource(resourcePath, location);
            if (resource == null || !resource.exists()) {
                return null;
            }
            if (!"file".equals(location.getURL().getProtocol())) {
                return resource;
            }
            try {
                Path base = Path.of(location.getURI()).toRealPath();
                Path target = Path.of(resource.getURI()).toRealPath();
                if (!target.startsWith(base)) {
                    log.warn("拒绝越界静态资源: {} -> {}", resourcePath, target);
                    return null;
                }
            } catch (IOException | RuntimeException exception) {
                log.warn("静态资源越界校验失败，拒绝: {} ({})", resourcePath, exception.getMessage());
                return null;
            }
            return resource;
        }
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}