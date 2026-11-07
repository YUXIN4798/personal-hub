CREATE TABLE dossiers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    en VARCHAR(128) NOT NULL,
    sub VARCHAR(255) NOT NULL,
    image VARCHAR(500) NOT NULL,
    category VARCHAR(128) NOT NULL,
    date_label VARCHAR(128) NOT NULL,
    role_label VARCHAR(128) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    panel VARCHAR(64),
    icon VARCHAR(32),
    placeholder BOOLEAN NOT NULL DEFAULT FALSE,
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dossiers_slug (slug),
    KEY idx_dossiers_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO dossiers (name, en, sub, image, category, date_label, role_label, description, panel, icon, placeholder, slug, status, sort_order) VALUES
('Personal Hub','HUB','A PLACE FOR IDEAS TO CONNECT','scene-window-left.jpg','JAVA / FULL STACK','2026.08—09','独立开发','七个内容模块、十四个接口，Flyway 管理库结构，Docker 与 Nginx 部署到云服务器，已完成 ICP 与公安备案。','dev','code',FALSE,'personal-hub','published',0),
('GPTImageKit','IMAGE','FROM A PROMPT TO A WORKFLOW','cover-comfyui-flow.jpg','PYTHON / COMFYUI','2026.09—10','独立设计与实现','十一个自定义节点，覆盖文生图、提示词优化、风格迁移与局部重绘；蒙版归一化修掉了重绘残影。','nodes','brackets',FALSE,'gptimagekit','published',1),
('MiniMax H3','MOTION','CONNECTING THE CREATIVE PROCESS','cover-comfyui-h3.jpg','AI VIDEO / WORKFLOW','2026.09—10','流程设计 · 工程实现','双分支人物替换与动作迁移，接口重试、任务落盘、成片音轨回封，已实际出片验证。','workflow','flow',FALSE,'minimax-h3','published',2),
('蒋家小仙女','DRAMA','EIGHTY SECONDS, SHOT BY SHOT','scene-corridor-2.jpg','AI DRAMA / VERTICAL','2026.10','分镜 · 生成 · 剪辑','82 秒竖屏成片，从剧本与分镜出发，逐镜生成后剪辑成集，人物与台词保持连续。','case','aperture',FALSE,'jiangjiaxiaoxiannv','published',3);