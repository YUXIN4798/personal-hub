-- 创作系统：每个系统由若干流程步骤组成（步骤行含所属系统信息，便于后台逐条维护）
CREATE TABLE system_steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    system_slug VARCHAR(64) NOT NULL,
    system_name VARCHAR(64) NOT NULL,
    system_en VARCHAR(64) NOT NULL,
    system_sort INT NOT NULL DEFAULT 0,
    step_en VARCHAR(64) NOT NULL,
    title VARCHAR(128) NOT NULL,
    copy_text VARCHAR(1000) NOT NULL,
    labels VARCHAR(255) NULL,
    image VARCHAR(500) NOT NULL,
    panel VARCHAR(64) NULL,
    step_sort INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_system_steps_order (status, system_sort, step_sort, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO system_steps
(system_slug, system_name, system_en, system_sort, step_en, title, copy_text, labels, image, panel, step_sort, status) VALUES
('creative-pipeline', '创作流程', 'CREATIVE PIPELINE', 0, '01 / DIRECTION', '从一个镜头开始', '先确定视角、空间和光线关系。用关键静帧校准画面，再展开完整的视觉叙事。', '镜头设定,光线与色彩,关键静帧', 'surface.jpg', 'images', 0, 'published'),
('creative-pipeline', '创作流程', 'CREATIVE PIPELINE', 0, '02 / MOTION', '让画面拥有呼吸', '停留场景与镜头转场分别制作。固定机位循环提供呼吸感，转场负责连接空间。', 'MiniMax H3,循环影像,镜头连续性', 'underwater.jpg', 'case', 1, 'published'),
('creative-pipeline', '创作流程', 'CREATIVE PIPELINE', 0, '03 / WORKFLOW', '组织成可复用流程', '把提示词、生成参数与制作步骤整理成流程，用 Python 与 ComfyUI 节点连接云端能力。', 'Python,ComfyUI,Cloud API', 'seabed.jpg', 'nodes', 2, 'published'),
('creative-pipeline', '创作流程', 'CREATIVE PIPELINE', 0, '04 / DELIVERY', '交付可交互的体验', '将素材放进网页，处理滚动、加载、播放和响应式布局。体验也在一次次验证中成形。', 'React,视频调度,浏览器验证', 'current-site.png', 'workflow', 3, 'published'),
('application-engineering', '开发链路', 'APPLICATION ENGINEERING', 1, '01 / STRUCTURE', '把需求拆成模块', '从内容、页面与接口出发，划分清楚的模块，让一个具体想法拥有可以逐步实现的结构。', '需求拆解,模块边界,数据结构', 'current-site.png', 'dev', 0, 'published'),
('application-engineering', '开发链路', 'APPLICATION ENGINEERING', 1, '02 / BACKEND', '连接服务与数据', '用 Java、Spring Boot 与 MySQL 组织内容和业务接口，让前端交互有实际的数据支撑。', 'Java 17,Spring Boot 3,MySQL', 'current-site.png', 'dev', 1, 'published'),
('application-engineering', '开发链路', 'APPLICATION ENGINEERING', 1, '03 / AI INTEGRATION', '让 AI 能力进入工具', '对接云端 API，把模型能力放进实际使用的节点和流程中，关注输入、输出与异常处理。', 'API,Python,自定义节点', 'underwater.jpg', 'nodes', 2, 'published'),
('application-engineering', '开发链路', 'APPLICATION ENGINEERING', 1, '04 / ITERATION', '验证，再继续迭代', '检查功能、布局和不同设备上的表现。保留每一版的依据，让下一次修改有迹可循。', 'Git,部署,持续迭代', 'seabed.jpg', 'dev', 3, 'published');
