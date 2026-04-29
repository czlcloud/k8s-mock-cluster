import React, { useEffect, useState, useCallback } from 'react';
import { Row, Col, Select, Tree, Table, Button, Modal, Space, Typography, message, Popconfirm, Input, Tabs, List, Tag } from 'antd';
import { PlusOutlined, DeleteOutlined, ReloadOutlined, EditOutlined, FileTextOutlined, SaveOutlined, SnippetsOutlined, FormatPainterOutlined } from '@ant-design/icons';
import { listResources, createResource, deleteResource, updateResource } from '../api/resources';
import { listClusters } from '../api/clusters';
import { listTemplates, deleteTemplate, createTemplate } from '../api/templates';
import type { Template } from '../api/templates';
import { RESOURCE_TYPES } from '../types';
import type { K8sResource } from '../types';
import { setCurrentCluster } from '../api/client';
import YamlEditor from '../components/YamlEditor';

const ResourceManagement: React.FC = () => {
  const [clusters, setClusters] = useState<string[]>([]);
  const [cluster, setCluster] = useState<string>(localStorage.getItem('currentCluster') || '');
  const [resourceKind, setResourceKind] = useState('pods');
  const [namespace, setNamespace] = useState('default');
  const [items, setItems] = useState<K8sResource[]>([]);
  const [loading, setLoading] = useState(false);
  const [editorOpen, setEditorOpen] = useState(false);
  const [editResource, setEditResource] = useState<K8sResource | null>(null);
  const [jsonContent, setJsonContent] = useState('');
  const [templates, setTemplates] = useState<Template[]>([]);
  const [targetFormat, setTargetFormat] = useState<'json' | 'yaml'>('json');
  const [saveAsName, setSaveAsName] = useState('');
  const [tplManagerOpen, setTplManagerOpen] = useState(false);

  useEffect(() => { (async () => { try { const c = await listClusters(); setClusters(c.map(x => x.name)); if (!cluster && c.length > 0) setCluster(c[0].name); } catch {} })(); }, []);

  useEffect(() => { loadTemplates(); }, [resourceKind]);

  const loadTemplates = async () => { try { setTemplates(await listTemplates(resourceKind)); } catch {} };

  const load = useCallback(async () => {
    if (!cluster) return; setCurrentCluster(cluster); setLoading(true);
    try { const res = await listResources(resourceKind, resourceKind === 'namespaces' || resourceKind === 'nodes' || resourceKind === 'persistentvolumes' || resourceKind === 'clusterroles' || resourceKind === 'clusterrolebindings' || resourceKind === 'storageclasses' ? '' : namespace); setItems(res?.items || []); } catch { message.error('Failed to load'); }
    setLoading(false);
  }, [cluster, resourceKind, namespace]);

  useEffect(() => { load(); }, [load]);

  const resType = RESOURCE_TYPES.find(r => r.kind === resourceKind);
  const nsRequired = resType?.namespaced ?? true;

  const detectFormat = (content: string): 'json' | 'yaml' => {
    const t = (content || '').trim(); return (t.startsWith('{') || t.startsWith('[')) ? 'json' : 'yaml';
  };
  const openCreate = () => {
    setEditResource(null);
    const content = templates.find(t => t.resourceKind === resourceKind)?.content || JSON.stringify({ metadata: { name: '', namespace: nsRequired ? namespace : undefined } }, null, 2);
    setJsonContent(content); setTargetFormat(detectFormat(content)); setEditorOpen(true);
  };
  const openCreateFromTemplate = (tpl: Template) => {
    setEditResource(null); setJsonContent(tpl.content); setTargetFormat(detectFormat(tpl.content)); setEditorOpen(true); setTplManagerOpen(false);
  };
  const openEdit = (r: K8sResource) => { setEditResource(r); setJsonContent(JSON.stringify(r, null, 2)); setTargetFormat('json'); setEditorOpen(true); };

  // K8s命名校验: DNS Subdomain, 最长253, 小写字母数字 + '-' + '.'
  const validateK8sName = (name: string): string | null => {
    if (!name || !name.trim()) return '名称不能为空';
    if (name.length > 253) return '名称不能超过253个字符';
    if (!/^[a-z0-9]([a-z0-9.-]*[a-z0-9])?$/.test(name)) return '名称必须小写字母/数字/-/.组成，以字母数字开头结尾';
    for (const seg of name.split('.')) { if (seg.length > 63) return `名称段 '${seg}' 超过63字符`; }
    return null;
  };

  const handleSave = async () => {
    try {
      const obj = JSON.parse(jsonContent);
      const resName = obj.metadata?.name || '';
      const err = validateK8sName(resName);
      if (err) { message.error(err); return; }
      if (nsRequired && namespace && !/^[a-z0-9]([a-z0-9-]*[a-z0-9])?$/.test(namespace)) { message.error('命名空间格式无效'); return; }
      if (editResource?.metadata?.name) { await updateResource(resourceKind, namespace, editResource.metadata.name, obj); message.success('Updated'); }
      else { await createResource(resourceKind, namespace, obj); message.success('Created'); }
      setEditorOpen(false); load();
    } catch { message.error('Invalid JSON or save failed'); }
  };

  const handleDelete = async (name: string) => {
    try { await deleteResource(resourceKind, namespace, name); message.success('Deleted'); load(); } catch { message.error('Delete failed'); }
  };

  const handleFormat = async () => {
    try {
      // 自动检测源格式，目标格式由用户选择
      const srcFormat = detectFormat(jsonContent);
      const resp = await fetch('/api/templates/format', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ content: jsonContent, inputFormat: srcFormat, outputFormat: targetFormat }),
      });
      const data = await resp.json();
      if (data.content) { setJsonContent(data.content); message.success(`格式化为 ${targetFormat.toUpperCase()} 完成`); }
      else { message.error(data.error || 'Format failed'); }
    } catch { message.error('格式化失败，请检查内容格式'); }
  };

  const handleSaveAsTemplate = async () => {
    try {
      const obj = JSON.parse(jsonContent);
      const tplName = saveAsName.trim() || `tpl-${resourceKind}-${Date.now()}`;
      await createTemplate({ name: tplName, resourceKind, resourceApiVersion: obj.apiVersion || 'v1', content: jsonContent, description: resourceKind + ' template', category: 'custom', namespaced: nsRequired, inputFormat: 'json' });
      message.success('Template saved: ' + tplName); loadTemplates(); setSaveAsName('');
    } catch { message.error('Failed to save template'); }
  };

  const treeData = [...new Set(RESOURCE_TYPES.map(r => r.group))].map(group => ({
    title: group, key: group, selectable: false,
    children: RESOURCE_TYPES.filter(r => r.group === group).map(r => ({ title: r.kind, key: r.kind, isLeaf: true })),
  }));

  return (
    <div>
      <Typography.Title level={3} style={{ marginBottom: 16 }}>资源管理</Typography.Title>
      <Row gutter={16}>
        <Col span={6}>
          <Space direction="vertical" style={{ width: '100%' }}>
            <Select value={cluster} onChange={(v) => { setCluster(v); setCurrentCluster(v); }} style={{ width: '100%' }} placeholder="选择集群" options={clusters.map(c => ({ value: c, label: c }))} />
            <Tree treeData={treeData} defaultExpandAll onSelect={(keys) => { if (keys.length > 0 && !String(keys[0]).includes('/')) setResourceKind(keys[0] as string); }} />
          </Space>
        </Col>
        <Col span={18}>
          <Space style={{ marginBottom: 12, width: '100%', justifyContent: 'space-between' }}>
            <Space>
              {nsRequired && <Input placeholder="namespace" value={namespace} onChange={e => setNamespace(e.target.value)} style={{ width: 120 }} />}
              <Button icon={<ReloadOutlined />} onClick={load}>刷新</Button>
              <Button icon={<SnippetsOutlined />} onClick={() => { loadTemplates(); setTplManagerOpen(true); }}>模板 ({templates.length})</Button>
            </Space>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>创建</Button>
          </Space>
          <Table dataSource={items} rowKey={(r) => r.metadata?.name || Math.random().toString()} loading={loading} size="small"
            columns={[
              { title: '名称', dataIndex: ['metadata', 'name'], render: (v: string) => <Typography.Text code>{v}</Typography.Text> },
              { title: '命名空间', dataIndex: ['metadata', 'namespace'], render: (v: string) => v || '-' },
              { title: '创建时间', dataIndex: ['metadata', 'creationTimestamp'], render: (v: string) => v ? new Date(v).toLocaleString() : '-' },
              { title: '操作', key: 'actions', width: 120, render: (_: unknown, r: K8sResource) => (
                  <Space>
                    <Button size="small" icon={<EditOutlined />} onClick={() => openEdit(r)} />
                    <Popconfirm title="确定删除？" onConfirm={() => handleDelete(r.metadata.name)}>
                      <Button size="small" danger icon={<DeleteOutlined />} />
                    </Popconfirm>
                  </Space>
                )},
            ]} />
        </Col>
      </Row>

      <Modal title={editResource ? '编辑资源' : '创建资源'} open={editorOpen} onOk={handleSave} onCancel={() => setEditorOpen(false)} width={900}
        footer={[
          <Input key="tplname" placeholder="模板名称（可选）" value={saveAsName} onChange={e => setSaveAsName(e.target.value)} style={{ width: 160 }} />,
          <Button key="tpl" icon={<SaveOutlined />} onClick={handleSaveAsTemplate}>保存为模板</Button>,
          <Button key="cancel" onClick={() => setEditorOpen(false)}>取消</Button>,
          <Button key="save" type="primary" onClick={handleSave}>{editResource ? '更新' : '创建'}</Button>,
        ]}>
        <Space style={{ marginBottom: 8 }}>
          <Button size="small" icon={<FormatPainterOutlined />} onClick={handleFormat}>格式化</Button>
          <Select size="small" value={targetFormat} onChange={v => setTargetFormat(v)} style={{ width: 110 }}
            options={[{ value: 'json', label: '转为 JSON' }, { value: 'yaml', label: '转为 YAML' }]} />
        </Space>
        <YamlEditor value={jsonContent} onChange={setJsonContent} language={targetFormat} height={400} />
      </Modal>

      <Modal title="资源模板" open={tplManagerOpen} onCancel={() => setTplManagerOpen(false)} footer={null} width={800}>
        <Tabs items={[
          { key: 'all', label: '全部', children: <TemplateList templates={templates} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'workload', label: '工作负载', children: <TemplateList templates={templates.filter(t => t.category === 'workload')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'network', label: '网络', children: <TemplateList templates={templates.filter(t => t.category === 'network')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'config', label: '配置', children: <TemplateList templates={templates.filter(t => t.category === 'config')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'storage', label: '存储', children: <TemplateList templates={templates.filter(t => t.category === 'storage')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'rbac', label: 'RBAC', children: <TemplateList templates={templates.filter(t => t.category === 'rbac')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
          { key: 'batch', label: '批处理', children: <TemplateList templates={templates.filter(t => t.category === 'batch')} onUse={openCreateFromTemplate} onDelete={async (n) => { await deleteTemplate(n); loadTemplates(); }} /> },
        ]} />
      </Modal>
    </div>
  );
};

const TemplateList: React.FC<{ templates: Template[]; onUse: (t: Template) => void; onDelete: (name: string) => void }> = ({ templates, onUse, onDelete }) => (
  <List size="small" dataSource={templates} locale={{ emptyText: '暂无模板' }} renderItem={(tpl) => (
    <List.Item actions={[
      <Button size="small" type="primary" icon={<PlusOutlined />} onClick={() => onUse(tpl)}>使用</Button>,
      tpl.category === 'custom' ? <Popconfirm title="删除此模板?" onConfirm={() => onDelete(tpl.name)}><Button size="small" danger icon={<DeleteOutlined />} /></Popconfirm> : null,
    ]}>
      <List.Item.Meta
        avatar={<FileTextOutlined style={{ fontSize: 20, color: tpl.category === 'custom' ? '#faad14' : '#1890ff' }} />}
        title={<Space>{tpl.name} {tpl.category === 'custom' && <Tag color="gold">自定义</Tag>}</Space>}
        description={<span><Tag>{tpl.resourceKind}</Tag> {tpl.description}</span>}
      />
    </List.Item>
  )} />
);

export default ResourceManagement;
