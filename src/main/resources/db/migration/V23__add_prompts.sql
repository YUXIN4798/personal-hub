CREATE TABLE prompts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    image VARCHAR(500) NOT NULL,
    text TEXT NOT NULL,
    slug VARCHAR(128) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'draft',
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_prompts_slug (slug),
    KEY idx_prompts_status_sort_order_id (status, sort_order, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO prompts (name, image, text, slug, status, sort_order) VALUES
('海面循环','surface.jpg','以输入图像为首帧和尾帧，生成固定机位、首尾自然衔接的海面循环镜头。保留原图的构图、夕阳位置、云层形状和冷暖色关系。相机始终停留在海平面，不平移、不旋转、不变焦。海浪自然起伏，近处的小浪偶尔轻轻拍过镜头下沿，水珠短暂滑落，远处海面保持连续细腻的反光。少量海鸟从远处天空掠过，并在结束前离开画面。水流、云层和光照保持克制，最后平稳回到起始水面状态。','surface-loop','published',0),
('水下仰视','underwater.jpg','相机固定在水下，保持向上仰视水面的角度、位置和焦距。水面持续自然起伏，夕阳穿过波纹形成流动的金色焦散和柔和光束，光线随水面轻微摆动，曝光和色温保持稳定。少量细小悬浮颗粒缓慢漂动，一小群体型自然的小鱼从右向左游过，并在结束前离开镜头。保留上方暖金色与下方冷蓝色的层次。以输入图像为首尾帧，运动缓慢，首尾衔接自然，无镜头位移。','below-light','published',1),
('海底循环','seabed.jpg','相机固定俯视幽暗海底，画面沿用输入图像的岩石、沙地、水草、海星与贝壳的位置。蓝黑色海水中只有微弱的散射光。稀疏的小气泡缓慢向上漂浮，细小沙粒和悬浮物随轻微水流移动，水草以不同节奏小幅摆动。海星、贝壳和岩石保持稳定。光线缓慢变化，避免高频闪烁或大面积明暗跳变。保持安静、深邃和克制的运动，结尾回到与首帧一致的构图与光照，形成自然循环。','deep-loop','published',2);