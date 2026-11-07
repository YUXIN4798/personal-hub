package com.tianshi.hub.migration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

import static org.assertj.core.api.Assertions.assertThat;

/** 真实 MySQL 迁移冒烟：需设置 MIGRATION_TEST_JDBC_URL 才会执行，否则自动跳过。 */
@EnabledIfEnvironmentVariable(named = "MIGRATION_TEST_JDBC_URL", matches = ".+")
class MigrationSmokeTest {

    @Test
    void migrations_apply_to_fresh_mysql_database() throws Exception {
        String url = System.getenv("MIGRATION_TEST_JDBC_URL");
        String user = System.getenv().getOrDefault("MIGRATION_TEST_USER", "root");
        String password = System.getenv().getOrDefault("MIGRATION_TEST_PASSWORD", "");

        Flyway flyway = Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .cleanDisabled(true)
                .load();

        var result = flyway.migrate();
        assertThat(result.migrationsExecuted).isGreaterThan(0);
        assertThat(flyway.info().current().getVersion().getVersion()).isEqualTo("26");

        try (Connection connection = DriverManager.getConnection(url, user, password);
             ResultSet columns = connection.createStatement().executeQuery(
                     "SELECT COUNT(*) FROM information_schema.COLUMNS " +
                     "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url'")) {
            assertThat(columns.next()).isTrue();
            assertThat(columns.getInt(1)).isEqualTo(1);
        }

        // 再跑一次必须幂等：不新增迁移、不报错
        var second = flyway.migrate();
        assertThat(second.migrationsExecuted).isZero();
    }
}