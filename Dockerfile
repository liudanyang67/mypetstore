# ============ 阶段1: Maven 构建 ============
FROM maven:3.9-eclipse-temurin-8 AS builder
WORKDIR /build

# 先复制 pom.xml 利用 Docker 缓存加速依赖下载
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制全部源码并打包
COPY src ./src
COPY web ./web
RUN mvn clean package -DskipTests -B

# ============ 阶段2: 运行环境 ============
FROM eclipse-temurin:8-jre
WORKDIR /app

# 从构建阶段复制 WAR 包
COPY --from=builder /build/target/mypetstore.war app.war

# 复制 web 静态资源目录（Spring Boot 通过 file:web/ 访问）
COPY --from=builder /build/web ./web

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.war"]
