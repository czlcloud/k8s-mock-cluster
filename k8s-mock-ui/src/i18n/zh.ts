export default {
  // 菜单
  menu: {
    dashboard: '仪表盘',
    clusters: '集群管理',
    resources: '资源浏览',
    apiExplorer: 'API 测试',
    settings: '系统设置',
  },
  title: 'K8s 模拟集群管理器',

  // Dashboard
  dashboard: {
    title: '仪表盘',
    clusters: '集群数量',
    nodes: '节点总数',
    pods: 'Pod 总数',
    objects: '资源对象',
    manage: '管理',
    resourceBrowser: '资源浏览',
    resourceDesc: '浏览节点、Pod、Deployment 等全部 K8s 资源',
    apiExplorer: 'API 测试',
    apiDesc: '交互式 REST 客户端，在线测试 K8s API',
    clusterMgmt: '集群管理',
    clusterMgmtDesc: '创建、管理和删除 K8s 集群',
  },

  // 集群
  cluster: {
    title: '集群管理',
    create: '创建集群',
    createTitle: '创建集群',
    name: '名称',
    version: '版本',
    status: '状态',
    nodes: '节点',
    objects: '对象数',
    running: '运行中',
    stopped: '已停止',
    empty: '暂无集群，请创建一个',
    confirmDelete: '确定删除此集群？',
    createSuccess: '集群创建成功',
    deleteSuccess: '集群删除成功',
    createFailed: '创建失败',
    deleteFailed: '删除失败',
    back: '返回',
    clusterDetail: '集群详情',
    resources: '资源列表',
    scope: '作用域',
    namespaced: '命名空间级',
    clusterScoped: '集群级',
  },

  // 资源浏览
  resource: {
    title: '资源浏览',
    selectCluster: '选择集群',
    namespace: '命名空间',
    refresh: '刷新',
    create: '新建',
    edit: '编辑',
    delete: '删除',
    name: '名称',
    created: '创建时间',
    actions: '操作',
    confirmDelete: '确定删除？',
    createSuccess: '创建成功',
    updateSuccess: '更新成功',
    deleteSuccess: '删除成功',
    invalidJSON: 'JSON 格式无效',
    loadFailed: '加载失败',
    apiGroup: 'API 组',
    kind: '类型',
  },

  // API Explorer
  apiExplorer: {
    title: 'API 测试',
    request: '请求',
    response: '响应',
    send: '发送',
    history: '历史记录',
    clear: '清空',
    noHistory: '暂无历史',
    cluster: '集群',
    method: '方法',
    url: 'URL',
    body: '请求体',
  },

  // 设置
  settings: {
    title: '系统设置',
    defaultCluster: '默认集群',
    defaultClusterDesc: '未选择集群时的默认目标',
    systemInfo: '系统信息',
    apiBaseUrl: '后端地址',
    version: '版本',
    save: '保存',
    saved: '保存成功',
    selectDefault: '选择默认集群',
    none: '未设置',
  },

  // 通用
  common: {
    status: '状态',
    loading: '加载中...',
    error: '加载失败',
    retry: '重试',
  }
};
