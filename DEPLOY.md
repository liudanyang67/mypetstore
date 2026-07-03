# MyPetStore Docker 部署指南

> 基于 Docker 容器化技术，将 MyPetStore（Spring Boot 2.7 + MySQL 8 + Nginx）部署到阿里云 Ubuntu 22.04 服务器。

---

## 一、容器架构说明

本项目使用 Docker Compose 编排 **三个容器**：

| 容器名 | 角色 | 技术栈 | 端口 |
|--------|------|--------|------|
| `petstore-mysql` | 数据库 | MySQL 8.0 | 3306 |
| `petstore-backend` | 前台后端 + 后台管理 | Spring Boot 2.7 (Java 8) | 8081 |
| `petstore-frontend` | 前端网关（反向代理） | Nginx 1.25 | 80 |

**访问入口：**
- 前台商店：`http://服务器IP/`
- 后台管理：`http://服务器IP/admin`
- 管理员账号：`admin` / `admin123`
- 测试用户：`user1` / `user123`

---

## 二、服务器准备

### 2.1 阿里云安全组配置

登录阿里云控制台 → ECS → 安全组，添加以下入方向规则：

| 端口范围 | 协议 | 授权对象 | 说明 |
|---------|------|---------|------|
| 80/80 | TCP | 0.0.0.0/0 | HTTP 访问（Nginx 前端） |
| 22/22 | TCP | 你的IP/32 | SSH 远程登录 |

> **注意：** 不建议对外暴露 3306 和 8081 端口，如需要请限定来源 IP。

### 2.2 SSH 连接服务器

```bash
ssh root@你的服务器公网IP
```

---

## 三、安装 Docker 环境

### 3.1 更新系统

```bash
apt update && apt upgrade -y
```

### 3.2 安装 Docker（使用阿里云镜像源加速）

```bash
# 安装依赖
apt install -y ca-certificates curl gnupg lsb-release

# 添加 Docker 官方 GPG 密钥（阿里云镜像）
install -m 0755 -d /etc/apt/keyrings
curl -fsSL https://mirrors.aliyun.com/docker-ce/linux/ubuntu/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg
chmod a+r /etc/apt/keyrings/docker.gpg

# 添加 Docker 软件源
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://mirrors.aliyun.com/docker-ce/linux/ubuntu \
  $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

# 安装 Docker
apt update
apt install -y docker-ce docker-ce-cli containerd.io docker-compose-plugin

# 验证安装
docker --version
docker compose version
```

### 3.3 配置 Docker 镜像加速（加速拉取镜像）

```bash
mkdir -p /etc/docker
cat > /etc/docker/daemon.json << 'EOF'
{
  "registry-mirrors": [
    "https://mirror.ccs.tencentyun.com",
    "https://registry.docker-cn.com"
  ]
}
EOF
systemctl daemon-reload
systemctl restart docker
```

### 3.4 设置 Docker 开机自启

```bash
systemctl enable docker
```

---

## 四、上传项目到服务器

### 4.1 在服务器上创建项目目录

```bash
mkdir -p /opt/mypetstore
```

### 4.2 从本地上传项目（方式一：SCP）

在你的 **本地电脑** 终端执行：

```bash
# 将整个项目上传到服务器（替换为你的服务器 IP）
scp -r ./my-pet-store-admin-backend root@你的服务器公网IP:/opt/mypetstore/
```

### 4.3 从 Git 仓库克隆（方式二：Git）

```bash
cd /opt/mypetstore
git clone 你的仓库地址 .
```

### 4.4 确认项目文件结构

```bash
cd /opt/mypetstore
ls -la
```

确认能看到以下文件/目录：

```
Dockerfile
docker-compose.yml
.dockerignore
pom.xml
src/
web/
nginx/
  └── nginx.conf
db/
  └── init.sql
```

---

## 五、构建并启动容器

### 5.1 一键构建并启动所有容器

```bash
cd /opt/mypetstore
docker compose up -d --build
```

