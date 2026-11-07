-- 幂等兜底：列/索引已存在时跳过 DDL；只回填仍为空的 url，避免覆盖后台已改的值
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url');
SET @add_col := IF(@col_exists = 0,
    'ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note',
    'DO 0');
PREPARE stmt_col FROM @add_col;
EXECUTE stmt_col;
DEALLOCATE PREPARE stmt_col;

SET @idx_exists := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' AND INDEX_NAME = 'idx_resource_links_group_name');
SET @add_idx := IF(@idx_exists = 0,
    'ALTER TABLE resource_links ADD KEY idx_resource_links_group_name (group_name)',
    'DO 0');
PREPARE stmt_idx FROM @add_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;

UPDATE resource_links SET url='https://www.jetbrains.com/idea/' WHERE slug='intellij-idea' AND url IS NULL;
UPDATE resource_links SET url='https://www.navicat.com/' WHERE slug='navicat' AND url IS NULL;
UPDATE resource_links SET url='https://www.postman.com/' WHERE slug='postman' AND url IS NULL;
UPDATE resource_links SET url='https://www.oracle.com/java/technologies/downloads/' WHERE slug='oracle-jdk' AND url IS NULL;
UPDATE resource_links SET url='https://dev.mysql.com/downloads/mysql/' WHERE slug='mysql-community' AND url IS NULL;
UPDATE resource_links SET url='https://www.docker.com/products/docker-desktop/' WHERE slug='docker' AND url IS NULL;
UPDATE resource_links SET url='https://github.com/YUXIN4798' WHERE slug='github-yuxin4798' AND url IS NULL;
UPDATE resource_links SET url='https://github.com/comfyanonymous/ComfyUI' WHERE slug='comfyui-nodes' AND url IS NULL;