-- 幂等迁移：列/索引已存在时跳过，避免手工加过 url 的环境启动失败
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' AND COLUMN_NAME = 'url');
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note',
    'DO 0');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'resource_links' AND INDEX_NAME = 'idx_resource_links_group_name');
SET @sql2 := IF(@idx_exists = 0,
    'ALTER TABLE resource_links ADD KEY idx_resource_links_group_name (group_name)',
    'DO 0');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

UPDATE resource_links SET url='https://www.jetbrains.com/idea/' WHERE slug='intellij-idea';
UPDATE resource_links SET url='https://www.navicat.com/' WHERE slug='navicat';
UPDATE resource_links SET url='https://www.postman.com/' WHERE slug='postman';
UPDATE resource_links SET url='https://www.oracle.com/java/technologies/downloads/' WHERE slug='oracle-jdk';
UPDATE resource_links SET url='https://dev.mysql.com/downloads/mysql/' WHERE slug='mysql-community';
UPDATE resource_links SET url='https://www.docker.com/products/docker-desktop/' WHERE slug='docker';
UPDATE resource_links SET url='https://github.com/YUXIN4798' WHERE slug='github-yuxin4798';
UPDATE resource_links SET url='https://github.com/comfyanonymous/ComfyUI' WHERE slug='comfyui-nodes';