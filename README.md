# K8s Mock Cluster

A multi-cluster Kubernetes API mock server for development and testing, built with Spring Boot and React.

## Features

- **Multi-Cluster Support** — Route requests to different mock clusters by cluster name
- **26 K8s Resource Types** — Full CRUD + PATCH semantics for all common resources:
  Pod, Deployment, Service, ConfigMap, Secret, Namespace, Node, PV, PVC, Ingress,
  DaemonSet, StatefulSet, ReplicaSet, Job, CronJob, HPA, ServiceAccount, Role,
  RoleBinding, ClusterRole, ClusterRoleBinding, NetworkPolicy, Endpoints,
  LimitRange, ResourceQuota, CustomResourceDefinition
- **K8s-Compatible API** — Matches real Kubernetes API semantics (POST→201, PATCH partial update, etc.)
- **Name Validation** — DNS subdomain/label validation matching K8s rules
- **Template System** — 26 built-in skeleton templates for quick resource creation
- **Multi-Storage Backend** — MySQL/persistent storage with cluster name isolation
- **Web UI** — React + Ant Design management console with YAML/JSON editor
- **Multi-Version** — Supports K8s API versions v1.28 through v1.32

## Architecture

```
┌──────────────────────────────────────────┐
│              React UI (Ant Design)        │
│   Cluster Explorer │ YAML Editor │ Forms  │
└──────────────────┬───────────────────────┘
                   │ REST API
┌──────────────────┴───────────────────────┐
│           k8s-mock-server                 │
│  ┌─────────────────────────────────────┐ │
│  │      ClusterRegistry (Routing)       │ │
│  └─────────────────────────────────────┘ │
│  ┌───────────┐ ┌───────────┐ ┌────────┐  │
│  │ BaseCluster│ │BaseNamesp │ │ Base*  │  │
│  │ Controller │ │Controller │ │ Controllers│
│  └───────────┘ └───────────┘ └────────┘  │
└──────────────────┬───────────────────────┘
                   │
┌──────────────────┴───────────────────────┐
│           k8s-mock-store                  │
│       MySQL / Memory Storage              │
└──────────────────────────────────────────┘
```

## Project Structure

```
k8s-mock-cluster/
├── k8s-mock-model/        # Resource model classes (26 K8s types)
├── k8s-mock-core/         # Cluster registry, controller hierarchy, routing
├── k8s-mock-store/        # MySQL and in-memory storage implementations
├── k8s-mock-server/        # Spring Boot entry point + REST controllers
├── k8s-mock-config/        # Configuration (encrypted DB credentials)
├── k8s-mock-ui/            # React + Vite + Ant Design frontend
├── examples/               # Sample K8s resource YAML files
├── docker-compose.yml      # Standalone deployment
├── docker-compose-mysql.yml # With MySQL 5.7
└── config.yaml             # Cluster configuration
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 2.7, MyBatis-Plus, MySQL |
| Frontend | React 19, Ant Design 6, TypeScript, Vite |
| Database | MySQL 5.7 (utf8mb4) |
| Build | Maven multi-module |

## Quick Start

```bash
# Build
mvn clean package -DskipTests -s settings.xml

# Start with in-memory storage
docker compose up -d

# Or with MySQL
docker compose -f docker-compose-mysql.yml up -d
```

Access the UI at `http://localhost:5173`.

## API Examples

```bash
# List pods in a namespace
GET /api/v1/namespaces/default/pods

# Create a deployment
POST /api/v1/namespaces/default/deployments
Content-Type: application/json
{...}

# Patch a service (JSON Merge Patch)
PATCH /api/v1/namespaces/default/services/my-svc
Content-Type: application/merge-patch+json
{"spec":{"ports":[{"port":8080}]}}

# Multi-cluster routing (via header)
GET /api/v1/namespaces/default/pods
X-Cluster-Name: cluster-02
```

## Configuration

Database password uses AES-128 encryption:
```yaml
database:
  password: ENC(base64_encrypted_password)
```

Cluster definitions in `config.yaml`:
```yaml
clusters:
  - name: cluster-01
    version: v1.30
    storage: mysql
  - name: cluster-02
    version: v1.29
    storage: memory
```

## Frontend Pages

| Page | Description |
|------|-------------|
| Cluster Explorer | Browse and manage resources across clusters |
| Resource Editor | YAML/JSON editor with syntax highlighting |
| Template Manager | 26 built-in templates, create custom templates |
| Resource List | Table view with filters, search, CRUD actions |
| Cluster Overview | Multi-cluster dashboard |
| Settings | Configuration management |
