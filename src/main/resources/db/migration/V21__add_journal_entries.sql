CREATE TABLE journal_entries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    date_label VARCHAR(64) NOT NULL,
    tag VARCHAR(64) NOT NULL,
    image VARCHAR(500) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    panel VARCHAR(64),
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_journal_entries_slug (slug),
    KEY idx_journal_entries_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO journal_entries (title, date_label, tag, image, description, panel, slug, status, sort_order) VALUES
('向海而行：让滚动成为镜头','2026.11','视觉实验','surface.jpg','记录这次个人网站的视觉探索：从画面设想到关键帧、循环视频，再到海面与水下的交互衔接。','case','ocean-journey','published',0),
('把生成能力放进创作流程','2026.09—10','工具实践','underwater.jpg','围绕 GPTImageKit 与 MiniMax H3 流程，将提示词、图像生成和视频制作组织成可重复使用的步骤。','nodes','generative-workflow','published',1),
('一个持续生长的 Personal Hub','2026.08—09','开发记录','current-site.png','文章、项目、资源与搜索，共同构成自己的数字基地。','dev','personal-hub-growth','published',2);