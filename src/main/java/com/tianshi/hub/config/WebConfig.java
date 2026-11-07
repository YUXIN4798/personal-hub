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
import java.util.Optional;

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

        var handler = registry.addResourceHandler("/**")
                .addResourceLocations(
                        "classpath:/static/",
                        "classpath:/public/",
                        "classpath:/META-INF/resources/",
                        "classpath:/resources/"
                );
        Optional<Path> frontend = FrontendPaths.resolve(appProperties);
        frontend.ifPresent(dir -> handler.addResourceLocations("file:" + dir + "/"));
        handler.resourceChain(true).addResolver(new ContainedResolver());
    }

    /** file: location 必须解析到真实路径且在静态根内；classpath 放行。 */
    static class ContainedResolver extends PathResourceResolver {
        @Override
        protected boolean checkResource(Resource resource, Resource location) throws IOException {
            if (!super.checkResource(resource, location)) {
                return false;
            }
            if (!"file".equals(location.getURL().getProtocol())) {
                return true;
            }
            Path base = Path.of(location.getURI()).toRealPath();
            Path target = Path.of(resource.getURI()).toRealPath();
            if (!target.startsWith(base)) {
                log.warn("拒绝越界静态资源: {} -> {}", resource.getFilename(), target);
                return false;
            }
            return true;
        }
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}