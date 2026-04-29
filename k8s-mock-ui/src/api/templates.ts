import { apiClient } from './client';

export interface Template {
  name: string;
  resourceKind: string;
  resourceApiVersion: string;
  description: string;
  content: string;
  category: string;
  namespaced: boolean;
  builtin: boolean;
}

export async function listTemplates(resourceKind?: string): Promise<Template[]> {
  const params = resourceKind ? { resourceKind } : {};
  const { data } = await apiClient.get('/api/templates', { params });
  return data;
}

export async function getTemplate(name: string): Promise<Template> {
  const { data } = await apiClient.get(`/api/templates/${name}`);
  return data;
}

export async function createTemplate(template: Record<string, unknown>): Promise<Template> {
  const { data } = await apiClient.post('/api/templates', template);
  return data;
}

export async function updateTemplate(name: string, template: Record<string, unknown>): Promise<Template> {
  const { data } = await apiClient.put(`/api/templates/${name}`, template);
  return data;
}

export async function deleteTemplate(name: string): Promise<void> {
  await apiClient.delete(`/api/templates/${name}`);
}
