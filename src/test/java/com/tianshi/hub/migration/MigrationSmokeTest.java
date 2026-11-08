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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 真实 MySQL 迁移冒烟：需设置 MIGRATION_TEST_JDBC_URL 才会执行，否则自动跳过。
 *
 * 每个用例都新建临时库（<库名>_smoke_<后缀>），结束即删除，绝不 DROP 传入的库。
 * 传入的 URL 只用来定位服务器与账号，库名需含 smoke/test，或用 MIGRATION_TEST_ALLOW_ANY_DB=true。
 */
@EnabledIfEnvironmentVariable(named = "MIGRATION_TEST_JDBC_URL", matches = ".+")
class MigrationSmokeTest {

    private static final int V25_CHECKSUM = 1039258129;
    private static final int LEGACY_V25_CHECKSUM = 516130338;

    @Test
    void migrations_apply_to_fresh_mysql_database() throws Exception {
        String url = tempDatabase("fresh");
        try {
            Flyway to25 = fluent(url).target(MigrationVersion.fromVersion("25")).load();
            assertThat(to25.migrate().migrationsExecuted).isEqualTo(25);
            assertThat(to25.info().current().getVersion().getVersion()).isEqualTo("25");
            assertThat(queryInt(url, "SELECT checksum FROM flyway_schema_history WHERE version = '25'"))
                    .isEqualTo(V25_CHECKSUM);

            execute(url,
                    "UPDATE resource_links SET url = NULL WHERE slug = 'docker'",
                    "UPDATE resource_links SET url = 'https://custom.example/keep' WHERE slug = 'postman'");

            Flyway full = fluent(url).load();
            assertThat(full.migrate().migrationsExecuted).isEqualTo(1);
            assertThat(full.info().current().getVersion().getVersion()).isEqualTo("26");

            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                            + "AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url'"))
                    .isEqualTo(1);
            assertThat(queryString(url, "SELECT url FROM resource_links WHERE slug = 'docker'"))
                    .isEqualTo("https://www.docker.com/products/docker-desktop/");
            assertThat(queryString(url, "SELECT url FROM resource_links WHERE slug = 'postman'"))
                    .isEqualTo("https://custom.example/keep");

