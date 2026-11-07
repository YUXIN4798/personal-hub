ALTER TABLE resource_links ADD COLUMN url VARCHAR(500) NULL AFTER note;
ALTER TABLE resource_links ADD KEY idx_resource_links_group_name (group_name);

UPDATE resource_links SET url='https://www.jetbrains.com/idea/' WHERE slug='intellij-idea';
UPDATE resource_links SET url='https://www.navicat.com/' WHERE slug='navicat';
UPDATE resource_links SET url='https://www.postman.com/' WHERE slug='postman';
UPDATE resource_links SET url='https://www.oracle.com/java/technologies/downloads/' WHERE slug='oracle-jdk';
UPDATE resource_links SET url='https://dev.mysql.com/downloads/mysql/' WHERE slug='mysql-community';
UPDATE resource_links SET url='https://www.docker.com/products/docker-desktop/' WHERE slug='docker';
UPDATE resource_links SET url='https://github.com/YUXIN4798' WHERE slug='github-yuxin4798';
UPDATE resource_links SET url='https://github.com/comfyanonymous/ComfyUI' WHERE slug='comfyui-nodes';