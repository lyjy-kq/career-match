# 使用 Docker 部署指南（中文）

适用范围：本项目在服务器上使用 Docker 与 Docker Compose 一键部署（后端 + 前端 + MySQL）。

## 一、部署前准备
- 已安装 Docker 与 Docker Compose v2（docker compose 命令可用）
- 服务器开放端口：3000（前端）、8080（后端 API）、3306（MySQL）或按需修改 docker-compose.yml 的映射
- 推荐配置：2 CPU / 4GB 内存以上；磁盘≥10GB

## 二、首次部署（生产可用）
```bash
# 进入项目根目录（含 docker-compose.yml）
cd web+serve+sql

# 首次构建镜像（包含前端与后端）
docker compose build

# 后台启动全部服务
docker compose up -d

# 查看运行状态
docker compose ps
# 查看日志（示例：后端）
docker compose logs backend -f
```

启动后访问：
- 前端：http://<服务器IP>:3000
- 后端：http://<服务器IP>:8080
- MySQL：<服务器IP>:3306（用户名/密码见 docker-compose.yml 中 MYSQL_USER/MYSQL_PASSWORD）

## 三、目录与文件说明
- docker-compose.yml：编排文件，定义了 mysql、backend、frontend 三个服务
- work-serve/Dockerfile.latex：后端镜像构建文件（包含 LaTeX 环境）
- work-web/Dockerfile：前端镜像构建文件
- mysql-init/：可选的 MySQL 初始化 SQL 文件目录（首次初始化新数据卷时自动执行）

## 四、数据库初始化（可选）
如需在容器首次启动时自动建库/建表/导入数据：
1) 在项目根目录创建 mysql-init 目录
2) 将 SQL 文件放入其中（如 01_schema.sql、02_data.sql），容器首次初始化新数据卷时会按文件名顺序执行

示例 SQL 可参考下方示例：
```sql
-- 创建数据库（若已存在则忽略）
CREATE DATABASE IF NOT EXISTS career_match CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE career_match;
-- 自定义表结构与初始数据...
```

## 五、常用运维命令
```bash
# 启停与查看
docker compose up -d
docker compose stop
docker compose start
docker compose restart

# 查看日志
docker compose logs -f

# 重新构建（修改了代码或 Dockerfile）
docker compose build --no-cache && docker compose up -d

# 下线并删除容器（谨慎）
docker compose down
# 下线并删除容器+匿名卷（会清空数据库数据，谨慎）
docker compose down -v
```

## 六、生产反向代理（可选）
生产环境建议用 Nginx 监听 80/443，再转发到容器端口。示例配置见 Nginx反向代理示例.conf。

## 七、端口与环境修改
- 如需修改端口，编辑 docker-compose.yml 中 ports 字段（如 "8080:8080" 左侧为宿主机端口）
- 如需修改数据库账号/库名，编辑 docker-compose.yml 的 MYSQL_* 环境变量，同时调整应用配置

## 八、常见问题
1) 端口被占用：修改 docker-compose.yml 的宿主机端口或释放占用端口
2) MySQL 字符集：已在服务启动命令中设置为 utf8mb4/utf8mb4_unicode_ci
3) 首次启动时间较长：镜像构建与依赖安装需要时间，耐心等待并查看 logs

——
维护者：项目开发团队
更新时间：自动生成于部署指导
