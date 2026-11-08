package com.tianshi.hub.config;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 迁移前 preflight：只做与 V25 有关的窄修复，绝不调用 flyway.repair()。
 *
 * 1. 删除失败的 V25 记录（只删 version=25 AND success=0 的行）；
 * 2. V25 checksum 为已知中间版本 516130338 时，只更新 V25 这一行；
 * 3. 手工加过 url 列但 V25 完全缺失时，补一条与官方 V25 一致的记录。
 *
 * 其它迁移的任何漂移都不在这里修，交给随后的 flyway.migrate() 校验报错，
 * 这样「已发布迁移不许改」的红线不会被自动修复掩盖。
 */
public class FlywayPreflight {

    private static final Logger log = LoggerFactory.getLogger(FlywayPreflight.class);

    static final int V25_CHECKSUM = 1039258129;
    static final int LEGACY_V25_CHECKSUM = 516130338;

    /** 多实例同时启动时，用命名锁串行化补记/修正，避免重复插入 V25 造成 rank 冲突。 */
    private static final String LOCK_NAME = "personal_hub_flyway_preflight";
    private static final int LOCK_TIMEOUT_SECONDS = 30;

    public void apply(Flyway flyway) {
        DataSource dataSource = flyway.getConfiguration().getDataSource();
        try (Connection connection = dataSource.getConnection()) {
            if (!acquireLock(connection)) {
                throw new IllegalStateException("等待迁移 preflight 锁超时: " + LOCK_NAME);
            }
            try {
                applyLocked(connection);
            } finally {
                releaseLock(connection);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("迁移 preflight 失败，已中止启动以免破坏数据", exception);
        }
    }

    private boolean acquireLock(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, ?)")) {
            statement.setString(1, LOCK_NAME);
            statement.setInt(2, LOCK_TIMEOUT_SECONDS);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) == 1;
            }
        }
    }

    private void releaseLock(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, LOCK_NAME);
            try (ResultSet ignored = statement.executeQuery()) {
                // 释放即可
            }
        }
    }

    private void applyLocked(Connection connection) throws SQLException {
        if (!tableExists(connection, "flyway_schema_history")) {
            return;
        }

        int removed = deleteFailedV25(connection);
        if (removed > 0) {
            log.warn("删除 {} 条失败的 V25 记录（只动 V25，其它迁移由 validate 校验）", removed);
        }

        Integer checksum = v25Checksum(connection);
        if (checksum != null && checksum != V25_CHECKSUM) {
            if (checksum != LEGACY_V25_CHECKSUM) {
                throw new IllegalStateException("V25 checksum 为 " + checksum
                        + "，既不是已发布值 " + V25_CHECKSUM + "，也不是已知中间版本 "
                        + LEGACY_V25_CHECKSUM + "；拒绝自动修复，请人工核对迁移内容");
            }
            updateV25Checksum(connection);
            log.warn("V25 checksum 由 {} 修正为 {}（只改这一行）", checksum, V25_CHECKSUM);
            checksum = V25_CHECKSUM;
        }

        if (checksum == null && !hasAnyV25Record(connection)
                && columnExists(connection, "resource_links", "url")) {
            if (!urlColumnCompatible(connection)) {
                throw new IllegalStateException("resource_links.url 已存在但定义不符"
                        + "（需要 VARCHAR(500) NULL）；拒绝补记 V25，请先人工核对表结构");
            }
            adoptV25(connection);
        }
    }

    private boolean tableExists(Connection connection, String table) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?")) {
            statement.setString(1, table);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private boolean columnExists(Connection connection, String table, String column) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND TABLE_NAME = ? AND COLUMN_NAME = ?")) {
            statement.setString(1, table);
            statement.setString(2, column);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    /** 补记前校验列定义，避免把 VARCHAR(64) 之类的错误 schema 合法化。 */
    private boolean urlColumnCompatible(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE FROM information_schema.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' "
                        + "AND COLUMN_NAME = 'url'");
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return false;
            }
            String type = resultSet.getString(1);
            long length = resultSet.getLong(2);
            String nullable = resultSet.getString(3);
            return type != null && "varchar".equalsIgnoreCase(type)
                    && length >= 500
                    && "YES".equalsIgnoreCase(nullable);
        }
    }

    private int deleteFailedV25(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            return statement.executeUpdate(
                    "DELETE FROM flyway_schema_history WHERE version = '25' AND success = 0");
        }
    }

    private boolean hasAnyV25Record(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25'")) {
            return resultSet.next() && resultSet.getInt(1) > 0;
        }
    }

    private Integer v25Checksum(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT checksum FROM flyway_schema_history WHERE version = '25' AND success = 1")) {
            if (!resultSet.next()) {
                return null;
            }
            int value = resultSet.getInt(1);
            return resultSet.wasNull() ? null : value;
        }
    }

    private void updateV25Checksum(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE flyway_schema_history SET checksum = ? WHERE version = '25' AND success = 1")) {
            statement.setInt(1, V25_CHECKSUM);
            statement.executeUpdate();
        }
    }

    /** 手工加列未记账：补记录，让 V26 接管索引与回填。 */
    private void adoptV25(Connection connection) throws SQLException {
        int nextRank;
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COALESCE(MAX(installed_rank), 0) + 1 FROM flyway_schema_history")) {
            resultSet.next();
            nextRank = resultSet.getInt(1);
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, "
                        + "checksum, installed_by, installed_on, execution_time, success) "
                        + "VALUES (?, '25', 'add resource link url', 'SQL', 'V25__add_resource_link_url.sql', "
                        + "?, SUBSTRING_INDEX(CURRENT_USER(), '@', 1), NOW(), 0, 1)")) {
            statement.setInt(1, nextRank);
            statement.setInt(2, V25_CHECKSUM);
            statement.executeUpdate();
        }

        log.warn("检测到 url 列已存在但 V25 未记账（手工加列），已补记 V25；"
                + "索引与 url 回填将由幂等的 V26 完成");
    }
}
