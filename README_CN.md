# K8s Mock Cluster

多集群 Kubernetes API 模拟服务器，用于开发和测试，基于 Spring Boot 和 React 构建。

## 功能特性

- **多集群支持** — 按集群名称路由请求到不同模拟集群
- **26 种 K8s 资源类型** — 完整 CRUD + PATCH 语义：
  Pod、Deployment、Service、ConfigMap、Secret、Namespace、Node、PV、PVC、Ingress、
  DaemonSet、StatefulSet、ReplicaSet、Job、CronJob、HPA、ServiceAccount、Role、
  RoleBinding、ClusterRole、ClusterRoleBinding、NetworkPolicy、Endpoints、
  LimitRange、ResourceQuota、CustomResourceDefinition
- **K8s 兼容 API** — 匹配真实 K8s API 语义（POST→201、PATCH 部分更新 等）
- **命名校验** — DNS 子域名/标签校验，符合 K8s 规范
- **模板系统** — 26 个内置骨架模板，快速创建资源
- **多存储后端** — MySQL / 内存存储，集群名隔离
- **Web 管理界面** — React + Ant Design 管理控制台，集成 YAML/JSON 编辑器
- **多版本兼容** — 支持 K8s API 版本 v1.28 至 v1.32

## 架构

```
┌──────────────────────────────────────────┐
│         React UI (Ant Design)             │
│   集群浏览器 │ YAML 编辑器 │ 资源表单      │
└──────────────────┬───────────────────────┘
                   │ REST API
┌──────────────────┴───────────────────────┐
│           k8s-mock-server                 │
│  ┌─────────────────────────────────────┐ │
│  │      ClusterRegistry (路由)          │ │
│  └─────────────────────────────────────┘ │
│  ┌───────────┐ ┌───────────┐ ┌────────┐  │
│  │ 基础集群   │ │基础命名空间│ │ 其他基  │  │
│  │ 控制器     │ │ 控制器    │ │ 础控制器│  │
│  └───────────┘ └───────────┘ └────────┘  │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────┴───────────────────────┐
│           k8s-mock-store                  │
│       MySQL / 内存存储                    │
└──────────────────────────────────────────┘
```

## 项目结构

```
k8s-mock-cluster/
├── k8s-mock-model/        # 资源模型类（26 种 K8s 类型）
├── k8s-mock-core/         # 集群注册、控制器层级、路由
├── k8s-mock-store/        # MySQL 和内存存储实现
├── k8s-mock-server/        # Spring Boot 入口 + REST 控制器
├── k8s-mock-config/        # 配置（加密数据库密码）
├── k8s-mock-ui/            # React + Vite + Ant Design 前端
├── examples/               # K8s 资源 YAML 示例
├── docker-compose.yml      # 独立部署
├── docker-compose-mysql.yml # 含 MySQL 5.7
└── config.yaml             # 集群配置
```

## 技术栈

| 层级 | 技术 |
|-------|-----------|
| 后端 | Spring Boot 2.7、MyBatis-Plus、MySQL |
| 前端 | React 19、Ant Design 6、TypeScript、Vite |
| 数据库 | MySQL 5.7（utf8mb4） |
| 构建 | Maven 多模块 |

## 快速启动

```bash
# 构建
mvn clean package -DskipTests -s settings.xml

# 使用内存存储启动
docker compose up -d

# 或使用 MySQL 启动
docker compose -f docker-compose-mysql.yml up -d
```

访问 `http://localhost:5173` 进入管理界面。

## API 示例

```bash
# 列出命名空间中的 Pod
GET /api/v1/namespaces/default/pods

# 创建 Deployment
POST /api/v1/namespaces/default/deployments
Content-Type: application/json
{...}

# 更新 Service（JSON Merge Patch）
PATCH /api/v1/namespaces/default/services/my-svc
Content-Type: application/merge-patch+json
{"spec":{"ports":[{"port":8080}]}}

# 多集群路由（通过 Header）
GET /api/v1/namespaces/default/pods
X-Cluster-Name: cluster-02
```

## 配置说明

数据库密码使用 AES-128 加密：
```yaml
database:
  password: ENC(base64加密后的密文)
```

`config.yaml` 集群定义：
```yaml
clusters:
  - name: cluster-01
    version: v1.30
    storage: mysql
  - name: cluster-02
    version: v1.29
    storage: memory
```

## 前端页面

| 页面 | 说明 |
|------|-------------|
| 集群浏览器 | 跨集群浏览和管理资源 |
| 资源编辑器 | 带语法高亮的 YAML/JSON 编辑器 |
| 模板管理 | 26 个内置模板，可创建自定义模板 |
| 资源列表 | 表格视图，支持筛选、搜索、CRUD |
| 集群概览 | 多集群仪表盘 |
| 系统设置 | 配置管理 |
