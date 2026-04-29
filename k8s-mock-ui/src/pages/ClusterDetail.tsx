import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Tag, Table, Typography, Spin, Row, Col, Statistic, Button, Space } from 'antd';
import { ArrowLeftOutlined, NodeIndexOutlined } from '@ant-design/icons';
import { getClusterStats } from '../api/clusters';
import { listResources } from '../api/resources';
import type { ClusterStats, K8sResource } from '../types';
import { setCurrentCluster } from '../api/client';
import { RESOURCE_TYPES } from '../types';
import RelationshipGraph from '../components/RelationshipGraph';

const ClusterDetail: React.FC = () => {
  const { name } = useParams<{ name: string }>();
  const [stats, setStats] = useState<ClusterStats | null>(null);
  const [loading, setLoading] = useState(true);
  const [pods, setPods] = useState<K8sResource[]>([]);
  const [deployments, setDeployments] = useState<K8sResource[]>([]);
  const [services, setServices] = useState<K8sResource[]>([]);
  const [nodes, setNodes] = useState<K8sResource[]>([]);
  const navigate = useNavigate();

  useEffect(() => {
    if (!name) return;
    setCurrentCluster(name);
    (async () => {
      try {
        setStats(await getClusterStats(name));
        const [p, d, s, n] = await Promise.all([
          listResources('pods', ''), listResources('deployments', ''), listResources('services', ''), listResources('nodes', ''),
        ]);
        setPods(p.items || []); setDeployments(d.items || []); setServices(s.items || []); setNodes(n.items || []);
      } catch {}
      setLoading(false);
    })();
  }, [name]);

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />;
  if (!stats) return <Typography.Text type="danger">集群未找到</Typography.Text>;

  const handleNodeClick = (kind: string, _rname: string) => {
    const kindPluralMap: Record<string, string> = { Service: 'services', Deployment: 'deployments', Pod: 'pods', Node: 'nodes' };
    const kindMap: Record<string, string> = { services: 'services', deployments: 'deployments', pods: 'pods', nodes: 'nodes' };
    navigate(`/resources?cluster=${name}&kind=${kindMap[kind] || kindPluralMap[kind] || ''}`);
  };

  return (
    <div>
      <Space style={{ marginBottom: 16 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate('/clusters')}>返回</Button>
        <Typography.Title level={3} style={{ margin: 0 }}>集群: {name}</Typography.Title>
        <Tag color={stats.started ? 'green' : 'red'}>{stats.started ? '运行中' : '已停止'}</Tag>
        <Tag color="blue">{stats.version}</Tag>
      </Space>

      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={4}><Card><Statistic title="节点" value={stats.nodes} prefix={<NodeIndexOutlined />} /></Card></Col>
        <Col span={4}><Card><Statistic title="Pod" value={stats.pods} /></Card></Col>
        <Col span={4}><Card><Statistic title="Deployment" value={stats.deployments} /></Card></Col>
        <Col span={4}><Card><Statistic title="Service" value={stats.services} /></Card></Col>
        <Col span={4}><Card><Statistic title="ConfigMap" value={stats.configmaps} /></Card></Col>
        <Col span={4}><Card><Statistic title="总计" value={stats.total} /></Card></Col>
      </Row>

      <RelationshipGraph pods={pods} deployments={deployments} services={services} nodes={nodes} onNodeClick={handleNodeClick} />

      <Card title="资源列表" style={{ marginTop: 16 }}>
        <Table size="small" pagination={false} dataSource={RESOURCE_TYPES} rowKey="kind"
          onRow={(r) => ({ onClick: () => navigate(`/resources?cluster=${name}&kind=${r.kind}`), style: { cursor: 'pointer' } })}
          columns={[
            { title: 'API 组', dataIndex: 'group', width: 150, render: (v: string) => <Tag>{v}</Tag> },
            { title: '类型', dataIndex: 'kind', render: (v: string) => <Typography.Text code>{v}</Typography.Text> },
            { title: '作用域', key: 'ns', render: (_: unknown, r: { namespaced: boolean; kind: string }) => r.namespaced ? '命名空间级' : '集群级' },
          ]} />
      </Card>
    </div>
  );
};

export default ClusterDetail;
