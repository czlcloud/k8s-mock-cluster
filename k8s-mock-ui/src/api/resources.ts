import { apiClient } from './client';
import type { K8sResourceList, K8sResource } from '../types';

function nsPath(ns: string) { return ns ? `/namespaces/${ns}` : ''; }

/** 判断是否为集群作用域资源（无namespace） */
function isClusterScoped(kind: string): boolean {
  return ['nodes','namespaces','persistentvolumes','storageclasses',
          'clusterroles','clusterrolebindings'].includes(kind);
}

/** 根据资源类型构造正确的API路径前缀 */
function apiPrefix(kind: string, namespace: string): string {
  const nsOnly = namespace && !isClusterScoped(kind) ? nsPath(namespace) : '';

  if (['deployments','replicasets','daemonsets','statefulsets'].includes(kind))
    return `/apis/apps/v1${nsOnly}`;
  if (['jobs','cronjobs'].includes(kind))
    return `/apis/batch/v1${nsOnly}`;
  if (['ingresses','networkpolicies'].includes(kind))
    return `/apis/networking.k8s.io/v1${nsOnly}`;
  if (kind === 'storageclasses')
    return `/apis/storage.k8s.io/v1`;
  if (['roles','rolebindings'].includes(kind))
    return `/apis/rbac.authorization.k8s.io/v1${nsOnly}`;
  if (['clusterroles','clusterrolebindings'].includes(kind))
    return `/apis/rbac.authorization.k8s.io/v1`;
  if (kind === 'horizontalpodautoscalers')
    return `/apis/autoscaling/v1${nsOnly}`;
  // core/v1
  return `/api/v1${nsOnly}`;
}

export async function listResources(kind: string, namespace: string): Promise<K8sResourceList> {
  const path = `${apiPrefix(kind, namespace)}/${kind}`;
  const { data } = await apiClient.get(path);
  return data;
}

export async function createResource(kind: string, namespace: string, body: Record<string, unknown>): Promise<K8sResource> {
  const path = `${apiPrefix(kind, namespace)}/${kind}`;
  const { data } = await apiClient.post(path, body);
  return data;
}

export async function updateResource(kind: string, namespace: string, name: string, body: Record<string, unknown>): Promise<K8sResource> {
  const path = `${apiPrefix(kind, namespace)}/${kind}/${name}`;
  const { data } = await apiClient.put(path, body);
  return data;
}

export async function deleteResource(kind: string, namespace: string, name: string): Promise<void> {
  const path = `${apiPrefix(kind, namespace)}/${kind}/${name}`;
  await apiClient.delete(path);
}

export async function rawRequest(method: string, url: string, body?: string): Promise<{ status: number; data: unknown; headers: Record<string, string> }> {
  const response = await apiClient.request({
    method, url,
    data: body ? JSON.parse(body) : undefined,
    validateStatus: () => true,
  });
  return { status: response.status, data: response.data, headers: response.headers as Record<string, string> };
}
