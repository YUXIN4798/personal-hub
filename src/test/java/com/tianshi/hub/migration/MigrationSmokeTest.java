package com.tianshi.hub.migration;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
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
 * 覆盖三件事：
 * 1. 空库 V1→V25→V26 全量可应用，且二次 migrate 幂等；
 * 2. V25 的 checksum 必须是已发布值，防止再次出现「改历史迁移」导致的启动失败；
 * 3. V26 只回填 url IS NULL，不覆盖后台已经改过的值。
 */
@EnabledIfEnvironmentVariable(named = "MIGRATION_TEST_JDBC_URL", matches = ".+")
class MigrationSmokeTest {

    /** V25 已发布版本的 checksum，任何改动都会让老环境 validate 失败。 */
    private static final int V25_CHECKSUM = 1039258129;

    @Test
    void migrations_apply_to_fresh_mysql_database() throws Exception {
        String url = System.getenv("MIGRATION_TEST_JDBC_URL");
        String user = System.getenv().getOrDefault("MIGRATION_TEST_USER", "root");
        String password = System.getenv().getOrDefault("MIGRATION_TEST_PASSWORD", "");

        assertSafeTarget(url, user, password);

        // 第一阶段：只应用到 V25，便于构造 V26 的回填场景
        Flyway to25 = Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .cleanDisabled(true)
                .target(MigrationVersion.fromVersion("25"))
                .load();

        var first = to25.migrate();
        assertThat(first.migrationsExecuted).isEqualTo(25);
        assertThat(to25.info().current().getVersion().getVersion()).isEqualTo("25");

        // checksum 回归守卫：改过 V25 内容这里立刻红
        assertThat(queryInt(url, user, password,
                "SELECT checksum FROM flyway_schema_history WHERE version = '25'"))
                .isEqualTo(V25_CHECKSUM);

        // 场景一：后台把 url 清空，V26 应回填；场景二：后台自定义过，V26 应保留
        try (Connection connection = DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE resource_links SET url = NULL WHERE slug = 'docker'");
            statement.executeUpdate(
                    "UPDATE resource_links SET url = 'https://custom.example/keep' WHERE slug = 'postman'");
        }

        // 第二阶段：应用 V26
        Flyway full = Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .cleanDisabled(true)
                .load();

        var second = full.migrate();
        assertThat(second.migrationsExecuted).isEqualTo(1);
        assertThat(full.info().current().getVersion().getVersion()).isEqualTo("26");

        assertThat(queryInt(url, user, password,
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() " +
                        "AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url'"))
                .isEqualTo(1);

        assertThat(queryString(url, user, password,
                "SELECT url FROM resource_links WHERE slug = 'docker'"))
                .isEqualTo("https://www.docker.com/products/docker-desktop/");
        assertThat(queryString(url, user, password,
                "SELECT url FROM resource_links WHERE slug = 'postman'"))
                .isEqualTo("https://custom.example/keep");

        // 再跑一次必须幂等：不新增迁移、不报错
        var third = full.migrate();
        assertThat(third.migrationsExecuted).isZero();
    }

    /** 只允许在空库上跑，且库名要带 smoke/test，避免 env 指错把生产库升级了。 */
    private void assertSafeTarget(String url, String user, String password) throws Exception {
        String database = databaseName(url);
        boolean allowedName = database.toLowerCase().matches(".*(smoke|test).*")
                || "true".equalsIgnoreCase(System.getenv("MIGRATION_TEST_ALLOW_ANY_DB"));

        assertThat(allowedName)
                .as("迁移冒烟只允许在名字含 smoke/test 的库上跑（当前 %s）；确实需要请设 "
                        + "MIGRATION_TEST_ALLOW_ANY_DB=true", database)
                .isTrue();

        assertThat(queryInt(url, user, password,
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE()"))
                .as("目标库 %s 不是空库，拒绝执行迁移冒烟", database)
                .isZero();
    }

    private String databaseName(String url) {
        String withoutParams = url.split("\\?")[0];
        int slash = withoutParams.lastIndexOf('/');
        return slash >= 0 ? withoutParams.substring(slash + 1) : withoutParams;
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