            assertThat(full.migrate().migrationsExecuted).isZero();
        } finally {
            dropDatabase(url);
        }
    }

    /** 手工加列但未记账：preflight 补记，索引与回填由 V26 完成（这里只加列，索引是被测对象）。 */
    @Test
    void manual_column_without_v25_history_is_adopted() throws Exception {
        String url = tempDatabase("manual");
        try {
            Flyway to24 = fluent(url).target(MigrationVersion.fromVersion("24")).load();
            assertThat(to24.migrate().migrationsExecuted).isEqualTo(24);

            execute(url, "ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note");
            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() "
                            + "AND TABLE_NAME = 'resource_links' AND INDEX_NAME = 'idx_resource_links_group_name'"))
                    .as("V25 未执行，索引此时不应存在")
                    .isZero();

            Flyway full = fluent(url).load();
            new FlywayPreflight().apply(full);
            assertThat(full.migrate().migrationsExecuted).isEqualTo(1);

            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 1"))
                    .isEqualTo(1);
            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() "
                            + "AND TABLE_NAME = 'resource_links' AND INDEX_NAME = 'idx_resource_links_group_name'"))
                    .as("V26 应补上索引")
                    .isEqualTo(1);
            assertThat(queryString(url, "SELECT url FROM resource_links WHERE slug = 'intellij-idea'"))
                    .isEqualTo("https://www.jetbrains.com/idea/");
        } finally {
            dropDatabase(url);
        }
    }

    /** 失败的 V25 记录（success=0）：preflight 只删除这一行，再补记。 */
    @Test
    void failed_v25_record_is_repaired_then_adopted() throws Exception {
        String url = tempDatabase("failed");
        try {
            Flyway to24 = fluent(url).target(MigrationVersion.fromVersion("24")).load();
            to24.migrate();

            execute(url,
                    "ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note",
                    "INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, "
                            + "checksum, installed_by, installed_on, execution_time, success) "
                            + "SELECT COALESCE(MAX(installed_rank), 0) + 1, '25', 'add resource link url', 'SQL', "
                            + "'V25__add_resource_link_url.sql', 1039258129, 'test', NOW(), 0, 0 "
                            + "FROM flyway_schema_history");

            Flyway full = fluent(url).load();
            new FlywayPreflight().apply(full);
            assertThat(full.migrate().migrationsExecuted).isEqualTo(1);

            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 0"))
                    .isZero();
            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 1"))
                    .isEqualTo(1);
            assertThat(full.info().current().getVersion().getVersion()).isEqualTo("26");
        } finally {
            dropDatabase(url);
        }
    }

    /** 手工加列但类型不符（VARCHAR(64)）：拒绝补记，避免把错误 schema 合法化。 */
    @Test
    void incompatible_url_column_is_rejected() throws Exception {
        String url = tempDatabase("badcol");
        try {
            Flyway to24 = fluent(url).target(MigrationVersion.fromVersion("24")).load();
            to24.migrate();

            execute(url, "ALTER TABLE resource_links ADD COLUMN url VARCHAR(64) NULL AFTER note");

            Flyway full = fluent(url).load();
            assertThatThrownBy(() -> new FlywayPreflight().apply(full))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("定义不符");
            assertThat(full.info().current().getVersion().getVersion()).isEqualTo("24");
        } finally {
            dropDatabase(url);
        }
    }

    /** 已知中间版本：只改 V25；同时篡改 V24 时必须由 validate 拦下，且 V24 保持篡改值。 */
    @Test
    void legacy_v25_is_fixed_but_other_drift_still_fails() throws Exception {
        String url = tempDatabase("legacy");
        try {
            Flyway full = fluent(url).load();
            full.migrate();

            execute(url,
                    "UPDATE flyway_schema_history SET checksum = " + LEGACY_V25_CHECKSUM
                            + " WHERE version = '25'",
                    "UPDATE flyway_schema_history SET checksum = 12345 WHERE version = '24'");

            new FlywayPreflight().apply(full);
            assertThatThrownBy(() -> full.migrate())
                    .as("V24 被改过，validate 必须拦下")
                    .isInstanceOf(org.flywaydb.core.api.FlywayException.class);

            assertThat(queryInt(url, "SELECT checksum FROM flyway_schema_history WHERE version = '25'"))
                    .isEqualTo(V25_CHECKSUM);
            assertThat(queryInt(url, "SELECT checksum FROM flyway_schema_history WHERE version = '24'"))
                    .as("preflight 不得改动 V25 之外的迁移")
                    .isEqualTo(12345);
        } finally {
            dropDatabase(url);
        }
    }

    /** 未知 checksum（迁移被改过）：拒绝自动修复，启动失败并保留原值。 */
    @Test
    void unknown_checksum_is_rejected_instead_of_silently_repaired() throws Exception {
        String url = tempDatabase("drift");
        try {
            Flyway full = fluent(url).load();
            full.migrate();
            execute(url,
                    "UPDATE flyway_schema_history SET checksum = 12345 WHERE version = '24'",
                    "UPDATE flyway_schema_history SET checksum = 999 WHERE version = '25'");

            assertThatThrownBy(() -> new FlywayPreflight().apply(full))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("拒绝自动修复");

            assertThat(queryInt(url, "SELECT checksum FROM flyway_schema_history WHERE version = '24'"))
                    .isEqualTo(12345);
            assertThat(queryInt(url, "SELECT checksum FROM flyway_schema_history WHERE version = '25'"))
                    .isEqualTo(999);
        } finally {
            dropDatabase(url);
        }
    }

    private String tempDatabase(String suffix) throws Exception {
        String baseUrl = env("MIGRATION_TEST_JDBC_URL");
        String baseName = databaseName(baseUrl);

        // 先校验「传入的库」本身，再建临时库；失败时不会留下垃圾库
        assertBaseAllowed(baseName);
        dropStaleSmokeDatabases(baseUrl, baseName);

        String name = (baseName.length() > 40 ? baseName.substring(0, 40) : baseName)
                + "_smoke_" + suffix + "_" + (System.nanoTime() % 100000);

        execute(serverUrl(baseUrl), "CREATE DATABASE " + name
                + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        return withDatabase(baseUrl, name);
    }

    /** 清掉同前缀的历史临时库（JVM 被强杀时 finally 不会执行）。 */
    private void dropStaleSmokeDatabases(String baseUrl, String baseName) throws Exception {
        String prefix = (baseName.length() > 40 ? baseName.substring(0, 40) : baseName)
                .replaceAll("[^A-Za-z0-9_]", "") + "_smoke_";
        java.util.List<String> names = new java.util.ArrayList<>();
        try (Connection connection = DriverManager.getConnection(serverUrl(baseUrl), user(), password());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT schema_name FROM information_schema.SCHEMATA WHERE schema_name LIKE '"
                             + prefix + "%'")) {
            while (resultSet.next()) {
                names.add(resultSet.getString(1));
            }
            for (String name : names) {
                statement.execute("DROP DATABASE IF EXISTS " + name);
            }
        }
    }

    /** success=0 与 success=1 并存：只删失败行，成功行保留，migrate 0。 */
    @Test
    void failedV25IsRemovedWhileSuccessfulOneStays() throws Exception {
        String url = tempDatabase("both");
        try {
            Flyway full = fluent(url).load();
            full.migrate();

            execute(url, "INSERT INTO flyway_schema_history (installed_rank, version, description, type, "
                    + "script, checksum, installed_by, installed_on, execution_time, success) "
                    + "SELECT COALESCE(MAX(installed_rank), 0) + 1, '25', 'add resource link url', 'SQL', "
                    + "'V25__add_resource_link_url.sql', 1039258129, 'test', NOW(), 0, 0 "
                    + "FROM flyway_schema_history");

            new FlywayPreflight().apply(full);

            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 0"))
                    .isZero();
            assertThat(queryInt(url,
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 1"))
                    .isEqualTo(1);
            assertThat(full.migrate().migrationsExecuted).isZero();
        } finally {
            dropDatabase(url);
        }
    }

    private FluentConfiguration fluent(String url) {
        return Flyway.configure()
                .dataSource(url, user(), password())
                .locations("classpath:db/migration")
                .cleanDisabled(true);
    }

    private String user() {
        return env("MIGRATION_TEST_USER", "root");
    }

    private String password() {
        return env("MIGRATION_TEST_PASSWORD", "");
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

    /** 传入库名必须是 smoke/test 语义，或用 MIGRATION_TEST_ALLOW_ANY_DB 显式放开。 */
    private void assertBaseAllowed(String database) {
        String name = database.toLowerCase();
        java.util.List<String> tokens = java.util.Arrays.asList(name.split("[^a-z0-9]+"));
        boolean allowed = tokens.contains("smoke") || tokens.contains("test")
                || "true".equalsIgnoreCase(System.getenv("MIGRATION_TEST_ALLOW_ANY_DB"));
        assertThat(allowed)
                .as("MIGRATION_TEST_JDBC_URL 指向的库 %s 既不含 smoke 也不含 test；"
                        + "确实需要请设 MIGRATION_TEST_ALLOW_ANY_DB=true", database)
                .isTrue();
    }

    private void execute(String url, String... statements) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user(), password());
             Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }

    private void dropDatabase(String url) throws Exception {
        execute(serverUrl(url), "DROP DATABASE IF EXISTS " + databaseName(url));
    }

    private String databaseName(String url) {
        String head = url.indexOf('?') >= 0 ? url.substring(0, url.indexOf('?')) : url;
        int slash = head.lastIndexOf('/');
        return slash >= 0 ? head.substring(slash + 1) : head;
    }

    /** 只替换路径里的库名，不碰 host 或查询参数。 */
    private String withDatabase(String url, String name) {
        int query = url.indexOf('?');
        String head = query >= 0 ? url.substring(0, query) : url;
        String tail = query >= 0 ? url.substring(query) : "";
        int slash = head.lastIndexOf('/');
        return head.substring(0, slash + 1) + name + tail;
    }

    private String serverUrl(String url) {
        int query = url.indexOf('?');
        String head = query >= 0 ? url.substring(0, query) : url;
        String tail = query >= 0 ? url.substring(query) : "";
        int slash = head.lastIndexOf('/');
        return head.substring(0, slash + 1) + tail;
    }

    private int queryInt(String url, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user(), password());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            assertThat(resultSet.next()).isTrue();
            return resultSet.getInt(1);
        }
    }

    private String queryString(String url, String sql) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, user(), password());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            assertThat(resultSet.next()).isTrue();
            return resultSet.getString(1);
        }
    }
}
