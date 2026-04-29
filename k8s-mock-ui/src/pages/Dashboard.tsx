import React, { useEffect, useState } from 'react';
import { Row, Col, Card, Statistic, Table, Typography, Tag, Button, Spin } from 'antd';
import { ClusterOutlined, NodeIndexOutlined, DatabaseOutlined, ApiOutlined, PlusOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { listClusters, getClusterStats } from '../api/clusters';
import type { ClusterInfo, ClusterStats } from '../types';
import { setCurrentCluster } from '../api/client';

const Dashboard: React.FC = () => {
  const { t } = useTranslation();
  const [clusters, setClusters] = useState<ClusterInfo[]>([]);
  const [stats, setStats] = useState<Record<string, ClusterStats>>({});
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    (async () => {
      try {
        const list = await listClusters();
        setClusters(list);
        const st: Record<string, ClusterStats> = {};
        for (const c of list) { try { st[c.name] = await getClusterStats(c.name); } catch {} }
        setStats(st);
        if (list.length > 0) setCurrentCluster(list[0].name);
      } catch {}
      setLoading(false);
    })();
  }, []);

  if (loading) return <Spin size="large" style={{ display: 'block', margin: '100px auto' }} />;

  const totalNodes = Object.values(stats).reduce((s, c) => s + c.nodes, 0);
  const totalPods = Object.values(stats).reduce((s, c) => s + c.pods, 0);
  const totalObjects = Object.values(stats).reduce((s, c) => s + c.total, 0);

  return (
    <div>
      <Typography.Title level={3}>{t('dashboard.title')}</Typography.Title>
      <Row gutter={16} style={{ marginBottom: 24 }}>
        <Col span={6}><Card><Statistic title={t('dashboard.clusters')} value={clusters.length} prefix={<ClusterOutlined />} /></Card></Col>
        <Col span={6}><Card><Statistic title={t('dashboard.nodes')} value={totalNodes} prefix={<NodeIndexOutlined />} /></Card></Col>
        <Col span={6}><Card><Statistic title={t('dashboard.pods')} value={totalPods} prefix={<DatabaseOutlined />} /></Card></Col>
        <Col span={6}><Card><Statistic title={t('dashboard.objects')} value={totalObjects} prefix={<ApiOutlined />} /></Card></Col>
      </Row>

      <Card title={t('cluster.title')} extra={<Button type="primary" icon={<PlusOutlined />} onClick={() => navigate('/clusters')}>{t('dashboard.manage')}</Button>}>
        <Table dataSource={clusters} rowKey="name" pagination={false} size="small"
          onRow={(r) => ({ onClick: () => { setCurrentCluster(r.name); navigate(`/clusters/${r.name}`); }, style: { cursor: 'pointer' } })}
          columns={[
            { title: t('cluster.name'), dataIndex: 'name', render: (v: string) => <Typography.Text strong>{v}</Typography.Text> },
            { title: t('cluster.version'), dataIndex: 'version', render: (v: string) => <Tag color="blue">{v}</Tag> },
            { title: t('common.status'), dataIndex: 'started', render: (v: boolean) => <Tag color={v ? 'green' : 'red'}>{v ? t('cluster.running') : t('cluster.stopped')}</Tag> },
            { title: t('cluster.nodes'), key: 'nodes', render: (_: unknown, r: ClusterInfo) => stats[r.name]?.nodes ?? '-' },
            { title: t('cluster.objects'), key: 'objects', render: (_: unknown, r: ClusterInfo) => stats[r.name]?.total ?? '-' },
          ]} />
      </Card>

      <Row gutter={16} style={{ marginTop: 24 }}>
        <Col span={8}><Card hoverable onClick={() => navigate('/resources')}><Typography.Title level={5}>{t('dashboard.resourceBrowser')}</Typography.Title><Typography.Text type="secondary">{t('dashboard.resourceDesc')}</Typography.Text></Card></Col>
        <Col span={8}><Card hoverable onClick={() => navigate('/api-explorer')}><Typography.Title level={5}>{t('dashboard.apiExplorer')}</Typography.Title><Typography.Text type="secondary">{t('dashboard.apiDesc')}</Typography.Text></Card></Col>
        <Col span={8}><Card hoverable onClick={() => navigate('/clusters')}><Typography.Title level={5}>{t('dashboard.clusterMgmt')}</Typography.Title><Typography.Text type="secondary">{t('dashboard.clusterMgmtDesc')}</Typography.Text></Card></Col>
      </Row>
    </div>
  );
};

export default Dashboard;
