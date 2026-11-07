package com.tianshi.hub.migration;

import com.tianshi.hub.config.FlywayPreflight;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 真实 MySQL 迁移冒烟：需设置 MIGRATION_TEST_JDBC_URL 才会执行，否则自动跳过。
 *
 * 覆盖：
 * 1. 空库 V1→V25→V26 全量可应用，二次 migrate 幂等；
 * 2. V25 checksum 固定为已发布值，防止再次改历史迁移；
 * 3. V26 只回填 url IS NULL，不覆盖后台改过的值；
 * 4. 手工加列但 V25 未记账时，preflight 补记录后仍能启动（索引与回填由 V26 完成）。
 *
 * 目标库必须名字含 smoke/test 的独立库；测试会清空该库的表，不要指向生产库。
 */
@EnabledIfEnvironmentVariable(named = "MIGRATION_TEST_JDBC_URL", matches = ".+")
class MigrationSmokeTest {

    private static final int V25_CHECKSUM = 1039258129;

    @Test
    void migrations_apply_to_fresh_mysql_database() throws Exception {
        String url = env("MIGRATION_TEST_JDBC_URL");
        String user = env("MIGRATION_TEST_USER", "root");
        String password = env("MIGRATION_TEST_PASSWORD", "");

        assertSafeTarget(url);
        resetSchema(url, user, password);

        Flyway to25 = fluent(url, user, password).target(MigrationVersion.fromVersion("25")).load();
        var first = to25.migrate();
        assertThat(first.migrationsExecuted).isEqualTo(25);
        assertThat(to25.info().current().getVersion().getVersion()).isEqualTo("25");

        assertThat(queryInt(url, user, password,
                "SELECT checksum FROM flyway_schema_history WHERE version = '25'"))
                .isEqualTo(V25_CHECKSUM);

        execute(url, user, password,
                "UPDATE resource_links SET url = NULL WHERE slug = 'docker'",
                "UPDATE resource_links SET url = 'https://custom.example/keep' WHERE slug = 'postman'");

        Flyway full = fluent(url, user, password).load();
        var second = full.migrate();
        assertThat(second.migrationsExecuted).isEqualTo(1);
        assertThat(full.info().current().getVersion().getVersion()).isEqualTo("26");

        assertThat(queryInt(url, user, password,
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url'"))
                .isEqualTo(1);
        assertThat(queryString(url, user, password,
                "SELECT url FROM resource_links WHERE slug = 'docker'"))
                .isEqualTo("https://www.docker.com/products/docker-desktop/");
        assertThat(queryString(url, user, password,
                "SELECT url FROM resource_links WHERE slug = 'postman'"))
                .isEqualTo("https://custom.example/keep");

        assertThat(full.migrate().migrationsExecuted).isZero();
    }

    @Test
    void manual_column_without_v25_history_is_adopted() throws Exception {
        String baseUrl = env("MIGRATION_TEST_JDBC_URL");
        String user = env("MIGRATION_TEST_USER", "root");
        String password = env("MIGRATION_TEST_PASSWORD", "");

        String baseName = databaseName(baseUrl);
        String manualName = baseName + "_manual";
        String manualUrl = baseUrl.replace("/" + baseName, "/" + manualName);

        assertSafeTarget(manualUrl);
        dropDatabase(baseUrl, manualName, user, password);
        createDatabase(baseUrl, manualName, user, password);

        Flyway to24 = fluent(manualUrl, user, password).target(MigrationVersion.fromVersion("24")).load();
        assertThat(to24.migrate().migrationsExecuted).isEqualTo(24);

        // 模拟运维手工加列/索引，但没写 flyway_schema_history
        execute(manualUrl, user, password,
                "ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note",
                "ALTER TABLE resource_links ADD KEY idx_resource_links_group_name (group_name)");

        Flyway full = fluent(manualUrl, user, password).load();
        new FlywayPreflight().apply(full);
        var result = full.migrate();

        assertThat(result.migrationsExecuted).isEqualTo(1);
        assertThat(full.info().current().getVersion().getVersion()).isEqualTo("26");
        assertThat(queryInt(manualUrl, user, password,
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 1"))
                .isEqualTo(1);
        assertThat(queryInt(manualUrl, user, password,
                "SELECT COUNT(DISTINCT INDEX_NAME) FROM information_schema.STATISTICS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' "
                        + "AND INDEX_NAME = 'idx_resource_links_group_name'"))
                .isEqualTo(1);
        assertThat(queryString(manualUrl, user, password,
                "SELECT url FROM resource_links WHERE slug = 'intellij-idea'"))
                .isEqualTo("https://www.jetbrains.com/idea/");

        dropDatabase(baseUrl, manualName, user, password);
    }

    private FluentConfiguration fluent(String url, String user, String password) {
        return Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .cleanDisabled(true);
    }

    private String env(String name) {
        String value = System.getenv(name);
        assertThat(value).as(name + " 必须设置").isNotBlank();
        return value;
    }

    private String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    /** 只允许库名 token 含 smoke/test；显式 ALLOW_ANY_DB 才放开。 */
    private void assertSafeTarget(String url) {
        String database = databaseName(url).toLowerCase();
        List<String> tokens = Arrays.asList(database.split("[^a-z0-9]+"));
        boolean allowedName = tokens.contains("smoke") || tokens.contains("test")
                || "true".equalsIgnoreCase(System.getenv("MIGRATION_TEST_ALLOW_ANY_DB"));

        assertThat(allowedName)
                .as("迁移冒烟只允许库名含 smoke/test 的库（当前 %s）；确实需要请设 "
                        + "MIGRATION_TEST_ALLOW_ANY_DB=true", database)
                .isTrue();
    }

    /** 清空目标库的表，保证重复执行也可复现（仅限已通过名称校验的冒烟库）。 */
    private void resetSchema(String url, String user, String password) throws Exception {
        List<String> tables = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT table_name FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() "
                             + "AND TABLE_TYPE = 'BASE TABLE'")) {
            while (resultSet.next()) {
                tables.add(resultSet.getString(1));
            }
        }
        if (tables.isEmpty()) {
            return;
        }
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String table : tables) {
                statement.execute("DROP TABLE `" + table + "`");
            }
            statement.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private void createDatabase(String baseUrl, String name, String user, String password) throws Exception {
        execute(serverUrl(baseUrl), user, password,
                "CREATE DATABASE IF NOT EXISTS `" + name + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
    }

    private void dropDatabase(String baseUrl, String name, String user, String password) throws Exception {
        execute(serverUrl(baseUrl), user, password, "DROP DATABASE IF EXISTS `" + name + "`");
    }

    private void execute(String url, String user, String password, String... statements) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }

    private String databaseName(String url) {
        String withoutParams = url.indexOf('?') >= 0 ? url.substring(0, url.indexOf('?')) : url;
        int slash = withoutParams.lastIndexOf('/');
        return slash >= 0 ? withoutParams.substring(slash + 1) : withoutParams;
    }

    private String serverUrl(String url) {
        String name = databaseName(url);
        return url.replace("/" + name, "/");
    }

    private int queryInt(String url, String user, String password, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            assertThat(resultSet.next()).isTrue();
            return resultSet.getInt(1);
        }
    }

    private String queryString(String url, String user, String password, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            assertThat(resultSet.next()).isTrue();
            return resultSet.getString(1);
        }
    }
}
