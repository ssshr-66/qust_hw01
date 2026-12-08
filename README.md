# 中国民俗艺术传承平台

学校演示项目：Vue 前端 + Java / Spring Boot 后端 + MySQL 数据库。

## 一键启动

需要 Docker、Java 17+、Maven、Node.js。

无论 macOS、Linux 还是 Windows，在项目根目录运行同一个命令：

    npm start

首次启动会自动启动 MySQL，安装缺少的前端依赖，构建并启动 Spring 后端、启动 Vue 前端，然后打开 http://localhost:5173。按 Ctrl+C 停止本次启动的前后端；MySQL 数据会保存在 Docker 卷中。
需要停止 MySQL 时，在项目根目录运行 docker compose stop。

数据库连接位置：backend/src/main/resources/application.yml，默认地址 localhost:3306，账号和密码为 root。

## 管理员账号

首次启动后，后端会自动创建演示管理员账号：

- 账号：admin
- 密码：admin123

管理员登录后可在顶部进入“内容管理”，维护文化资讯、民俗新闻和民俗活动。普通用户不能访问管理接口。

用户登录后可在活动详情报名。管理员后台可以查看报名记录、每场活动报名人数，以及用户和内容数量统计。
管理员后台也可查看注册用户并删除用户账号；删除用户时，其活动报名记录一并删除。
用户也可以在已报名活动的详情中取消报名。
