# Multi-stage Docker build for K8s Mock Cluster (Spring Boot Multi-Module)
# Stage 1: Build with Maven
FROM --platform=linux/amd64 openjdk:8-jdk-alpine AS builder

WORKDIR /build
RUN apk add --no-cache maven

# 阿里云Maven镜像仓库
COPY settings.xml /root/.m2/settings.xml

# 先复制所有POM文件（利用Docker缓存层）
COPY pom.xml .
COPY k8s-mock-model/pom.xml k8s-mock-model/
COPY k8s-mock-config/pom.xml k8s-mock-config/
COPY k8s-mock-store/pom.xml k8s-mock-store/
COPY k8s-mock-cluster-core/pom.xml k8s-mock-cluster-core/
COPY k8s-mock-server/pom.xml k8s-mock-server/

# 下载依赖
RUN mvn dependency:go-offline -B -s /root/.m2/settings.xml

# 复制源码并构建
COPY k8s-mock-model/src k8s-mock-model/src/
COPY k8s-mock-config/src k8s-mock-config/src/
COPY k8s-mock-store/src k8s-mock-store/src/
COPY k8s-mock-cluster-core/src k8s-mock-cluster-core/src/
COPY k8s-mock-server/src k8s-mock-server/src/
RUN mvn package -DskipTests -B -s /root/.m2/settings.xml

# Stage 2: Runtime
FROM --platform=linux/amd64 openjdk:8-jre-alpine

WORKDIR /app
COPY --from=builder /build/k8s-mock-server/target/k8s-mock-server-1.0.0.jar app.jar
COPY config.yaml config.yaml
COPY config-mysql.yaml config-mysql.yaml
COPY examples/ examples/

EXPOSE 6443

ENTRYPOINT ["java", "-jar", "app.jar"]
