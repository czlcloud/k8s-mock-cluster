import React, { useEffect, useState } from 'react';
import { Card, Row, Col, Button, Modal, Form, Input, Select, Tag, Typography, Space, Popconfirm, message, Spin, Steps } from 'antd';
import { PlusOutlined, DeleteOutlined, EyeOutlined, EditOutlined, ThunderboltOutlined, ClusterOutlined, SettingOutlined, CheckCircleOutlined, MinusCircleOutlined, BuildOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { listClusters, createCluster, deleteCluster } from '../api/clusters';
import type { ClusterInfo } from '../types';
import { setCurrentCluster } from '../api/client';

const VERSIONS = ['v1.28.0','v1.29.0','v1.30.0','v1.31.0','v1.32.0'];

interface NodeItem { name: string; ip: string; role: string; }

const ClusterList: React.FC = () => {
  const [clusters, setClusters] = useState<ClusterInfo[]>([]);
  const [loading, setLoading] = useState(true);
  const [wizardOpen, setWizardOpen] = useState(false);
  const [wizardStep, setWizardStep] = useState(0);
  const [editMode, setEditMode] = useState(false);
  const [selectedPreset, setSelectedPreset] = useState<string | null>(null);
  const [form] = Form.useForm();
  const [nodes, setNodes] = useState<NodeItem[]>([]);
  const [clusterName, setClusterName] = useState('');
  const [clusterVersion, setClusterVersion] = useState('v1.28.0');
  const navigate = useNavigate();

  const load = async () => { setLoading(true); try { setClusters(await listClusters()); } catch {} setLoading(false); };
  useEffect(() => { load(); }, []);

  const applyPreset = (type: 'single' | 'ha3' | 'ha5' | 'custom') => {
    setSelectedPreset(type);
    let presetNodes: NodeItem[] = [];
    if (type === 'single') {
      presetNodes = [{name:'master-01',ip:'192.168.1.10',role:'control-plane'},{name:'worker-01',ip:'192.168.1.20',role:'worker'}];
      setClusterName('dev-cluster'); setClusterVersion('v1.28.0');
    } else if (type === 'ha3') {
      presetNodes = [{name:'cp-01',ip:'10.0.0.10',role:'control-plane'},{name:'cp-02',ip:'10.0.0.11',role:'control-plane'},{name:'cp-03',ip:'10.0.0.12',role:'control-plane'},{name:'node-01',ip:'10.0.1.10',role:'worker'},{name:'node-02',ip:'10.0.1.11',role:'worker'}];
      setClusterName('ha-cluster'); setClusterVersion('v1.29.0');
    } else if (type === 'ha5') {
      presetNodes = [{name:'cp-01',ip:'10.0.0.10',role:'control-plane'},{name:'cp-02',ip:'10.0.0.11',role:'control-plane'},{name:'cp-03',ip:'10.0.0.12',role:'control-plane'}];
      for (let i=1;i<=5;i++) presetNodes.push({name:`node-0${i}`,ip:`10.0.1.1${i}`,role:'worker'});
      setClusterName('ha-large'); setClusterVersion('v1.32.0');
    } else {
      presetNodes = [];
    }
    setNodes(presetNodes);
  };

  const addNode = () => setNodes([...nodes, { name: `node-${nodes.length+1}`, ip: '192.168.1.'+(100+nodes.length), role: 'worker' }]);
  const removeNode = (idx: number) => setNodes(nodes.filter((_,i) => i !== idx));
  const updateNode = (idx: number, field: keyof NodeItem, value: string) => {
    const updated = [...nodes]; updated[idx] = {...updated[idx], [field]: value}; setNodes(updated);
  };

  const openCreate = () => {
    setEditMode(false); setWizardStep(0); setNodes([]); setSelectedPreset(null);
    setClusterName(''); setClusterVersion('v1.28.0');
    form.resetFields(); setWizardOpen(true);
  };

  const handleNext = () => {
    if (wizardStep === 0) {
      if (!clusterName.trim()) { message.error('请输入集群名称'); return; }
      setWizardStep(1);
    } else {
      setWizardStep(wizardStep + 1);
    }
  };

  const handleCreate = async () => {
    const name = clusterName.trim();
    const version = clusterVersion || 'v1.28.0';

    if (!name) { message.error('请输入集群名称'); setWizardStep(0); return; }
    if (nodes.length === 0) { message.error('请至少添加一个节点'); return; }

    const cfg: Record<string,unknown> = {
      cluster: { name, version },
      nodes: nodes.map(n => ({ name: n.name, ip: n.ip, role: n.role })),
      controlPlane: { apiServer: { replicas:1, port:6443, haMode:'active-standby' }, controllerManager: { replicas:1, haMode:'leader-election' }, scheduler: { replicas:1, haMode:'leader-election' }, etcd: { replicas:1, haMode:'active-standby', ports:{client:2379,peer:2380} } },
      storage: { backend:'memory' },
      timing: { heartbeatInterval:30, reconcileInterval:10, scheduleInterval:5, monitorInterval:30, leaderCheckInterval:5, leaderElectionInterval:15 }
    };
    try { await createCluster(cfg); message.success('集群创建成功'); setWizardOpen(false); load(); }
    catch { message.error('创建失败'); }
  };

  const handleDelete = async (name: string) => { try { await deleteCluster(name); message.success('已删除'); load(); } catch { message.error('删除失败'); } };

  const renderStep = () => {
    if (wizardStep === 0) return (
      <div>
        <Typography.Title level={5}>选择预设模板</Typography.Title>
        <Row gutter={12} style={{ marginBottom: 24 }}>
          {[
            {type:'single' as const,title:'单节点集群',desc:'1 CP + 1 Worker',icon:<ClusterOutlined />},
            {type:'ha3' as const,title:'高可用集群 (HA-3)',desc:'3 CP + 2 Worker',icon:<ThunderboltOutlined />},
            {type:'ha5' as const,title:'大规模集群 (HA-5)',desc:'3 CP + 5 Worker',icon:<ClusterOutlined />},
            {type:'custom' as const,title:'自定义',desc:'完全自定义节点配置',icon:<BuildOutlined />},
          ].map(p => (
            <Col span={6} key={p.type}>
              <Card hoverable size="small" onClick={() => applyPreset(p.type)}
                style={{ textAlign:'center', border: selectedPreset === p.type ? '2px solid #1890ff' : '1px solid #d9d9d9', background: selectedPreset === p.type ? '#e6f7ff' : '#fff', transition: 'all 0.3s' }}>
                <div style={{ fontSize: 24, marginBottom: 6 }}>{p.icon}</div>
                <Typography.Text strong>{p.title}</Typography.Text><br/>
                <Typography.Text type="secondary" style={{ fontSize: 11 }}>{p.desc}</Typography.Text>
              </Card></Col>
          ))}
        </Row>
        <Form.Item label="集群名称" required>
          <Input placeholder="prod-cluster" value={clusterName} onChange={e => setClusterName(e.target.value)} />
        </Form.Item>
        <Form.Item label="K8s 版本">
          <Select value={clusterVersion} onChange={v => setClusterVersion(v)} options={VERSIONS.map(v=>({value:v,label:v}))} />
        </Form.Item>
      </div>
    );
    if (wizardStep === 1) return (
      <div>
        <Space style={{ marginBottom: 12, justifyContent:'space-between', width:'100%' }}>
          <Typography.Title level={5} style={{ margin: 0 }}>节点配置 ({nodes.length} 个)</Typography.Title>
          <Button icon={<PlusOutlined />} onClick={addNode}>添加节点</Button>
        </Space>
        {nodes.map((n, i) => (
          <Row gutter={8} key={i} style={{ marginBottom: 8 }}>
            <Col span={6}><Input size="small" value={n.name} onChange={e=>updateNode(i,'name',e.target.value)} placeholder="名称" /></Col>
            <Col span={6}><Input size="small" value={n.ip} onChange={e=>updateNode(i,'ip',e.target.value)} placeholder="IP" /></Col>
            <Col span={6}>
              <Select size="small" value={n.role} onChange={v=>updateNode(i,'role',v)} style={{width:'100%'}} options={[{value:'control-plane',label:'Control-Plane'},{value:'worker',label:'Worker'}]} />
            </Col>
            <Col span={6}><Button size="small" danger icon={<MinusCircleOutlined />} onClick={()=>removeNode(i)} /></Col>
          </Row>
        ))}
        {nodes.length === 0 && <Typography.Text type="secondary">请点击"添加节点"或先选择预设模板</Typography.Text>}
      </div>
    );
    return (
      <div>
        <Typography.Title level={5}><CheckCircleOutlined /> 确认创建</Typography.Title>
        <Card size="small"><Typography.Text strong>名称: </Typography.Text>{clusterName}</Card>
        <Card size="small"><Typography.Text strong>版本: </Typography.Text><Tag>{clusterVersion}</Tag></Card>
        <Card size="small" title={`节点 (${nodes.length})`}>{nodes.map((n,i) => <Tag key={i}>{n.name} ({n.ip}) [{n.role}]</Tag>)}</Card>
      </div>
    );
  };

  if (loading) return <Spin size="large" style={{display:'block',margin:'100px auto'}} />;

  return (
    <div>
      <Space style={{ marginBottom: 16, justifyContent: 'space-between', width: '100%' }}>
        <Typography.Title level={3} style={{ margin: 0 }}>集群管理</Typography.Title>
        <Button type="primary" size="large" icon={<PlusOutlined />} onClick={openCreate}>一键创建集群</Button>
      </Space>
      <Row gutter={[16, 16]}>
        {clusters.map((c) => (
          <Col key={c.name} xs={24} sm={12} lg={8}>
            <Card actions={[
              <EyeOutlined key="view" onClick={() => { setCurrentCluster(c.name); navigate(`/clusters/${c.name}`); }} />,
              <EditOutlined key="edit" onClick={() => { setCurrentCluster(c.name); setEditMode(true); setWizardStep(0); setClusterName(c.name); setClusterVersion(c.version); setNodes([]); form.setFieldsValue({name:c.name,version:c.version}); setWizardOpen(true); }} />,
              <Popconfirm key="del" title="确定删除此集群？不可恢复" onConfirm={() => handleDelete(c.name)} okText="确认删除" cancelText="取消" okButtonProps={{ danger: true }}>
                <DeleteOutlined style={{ color: 'red' }} />
              </Popconfirm>
            ]}>
              <Card.Meta
                avatar={c.started ? <CheckCircleOutlined style={{ color: '#52c41a', fontSize: 24 }} /> : <SettingOutlined style={{ color: '#faad14', fontSize: 24 }} />}
                title={<Space>{c.name} <Tag color="blue">{c.version}</Tag></Space>}
                description={<div><Tag color={c.started ? 'green' : 'red'}>{c.started ? '运行中' : '已停止'}</Tag><br/>节点: {c.nodes} | 资源: {c.storeKeys} 个</div>} />
            </Card>
          </Col>
        ))}
        {clusters.length === 0 && <Col span={24}><Card><Typography.Text type="secondary">暂无集群，点击"一键创建集群"快速开始</Typography.Text></Card></Col>}
      </Row>

      <Modal title={editMode ? '编辑集群' : '创建集群'} open={wizardOpen} width={800}
        footer={[
          wizardStep > 0 && <Button key="prev" onClick={() => setWizardStep(wizardStep - 1)}>上一步</Button>,
          wizardStep < 2 && <Button key="next" type="primary" onClick={handleNext}>下一步</Button>,
          wizardStep === 2 && <Button key="create" type="primary" onClick={handleCreate}>创建集群</Button>,
          <Button key="cancel" onClick={() => setWizardOpen(false)}>取消</Button>,
        ]}
        onCancel={() => setWizardOpen(false)}>
        <Steps current={wizardStep} size="small" style={{ marginBottom: 24 }}
          items={[{title:'基本信息',icon:<SettingOutlined />},{title:'节点配置',icon:<ClusterOutlined />},{title:'确认',icon:<CheckCircleOutlined />}]} />
        {renderStep()}
      </Modal>
    </div>
  );
};

export default ClusterList;
