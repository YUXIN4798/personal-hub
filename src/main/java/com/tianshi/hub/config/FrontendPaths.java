package com.tianshi.hub.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/** 前端构建目录的唯一校验入口：必须是真实目录、非根、且 index.html 是目录内的真实文件。 */
public final class FrontendPaths {

    private static final Logger log = LoggerFactory.getLogger(FrontendPaths.class);

    private FrontendPaths() {
    }

    public static Optional<Path> resolve(AppProperties properties) {
        String configured = properties.getFrontendDir();
        if (configured == null || configured.isBlank()) {
            log.warn("未配置 APP_FRONTEND_DIR，前端 SPA 不挂载，/ 回退旧首页");
            return Optional.empty();
        }
        Path candidate = Path.of(configured).toAbsolutePath().normalize();
        try {
            if (!Files.isDirectory(candidate)) {
                log.warn("APP_FRONTEND_DIR 不是已存在目录，前端 SPA 不挂载: {}", candidate);
                return Optional.empty();
            }
            Path real = candidate.toRealPath();
            if (real.getParent() == null) {
                log.error("APP_FRONTEND_DIR 解析为文件系统根目录，拒绝挂载: {}", real);
                return Optional.empty();
            }
            Path index = real.resolve("index.html");
            if (!Files.isRegularFile(index)) {
                log.warn("APP_FRONTEND_DIR 缺少 index.html，前端 SPA 不挂载: {}", real);
                return Optional.empty();
            }
            if (!index.toRealPath().startsWith(real)) {
                log.error("index.html 指向目录之外（疑似符号链接），拒绝挂载: {}", real);
                return Optional.empty();
            }
            log.info("前端 SPA 静态目录: {}", real);
            return Optional.of(real);
        } catch (IOException exception) {
            log.error("APP_FRONTEND_DIR 解析失败，前端 SPA 不挂载: {} ({})", candidate, exception.getMessage());
            return Optional.empty();
        }
    }

    /** 资源真实路径必须落在静态根之内；classpath 资源直接放行。 */
    public static boolean contained(Path baseReal, Path target) {
        try {
            return target.toRealPath().startsWith(baseReal);
        } catch (IOException exception) {
            return false;
        }
    }
}