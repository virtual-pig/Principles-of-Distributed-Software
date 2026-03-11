# 使用 Eclipse Temurin 17 镜像，这是 OpenJDK 的官方推荐替代品
FROM eclipse-temurin:17-jdk-jammy

# 将 Spring Boot 的 jar 包添加到容器中
ARG JAR_FILE=target/ecommerce-1.0-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java","-jar","/app.jar"]
