package com.tianshi.hub.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 用 preflight 包住 Flyway 的默认 migrate，避免手工加列/旧 checksum 环境启动即失败。 */
@Configuration
public class FlywayPreflightConfig {

    @Bean
    public FlywayMigrationStrategy flywayPreflightStrategy() {
        FlywayPreflight preflight = new FlywayPreflight();
        return flyway -> {
            preflight.apply(flyway);
            flyway.migrate();
        };
    }
}
