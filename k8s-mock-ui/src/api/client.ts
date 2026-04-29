import axios from 'axios';

const BASE_URL = localStorage.getItem('apiBaseUrl') || 'http://localhost:6443';

export const apiClient = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
});

export function setBaseUrl(url: string) {
  apiClient.defaults.baseURL = url;
  localStorage.setItem('apiBaseUrl', url);
}

export function getBaseUrl(): string {
  return apiClient.defaults.baseURL as string || BASE_URL;
}

// 多集群: 设置当前集群Header
let currentCluster = localStorage.getItem('currentCluster') || '';

export function setCurrentCluster(name: string) {
  currentCluster = name;
  localStorage.setItem('currentCluster', name);
}

export function getCurrentCluster(): string {
  return currentCluster;
}

// 请求拦截器: 自动添加集群Header
apiClient.interceptors.request.use((config) => {
  if (currentCluster && config.url && !config.url.includes('/clusters/') && !config.url.includes('/api/clusters')) {
    if (!config.url.startsWith('/clusters/')) {
      config.headers['X-K8s-Cluster'] = currentCluster;
    }
  }
  return config;
});
