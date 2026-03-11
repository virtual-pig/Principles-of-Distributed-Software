## 电商系统 Docker 部署说明

### 1. 准备工作

在开始之前，请确保您已经安装了 Docker 和 Docker Compose。

### 2. 配置修改

在运行 `docker-compose up` 之前，您需要手动修改 `docker-compose.yml` 文件中的以下占位符：

- `YOUR_MYSQL_ROOT_PASSWORD`：替换为您为 MySQL `root` 用户设置的密码。**请确保在 `mysql` 服务和两个 `app` 服务中都使用相同的密码。**
- `YOUR_REDIS_PASSWORD`：替换为您为 Redis 设置的密码。**请确保在 `redis` 服务和两个 `app` 服务中都使用相同的密码。**
- `./mysql-data`：这是 MySQL 数据在您本地机器上存储的路径。您可以根据需要更改它。
- `./redis-data`：这是 Redis 数据在您本地机器上存储的路径。您可以根据需要更改它。

### 3. 打包 Spring Boot 应用

在项目根目录下，运行以下 Maven 命令来打包您的 Spring Boot 应用：

```bash
mvn clean package
```

这将会在 `target` 目录下生成一个 `ecommerce-1.0-SNAPSHOT.jar` 文件。

### 4. 启动服务

在项目根目录下，运行以下命令来构建并启动所有服务：

```bash
docker-compose up --build -d
```

- `--build` 标志会强制重新构建镜像。
- `-d` 标志会在后台运行容器。

### 5. 验证服务

- **Nginx**: 访问 `http://localhost`，您应该能看到商品详情页。
- **API**: 访问 `http://localhost/api/goods/1`，您应该能看到 ID 为 1 的商品信息。
- **后端服务**: 您可以分别访问 `http://localhost:8081/api/goods/1` 和 `http://localhost:8082/api/goods/1` 来直接测试两个后端实例。

### 6. 停止服务

要停止并移除所有容器、网络和数据卷，请在项目根目录下运行：

```bash
docker-compose down
```

如果您只想停止服务而不移除它们，可以运行：

```bash
docker-compose stop
```
