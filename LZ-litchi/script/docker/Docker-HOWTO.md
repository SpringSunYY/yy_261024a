# Docker Build & Up

目标: 快速部署体验系统，帮助了解系统之间的依赖关系。
依赖：docker compose v2，删除`name: litchi-system`，降低`version`版本为`3.3`以下，支持`docker-compose`。

## 功能文件列表

```text
.
├── Docker-HOWTO.md
├── docker-compose.yml
├── docker.env                      <-- 提供docker-compose环境变量配置
├── sql/mysql/litchi-simp.sql       <-- MySQL 首次启动初始化脚本
├── ../../litchi-server/Dockerfile  <-- 需先在 LZ-litchi 目录执行 mvn package 生成 litchi-server.jar
└── ../../../LZ-litchi-ui-admin-vben/scripts/deploy/Dockerfile
```

## 构建 jar 包

在 `LZ-litchi` 目录执行（需要本机已装 JDK 21 + Maven）：

```shell
mvn clean package -Dmaven.test.skip=true
```

生成 `LZ-litchi/litchi-server/target/litchi-server.jar` 后，`docker-compose.yml` 中的 build context 才能构建后端镜像。

## 构建启动服务

```shell
docker compose --env-file docker.env up -d
```

首次运行会自动构建容器。可以通过`docker compose build [service]`来手动构建所有或某个docker镜像

`--env-file docker.env`为可选参数，只是展示了通过`.env`文件配置容器启动的环境变量，`docker-compose.yml`本身已经提供足够的默认参数来正常运行系统。

## 服务器的宿主机端口映射

- admin ui: http://localhost:8080
- api server: http://localhost:48080
- mysql: root/123456, port: 3306
- redis: port: 6379
