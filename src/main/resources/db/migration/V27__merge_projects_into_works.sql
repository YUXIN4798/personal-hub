-- 把旧站「项目管理」的已发布项目并入新站作品目录，归到「开发」分类。
-- 幂等：slug 或同名作品已存在时跳过；封面缺失时用开发主题占位图。
INSERT INTO works (name, en, kind, image, meta, panel, note, slug, status, sort_order)
SELECT
    p.title,
    UPPER(LEFT(p.slug, 120)),
    '开发',
    COALESCE(NULLIF(p.cover_image_url, ''), 'site-projects.jpg'),
    LEFT(COALESCE(p.tech_stack, ''), 255),
    'dev',
    LEFT(COALESCE(p.summary, ''), 1000),
    p.slug,
    'published',
    100 + COALESCE(p.sort_order, 0)
FROM projects p
WHERE p.status = 'published'
  AND NOT EXISTS (SELECT 1 FROM works w WHERE w.slug = p.slug)
  AND NOT EXISTS (SELECT 1 FROM works w WHERE w.name = p.title);
