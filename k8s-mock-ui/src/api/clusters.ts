import { apiClient } from './client';
import type { ClusterInfo, ClusterStats } from '../types';

export async function listClusters(): Promise<ClusterInfo[]> {
  const { data } = await apiClient.get('/api/clusters');
  return data;
}

export async function createCluster(config: Record<string, unknown>): Promise<{ status: string; name: string }> {
  const { data } = await apiClient.post('/api/clusters', config);
  return data;
}

export async function deleteCluster(name: string): Promise<void> {
  await apiClient.delete(`/api/clusters/${name}`);
}

export async function getClusterStats(name: string): Promise<ClusterStats> {
  const { data } = await apiClient.get(`/api/clusters/${name}/stats`);
  return data;
}
