CREATE TABLE resource_links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_name VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    note VARCHAR(255),
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_resource_links_slug (slug),
    KEY idx_resource_links_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO resource_links (group_name, name, note, slug, status, sort_order) VALUES
('开发工具','IntelliJ IDEA','主力开发 IDE','intellij-idea','published',0),
('开发工具','Navicat','表结构与 SQL 排查','navicat','published',1),
('开发工具','Postman','接口联调与回归','postman','published',2),
('环境与下载','Oracle JDK','Java 开发环境','oracle-jdk','published',3),
('环境与下载','MySQL Community','数据库环境','mysql-community','published',4),
('环境与下载','Docker','服务与数据库容器化','docker','published',5),
('学习与资料','GitHub / YUXIN4798','项目代码与学习足迹','github-yuxin4798','published',6),
('学习与资料','ComfyUI 节点说明','自研工作流文档','comfyui-nodes','published',7),
('学习与资料','镜头分析与分镜表','视听语言分析作业','shot-analysis','published',8);