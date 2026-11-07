CREATE TABLE profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(64) NOT NULL,
    focus VARCHAR(128),
    school VARCHAR(128),
    major VARCHAR(128),
    education VARCHAR(64),
    period VARCHAR(64),
    github VARCHAR(255),
    gpa VARCHAR(16),
    available VARCHAR(64),
    icp VARCHAR(64),
    police VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO profiles (name, focus, school, major, education, period, github, gpa, available, icp, police) VALUES
('曹铭轩','Java 后端 / AI 应用','天津天狮学院','计算机应用技术','专科 · 在读','2024.09 — 2027.06（预计）','https://github.com/YUXIN4798','3.68','2026.11 起可实习','湘ICP备2026036754号-1','湘公网安备43132202001132号');

CREATE TABLE honors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    year_label VARCHAR(64) NOT NULL,
    title VARCHAR(200) NOT NULL,
    level_label VARCHAR(64),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO honors (year_label, title, level_label, sort_order) VALUES
('2026','华青杯 · 大学生人工智能大赛 Java 赛道','一等奖',0),
('2025 — 2026','校级三等奖学金','两次',1);

CREATE TABLE milestones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    period_label VARCHAR(64) NOT NULL,
    category VARCHAR(64) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO milestones (period_label, category, title, description, sort_order) VALUES
('2026.09','竞赛','华青杯 Java 赛道一等奖','算法技能竞答，Java 赛道全国一等奖。',0),
('2026.08 — 09','独立开发','搭建自己的数字基地','开发 Personal Hub，把文章、项目与资源整理到一个持续更新的网站，并完成备案上线。',1),
('2026.09 — 10','创作与工程','连接创作工具与生成能力','设计 ComfyUI 图像节点与 AI 视频流程，实践从分镜、生成到剪辑的完整链路。',2);

CREATE TABLE capabilities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    en VARCHAR(64) NOT NULL,
    title VARCHAR(128) NOT NULL,
    description VARCHAR(500),
    tools VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO capabilities (en, title, description, tools, sort_order) VALUES
('CODE & APPLICATION','Java 与应用开发','Java 17、Spring Boot 3、MySQL 表设计与索引、Flyway 版本管理，接口到部署一人走完。','Java 17, Spring Boot 3, MySQL, Flyway',0),
('IMAGE & MOTION','AIGC 与视觉创作','提示词工程、多参考图顺序控制、局部重绘与质感后处理，图像到成片的完整流程。','ComfyUI, Prompt, PR / AE / PS',1),
('WORKFLOW & DELIVERY','工具与流程搭建','用 Python 写 ComfyUI 自定义节点，把云端 API、生成任务与音视频处理串成可重复执行的流程。','Python, REST API, Docker / Nginx',2);

CREATE TABLE practices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    period_label VARCHAR(64) NOT NULL,
    role_label VARCHAR(64),
    title VARCHAR(128) NOT NULL,
    kind VARCHAR(128),
    description VARCHAR(500),
    tools VARCHAR(255),
    href VARCHAR(500),
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO practices (period_label, role_label, title, kind, description, tools, href, sort_order) VALUES
('2026.08 — 09','独立开发','Personal Hub','个人网站 / 数字基地','七个内容模块、十四个接口，Flyway 管理库结构，Docker + Nginx + HTTPS 部署，已完成 ICP 与公安备案。','JAVA 17 / SPRING BOOT 3 / MYSQL','https://www.caomingxuan.cn',0),
('2026.09 — 10','独立设计与实现','GPTImageKit','ComfyUI 图像节点包','十一个节点，覆盖文生图、提示词优化、风格迁移与局部重绘；蒙版归一化修复残影。','PYTHON / COMFYUI / IMAGE API',NULL,1),
('2026.09 — 10','工作流设计与工程实现','MiniMax H3','AI 视频生产流程','双分支人物替换与动作迁移，接口重试、任务落盘、成片音轨回封，已实际出片验证。','STORYBOARD / GENERATION / EDITING',NULL,2);