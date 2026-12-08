> **归档状态（2026-12）**
>
> 本项目已停止开发，服务器到期后不再续费；代码已封存到 GitHub 私有仓库。
> 归档标签：`archive-2026-12`（本仓库 `feature/visual-content-admin`）
> 前端：[ocean-portfolio](https://github.com/YUXIN4798/ocean-portfolio)；媒体：[ocean-portfolio-media](https://github.com/YUXIN4798/ocean-portfolio-media)
>
> 下面的启动说明保留原样，作为开发记录。

## 这是什么

Spring Boot 3.5 + Thymeleaf + MySQL 的个人站点后端：`/admin` 内容后台 + `/api/**` JSON 接口。前端是 React SPA（ocean-portfolio），同源部署时由本服务托管 `dist/client`。

## 技术栈

- Java 17 · Spring Boot 3.5.5 · Maven
- Thymeleaf 后台、Spring Data JPA、Flyway、MySQL 8
- 测试：JUnit / Spring Boot Test（H2）

## 内容与接口

- 后台：`/admin/login`，模块含 worlds / films / works / dossiers / journal / resources / prompts / profile / music / systems / posts
- API：`/api/worlds`、`/api/films`、`/api/works`、`/api/dossiers`、`/api/journal`、`/api/resources`、`/api/prompts`、`/api/profile`、`/api/music`、`/api/systems`、`/api/posts`、`/api/site`、`/api/search`
- 包络：`{ "ok": true, "data": ... }` / `{ "ok": false, "error": { "code", "message" } }`

## 数据库

- Docker：`personal-hub-mysql`，`127.0.0.1:3306`
- Flyway 迁移 `V1`–`V31`，只增不改
- 主要内容表：`works`(V19)、`dossiers`(V20)、`journal_entries`(V21)、`resources`(V22)、`prompts`(V23)、`profile`(V24)、`music_tracks`(V28)、`system_steps`(V29/V30)

## 归档说明

- 代码：本仓库（私有），分支 `feature/visual-content-admin`，标签 `archive-2026-12`
- 前端：[ocean-portfolio](https://github.com/YUXIN4798/ocean-portfolio)，分支 `master` / `feat/router-api`，同标签
- 媒体：`ocean-portfolio-media` 仓库的 `ocean-media-2026-12.tar.gz`
- 生产形态：Spring Boot 托管 SPA 与 API，Nginx 反代 443 → 8080；服务器到期后不再续费

---

# Personal Hub

Spring Boot 3 + Thymeleaf + MySQL 的个人数字基地项目。

## 启动步骤

改动 Tailwind class 或自定义 CSS 后，先重新编译静态样式：

```bash
scripts/build-css.sh
```

1. 启动 MySQL（Docker）

```bash
set -a
source .env
set +a
sg docker -c 'docker compose up -d'
```

2. 启动应用

```bash
ADMIN_PASSWORD=你的管理员密码 MYSQL_PASSWORD="$MYSQL_PASSWORD" mvn spring-boot:run
```

Spring Boot 不会自动读取本地 `.env`。本地开发时可先 `source .env`，或直接用
`env ADMIN_PASSWORD=... MYSQL_PASSWORD=... mvn spring-boot:run` 传入环境变量。
`MYSQL_PASSWORD` 没有默认值，缺失时应用会启动失败，避免生产误用弱口令。

如果应用前面有反向代理，需要在 `app.security.trusted-proxies` 中显式配置代理 IP 后，
登录限流才会读取 `X-Forwarded-For` 最左侧客户端 IP。默认直连场景使用 `remoteAddr`。
当前登录限流为单机内存实现，应用重启会清空计数；多实例部署需替换为 Redis/MySQL 等集中存储。

## 修改管理员密码

管理员账号密码必须通过环境变量 `ADMIN_PASSWORD` 管理，不把明文写入迁移文件或代码。

1. 在部署环境或本地 `.env` 中设置新的 `ADMIN_PASSWORD`。
2. 重启应用。
3. 应用启动时会读取 `ADMIN_PASSWORD`：如果未设置会 fail-fast 阻止启动；如果它与当前管理员 BCrypt hash 不匹配，会自动更新 `users` 表中 `admin` 账号的密码 hash；如果已匹配，则跳过。

历史迁移 V4-V7 曾写入过开发期管理员 BCrypt hash；V13 已将这些历史凭据覆盖为无人知晓的随机死口令 hash。fresh 部署或升级后仍必须设置 `ADMIN_PASSWORD`，由启动轮换逻辑写入真实管理员密码。

注意：不要把 `.env` 或明文密码提交到 Git。

## 数据说明

- `site_config` 表保留给 E3 首页动态化使用，用于站点名、联系方式、首页介绍等可配置内容。
- `projects.content` 是早期 Markdown 正文字段遗留列，应用代码不再使用；Flyway 只增不改，数据库列暂时保留。
