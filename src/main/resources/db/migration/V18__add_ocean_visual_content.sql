CREATE TABLE worlds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    title_en VARCHAR(128) NOT NULL,
    description VARCHAR(500),
    image VARCHAR(500) NOT NULL,
    tint VARCHAR(32),
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_worlds_slug (slug),
    KEY idx_worlds_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE films (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    title_en VARCHAR(255) NOT NULL,
    image VARCHAR(500) NOT NULL,
    src VARCHAR(500) NOT NULL,
    tag VARCHAR(128),
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'published',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_films_slug (slug),
    KEY idx_films_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO worlds (name,title_en,description,image,tint,slug,status,sort_order) VALUES
('海面 · 夕照','SURFACE','暖金色的落日留在天际，海浪从镜头前缓缓经过。旅程从光线最温柔的地方开始。','surface.jpg','#d7b590','surface','published',1),
('水下 · 浮光','BELOW','抬头看水面，波纹把光切成缓慢流动的形状。冷蓝与暖金在这里相遇。','underwater.jpg','#8bc8ce','below','published',2),
('海底 · 深蓝','DEEP BLUE','光线变得稀薄，沙石、水草与细小气泡留在安静的深处。继续靠近那些容易被忽略的细节。','seabed.jpg','#8cabbf','deep-blue','published',3),
('车厢 · 向光','CARRIAGE','车窗把天空切成一段一段，电线杆一根接一根退场。整段旅程从这里开始移动。','scene-corridor-1.jpg','#c9a978','carriage','published',4),
('窗景 · 逆光','WINDOW','逆光下车厢内只剩轮廓，窗外的世界比室内亮一档。安静，但有速度感。','scene-window-right.jpg','#b9c6c9','window','published',5),
('海面 · 平视','SEA LEVEL','视线压到与海面齐平，远处只剩一条线。风把云推得很慢。','scene-sea.jpg','#e0b98d','sea-level','published',6);

INSERT INTO films (name,title_en,image,src,tag,slug,status,sort_order) VALUES
('海面循环','SURFACE / A QUIET BEGINNING','surface.jpg','surface.mp4','固定机位 · 循环影像','surface-loop','published',1),
('水下仰视','BELOW / FOLLOW THE LIGHT','underwater.jpg','underwater.mp4','水面焦散 · 循环影像','below-light','published',2),
('海底微光','DEEP / A SLOWER RHYTHM','seabed.jpg','seabed.mp4','环境细节 · 循环影像','deep-rhythm','published',3),
('蒋家小仙女 · 第42集','DRAMA / VERTICAL 9:16','films/manju-720p.jpg','films/manju-720p.mp4','竖屏 9:16 · 82 秒 · 全片','jiang-family-fairy','published',4),
('RTX5090 宣传','PROMO / CUT TO RHYTHM','films/rtx-1080p.jpg','films/rtx-1080p.mp4','横屏 16:9 · 30 秒','rtx5090-promo','published',5);