**首次构建说明：**
- Maven 会下载所有依赖（约 200MB），耗时 3-5 分钟
- MySQL 镜像约 500MB，Nginx 约 180MB
- 首次总计约 10-15 分钟，后续重建仅需 2-3 分钟

### 5.2 查看容器运行状态

```bash
docker compose ps
```

正常输出应如下：

```
NAME               IMAGE                STATUS                  PORTS
petstore-mysql     mysql:8.0            Up (healthy)            0.0.0.0:3306->3306/tcp
petstore-backend   petstore-backend-1   Up                      0.0.0.0:8081->8081/tcp
petstore-frontend  nginx:1.25           Up                      0.0.0.0:80->80/tcp
```

> 等待 MySQL 状态变为 `healthy` 后，后端才会启动（通过 `depends_on` 控制）。

### 5.3 查看日志

```bash
# 查看所有容器日志
docker compose logs -f

# 只看后端日志
docker compose logs -f backend

# 只看 MySQL 日志
docker compose logs -f mysql
```

看到后端日志出现 `Started MyPetStoreApplication` 即表示启动成功。

---

## 六、验证部署

### 6.1 测试访问

在浏览器中打开：

- **前台商店首页：** `http://你的服务器公网IP/`
- **后台管理登录：** `http://你的服务器公网IP/admin/login`
- **Nginx 健康检查：** `http://你的服务器公网IP/health`

### 6.2 测试登录

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | user1 | user123 |

---

## 七、常用运维命令

```bash
# 停止所有容器
docker compose stop

# 启动已停止的容器
docker compose start

# 重启所有容器
docker compose restart

# 停止并删除容器（保留数据）
docker compose down

# 停止并删除容器和数据卷（慎用！会清除数据库数据）
docker compose down -v

# 重新构建后端（修改代码后）
docker compose up -d --build backend

# 进入 MySQL 容器执行 SQL
docker compose exec mysql mysql -uroot -proot@csu mypetstore

# 进入后端容器查看文件
docker compose exec backend /bin/sh

# 查看容器资源占用
docker stats
```

---

## 八、更新项目代码

当需要更新后端代码时：

```bash
cd /opt/mypetstore

# 1. 更新代码（通过 Git 或重新上传）
git pull

# 2. 仅重建并重启后端容器
docker compose up -d --build backend

# 3. 确认启动成功
docker compose logs -f backend
```

> 数据库数据存储在 Docker Volume `mysql_data` 中，重建后端容器不会丢失数据。

---

## 九、常见问题排查

### Q1: MySQL 容器启动失败

```bash
docker compose logs mysql
```
常见原因：磁盘空间不足、端口 3306 被占用。

### Q2: 后端连接数据库失败

确认 MySQL 容器状态为 `healthy`，且 `docker-compose.yml` 中的 `SPRING_DATASOURCE_URL` 使用了 `mysql` 作为主机名。

### Q3: 80 端口被占用

```bash
# 查看占用端口的进程
lsof -i :80
# 或修改 docker-compose.yml 中 frontend 的端口映射，如改为 8080:80
```

### Q4: 构建时 Maven 下载依赖超时

在 Dockerfile 的 Maven 构建阶段添加阿里云镜像，修改 Dockerfile 第一步：

```dockerfile
FROM maven:3.9-eclipse-temurin-8 AS builder
WORKDIR /build
# 使用阿里云 Maven 镜像加速
COPY pom.xml .
RUN mvn dependency:go-offline -B -Dmaven.repo.remote=https://maven.aliyun.com/repository/public
```

或在项目根目录创建 `settings.xml` 配置阿里云 Maven 镜像。

---

## 十、项目文件清单

```
my-pet-store-admin-backend/
├── Dockerfile              # 后端 Docker 构建文件
├── .dockerignore           # Docker 构建排除文件
├── docker-compose.yml      # 容器编排配置
├── nginx/
│   └── nginx.conf          # Nginx 反向代理配置
├── db/
│   └── init.sql            # 数据库初始化脚本（建表 + 示例数据）
├── pom.xml                 # Maven 项目配置
├── src/                    # Java 源代码
└── web/                    # 静态资源（CSS/JS/图片）
```
