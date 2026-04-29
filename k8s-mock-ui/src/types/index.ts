// K8s 基础类型
export interface ObjectMeta {
  name: string;
  namespace?: string;
  uid?: string;
  creationTimestamp?: string;
  labels?: Record<string, string>;
  annotations?: Record<string, string>;
}

export interface TypeMeta {
  kind: string;
  apiVersion: string;
}

// 集群
export interface ClusterInfo {
  name: string;
  version: string;
  started: boolean;
  nodes: number;
  storeKeys: number;
}

export interface ClusterStats extends ClusterInfo {
  pods: number;
  deployments: number;
  services: number;
  configmaps: number;
  secrets: number;
  jobs: number;
  total: number;
}

// K8s 资源
export interface K8sResource {
  kind: string;
  apiVersion: string;
  metadata: ObjectMeta;
  spec?: Record<string, unknown>;
  status?: Record<string, unknown>;
  data?: Record<string, string>;
  [key: string]: unknown;
}

export interface K8sResourceList {
  kind: string;
  apiVersion: string;
  items: K8sResource[];
}

// API 发现
export interface APIGroupVersion {
  groupVersion: string;
  version: string;
}

export interface APIGroup {
  name: string;
  preferredVersion: APIGroupVersion;
  versions: APIGroupVersion[];
}

export interface APIGroupList {
  groups: APIGroup[];
}

export interface CoreAPIVersions {
  kind: string;
  versions: string[];
}

// API Explorer
export interface ApiRequest {
  method: 'GET' | 'POST' | 'PUT' | 'DELETE' | 'PATCH';
  url: string;
  headers: Record<string, string>;
  body: string;
}

export interface ApiResponse {
  status: number;
  statusText: string;
  headers: Record<string, string>;
  body: unknown;
  time: number;
}

export interface RequestHistory extends ApiRequest {
  id: string;
  timestamp: number;
  cluster: string;
}

// 资源类型定义
export const RESOURCE_TYPES = [
  { group: 'Core/v1', kind: 'nodes', namespaced: false },
  { group: 'Core/v1', kind: 'namespaces', namespaced: false },
  { group: 'Core/v1', kind: 'persistentvolumes', namespaced: false },
  { group: 'Core/v1', kind: 'pods', namespaced: true },
  { group: 'Core/v1', kind: 'services', namespaced: true },
  { group: 'Core/v1', kind: 'configmaps', namespaced: true },
  { group: 'Core/v1', kind: 'secrets', namespaced: true },
  { group: 'Core/v1', kind: 'serviceaccounts', namespaced: true },
  { group: 'Core/v1', kind: 'events', namespaced: true },
  { group: 'Core/v1', kind: 'limitranges', namespaced: true },
  { group: 'Core/v1', kind: 'resourcequotas', namespaced: true },
  { group: 'Core/v1', kind: 'persistentvolumeclaims', namespaced: true },
  { group: 'Core/v1', kind: 'endpoints', namespaced: true },
  { group: 'Apps/v1', kind: 'deployments', namespaced: true },
  { group: 'Apps/v1', kind: 'replicasets', namespaced: true },
  { group: 'Apps/v1', kind: 'daemonsets', namespaced: true },
  { group: 'Apps/v1', kind: 'statefulsets', namespaced: true },
  { group: 'Batch/v1', kind: 'jobs', namespaced: true },
  { group: 'Batch/v1', kind: 'cronjobs', namespaced: true },
  { group: 'Networking/v1', kind: 'ingresses', namespaced: true },
  { group: 'Networking/v1', kind: 'networkpolicies', namespaced: true },
  { group: 'Storage/v1', kind: 'storageclasses', namespaced: false },
  { group: 'RBAC/v1', kind: 'roles', namespaced: true },
  { group: 'RBAC/v1', kind: 'rolebindings', namespaced: true },
  { group: 'RBAC/v1', kind: 'clusterroles', namespaced: false },
  { group: 'RBAC/v1', kind: 'clusterrolebindings', namespaced: false },
  { group: 'Autoscaling/v1', kind: 'horizontalpodautoscalers', namespaced: true },
];
