CREATE TABLE works (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    en VARCHAR(128) NOT NULL,
    kind VARCHAR(32) NOT NULL,
    image VARCHAR(500) NOT NULL,
    meta VARCHAR(255),
    panel VARCHAR(64),
    note VARCHAR(1000),
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_works_slug (slug),
    KEY idx_works_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO works (name, en, kind, image, meta, panel, note, slug, status, sort_order) VALUES
('向海而行','AN OCEAN JOURNEY','影像','surface.jpg','AIGC · 动态视觉 · 2026','case','从静帧、镜头设计到循环影像，把一段向海而行的想象做成可以漫游的场景。','ocean','published',0),
('光与深蓝','LIGHT, BELOW','图像','underwater.jpg','AIGC · 场景图像系列','images','光线、水面与深蓝。记录同一段旅程中，静止下来仍值得停留的画面。','stills','published',1),
('Personal Hub','BUILT TO CONNECT','开发','site-projects.jpg','Java · Spring Boot · 全栈实践','dev','用 Java、Spring Boot 与 MySQL，整理文章、项目和资源，搭建自己的内容空间。','hub','published',2),
('画面背后的语言','BEHIND THE FRAME','工作流','scene-sea.jpg','提示词 · 镜头设计 · 工作流','prompts','收集镜头语言、生成提示词与流程笔记，让创作方法也成为可以阅读的作品。','prompts','published',3),
('GPTImageKit','GENERATIVE TOOLKIT','工作流','cover-comfyui-flow.jpg','Python · ComfyUI 自研节点 · 11 个','nodes','以 Python 连接云端图像 API，组织提示词优化、生图与局部重绘，现役 11 个节点。','nodes','published',4),
('MiniMax H3','CREATIVE PIPELINE','工作流','cover-comfyui-h3.jpg','AI 视频 · 人物替换 / 动作迁移','workflow','连接分镜、图像、视频生成与剪辑，实践人物替换、动作迁移及音轨回封。','h3','published',5),
('蒋家小仙女','SERIAL DRAMA','影像','films/manju-720p.jpg','AI 漫剧 · 第 42 集 · 82 秒','case','82 秒竖屏成片：从剧本、分镜到图生视频，逐镜生成后剪辑成集。','manju','published',6),
('法式短片试做','FRENCH SHORT STUDY','图像','still-french-01.jpg','分镜 · 美术设定 · 未成片','images','一次没跑完的实验：分镜、美术设定与参考视频都在，成片未完成。','french','published',7);