# 中国民俗艺术传承平台

学校演示项目：Vue 前端 + Java / Spring Boot 后端 + MySQL 数据库。

## 一键启动

需要 Docker、Java 17+、Maven、Node.js。

在项目根目录运行：

    ./start.sh

脚本会启动 MySQL，复用已运行的服务或启动 Spring 后端和 Vue 前端，然后打开 http://localhost:5173。按 Ctrl+C 停止本脚本启动的前后端；MySQL 会继续运行，数据保存在 Docker 卷中。

需要停止 MySQL 时，在项目根目录运行 docker compose stop。

数据库连接位置：backend/src/main/resources/application.yml，默认地址 localhost:3306，账号和密码为 root。
