-- V29 的 system_steps 缺少业务唯一键：同一系统下同一步骤标识应唯一。
-- 先把历史重复行收敛到最小 id，再补唯一键（索引已存在时跳过）。
DELETE s1 FROM system_steps s1
JOIN system_steps s2
  ON s1.system_slug = s2.system_slug
 AND s1.step_en = s2.step_en
 AND s1.id > s2.id;

SET @idx_exists := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'system_steps'
      AND INDEX_NAME = 'uk_system_steps_slug_en');
SET @ddl := IF(@idx_exists = 0,
    'ALTER TABLE system_steps ADD UNIQUE KEY uk_system_steps_slug_en (system_slug, step_en)',
    'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
