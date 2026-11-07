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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 迁移前 preflight：处理两类历史遗留库，避免 Flyway validate/migrate 直接失败。
 *
 * 1. 手工加过 url 列/索引但 V25 未记账 —— 补一条与官方 V25 完全一致的 history 记录，
 *    索引与回填交给幂等的 V26 完成（V26 会补索引并对 url IS NULL 回填）；
 * 2. 跑过 checksum 516130338 的中间版本 —— 先 flyway.repair() 对齐 checksum。
 *
 * V25 文件本身保持逐字节不变，已发布环境的 checksum 不受影响。
 */
public class FlywayPreflight {

    private static final Logger log = LoggerFactory.getLogger(FlywayPreflight.class);

    static final int V25_CHECKSUM = 1039258129;
    static final int LEGACY_V25_CHECKSUM = 516130338;
    private static final String V25_VERSION = "25";
    private static final String V25_SCRIPT = "V25__add_resource_link_url.sql";
    private static final String V25_DESCRIPTION = "add resource link url";

    public void apply(Flyway flyway) {
        DataSource dataSource = flyway.getConfiguration().getDataSource();
        try (Connection connection = dataSource.getConnection()) {
            if (!tableExists(connection, "flyway_schema_history")) {
                return; // 全新库，正常走迁移
            }

            if (hasFailedV25(connection)) {
                log.warn("检测到失败的 V25 迁移记录，先执行 repair 清理");
                flyway.repair();
            }

            Integer checksum = v25Checksum(connection);
            if (checksum == null) {
                if (hasAnyV25Record(connection)) {
                    log.warn("已存在 version=25 的记录（如 BASELINE 行），跳过补记");
                    return;
                }
                if (columnExists(connection, "resource_links", "url")) {
                    adoptV25(connection);
                }
                return;
            }

            if (checksum != V25_CHECKSUM) {
                if (checksum != LEGACY_V25_CHECKSUM) {
                    throw new IllegalStateException("V25 checksum 为 " + checksum
                            + "，既不是已发布值 " + V25_CHECKSUM + "，也不是已知中间版本 "
                            + LEGACY_V25_CHECKSUM + "；拒绝自动 repair，请人工核对迁移内容");
                }
                Map<String, Integer> before = checksums(connection);
                log.warn("V25 checksum 为已知中间版本 {}，repair 前全表 checksum: {}", checksum, before);
                flyway.repair();

                try (Connection after = dataSource.getConnection()) {
                    Map<String, Integer> updated = checksums(after);
                    log.warn("repair 后全表 checksum: {}", updated);
                    List<String> drifted = new ArrayList<>();
                    for (Map.Entry<String, Integer> entry : before.entrySet()) {
                        if ("25".equals(entry.getKey())) {
                            continue;
                        }
                        Integer now = updated.get(entry.getKey());
                        if (!java.util.Objects.equals(entry.getValue(), now)) {
                            drifted.add(entry.getKey() + ": " + entry.getValue() + " -> " + now);
                        }
                    }
                    if (!drifted.isEmpty()) {
                        throw new IllegalStateException("repair 改动了 V25 之外的迁移记录，已中止启动: " + drifted);
                    }
                }
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("迁移 preflight 失败，已中止启动以免破坏数据", exception);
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

    private boolean hasAnyV25Record(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25'")) {
            return resultSet.next() && resultSet.getInt(1) > 0;
        }
    }

    /** 读全表 checksum，用于 repair 前后对照。 */
    private Map<String, Integer> checksums(Connection connection) throws SQLException {
        Map<String, Integer> values = new LinkedHashMap<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT version, checksum FROM flyway_schema_history WHERE success = 1 ORDER BY installed_rank")) {
            while (resultSet.next()) {
                String version = resultSet.getString(1);
                int checksum = resultSet.getInt(2);
                values.put(version, resultSet.wasNull() ? null : checksum);
            }
        }
        return values;
    }

    private boolean hasFailedV25(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '25' AND success = 0")) {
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
                        + "VALUES (?, ?, ?, 'SQL', ?, ?, SUBSTRING_INDEX(CURRENT_USER(), '@', 1), NOW(), 0, 1)")) {
            statement.setInt(1, nextRank);
            statement.setString(2, V25_VERSION);
            statement.setString(3, V25_DESCRIPTION);
            statement.setString(4, V25_SCRIPT);
            statement.setInt(5, V25_CHECKSUM);
            statement.executeUpdate();
        }

        log.warn("检测到 url 列已存在但 V25 未记账（手工加列），已补记 V25；"
                + "索引与 url 回填将由幂等的 V26 完成");
    }
}
