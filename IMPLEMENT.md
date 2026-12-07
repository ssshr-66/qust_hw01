# 中国民俗艺术传承平台实现说明

## 技术结构

- Java 17 + Spring Boot 3.5 + Spring Web + Spring JDBC
- Vue 3 + Vite
- MySQL 8.4
- 前端通过 REST API 调用后端，后端通过 JDBC 读写数据库。

## 当前实现

- 用户注册、登录和退出；密码使用 BCrypt 摘要保存。
- 文化资讯、民俗新闻、民俗活动从 MySQL 查询并展示。
- 启动时自动建表并写入少量演示数据。
- 数据库连接地址和端口在 backend/src/main/resources/application.yml。
- docker-compose.yml 提供本地 MySQL，便于本机启动。

## 目录

- frontend：Vue 页面及开发配置。
- backend：Spring Boot 接口、SQL 建表和演示数据。
- docker-compose.yml：本地 MySQL 容器配置。

详见 README.md 的启动步骤。
\n## 开发约定\n\n面向学校演示，保持代码短、直观；只保留当前功能需要的校验和错误提示。\n