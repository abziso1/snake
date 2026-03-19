# Snake Game

前后端分离的贪吃蛇游戏，包含用户注册登录、JWT 鉴权、成绩保存、个人历史和最高分排行榜，并附带 Docker 一键部署脚本。

## 技术栈

- 后端：JDK 21、Maven、Spring Boot 3、MyBatis-Plus、MySQL 8
- 前端：Vue 3、Vite、Pinia、Vue Router、Canvas
- 部署：Docker、Docker Compose、Nginx

## 目录结构

- `backend`：Spring Boot 后端
- `frontend`：Vue 前端
- `docker-compose.yml`：本地或服务器一键部署

## 本地开发

### 1. 启动 MySQL

创建数据库 `snake_game`，或直接使用 Docker 启动一个 MySQL 8 容器。

### 2. 启动后端

在 `backend` 目录执行：

```bash
mvn spring-boot:run
```

默认读取以下环境变量：

- `MYSQL_HOST`
- `MYSQL_PORT`
- `MYSQL_DATABASE`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `JWT_SECRET`
- `CORS_ALLOWED_ORIGINS`

后端会在启动时自动执行 `schema.sql` 创建表结构。

### 3. 启动前端

在 `frontend` 目录执行：

```bash
npm install
npm run dev
```

开发环境默认通过 Vite 代理 `/api` 到 `http://localhost:8080`。

## Docker 部署

1. 复制环境变量模板：

```bash
cp .env.example .env
```

2. 启动全部服务：

```bash
docker compose up -d --build
```

3. 访问：

- 前端：`http://localhost`
- 后端：`http://localhost:8080`
- 健康检查：`http://localhost:8080/actuator/health`

## 主要接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `POST /api/scores`
- `GET /api/scores/me`
- `GET /api/leaderboard`

## 鉴权实现

- 后端使用 `HandlerInterceptor` 解析 `Authorization: Bearer <token>`
- 解析出的用户 ID 放入 `ThreadLocal`
- Controller / Service 通过 `UserContext.requireCurrentUserId()` 读取当前用户
- 请求结束后在 `afterCompletion` 中清理上下文，避免线程复用污染
