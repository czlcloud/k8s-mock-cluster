import React, { useState } from 'react';
import { Card, Button, Select, Typography, Space, message, Tag } from 'antd';
import { getCurrentCluster, setCurrentCluster } from '../api/client';
import { listClusters } from '../api/clusters';
import { useTranslation } from 'react-i18next';

const Settings: React.FC = () => {
  const { t } = useTranslation();
  const [cluster, setCluster] = useState(getCurrentCluster());
  const [clusters, setClusters] = useState<string[]>([]);

  React.useEffect(() => {
    (async () => { try { const c = await listClusters(); setClusters(c.map(x => x.name)); } catch {} })();
  }, []);

  const handleSaveCluster = () => {
    setCurrentCluster(cluster);
    message.success(t('settings.saved'));
  };

  return (
    <div>
      <Typography.Title level={3}>{t('settings.title')}</Typography.Title>

      <Card title={t('settings.defaultCluster')} style={{ marginBottom: 16 }}>
        <Space>
          <Select value={cluster || undefined} onChange={v => setCluster(v)} style={{ width: 240 }}
            placeholder={t('settings.selectDefault')}
            options={clusters.map(c => ({ value: c, label: c }))} />
          <Button type="primary" onClick={handleSaveCluster}>{t('settings.save')}</Button>
        </Space>
        <Typography.Text type="secondary" style={{ display: 'block', marginTop: 8 }}>
          {t('settings.defaultClusterDesc')}
        </Typography.Text>
      </Card>

      <Card title={t('settings.systemInfo')}>
        <Space direction="vertical">
          <div><Typography.Text strong>{t('settings.defaultCluster')}: </Typography.Text><Tag color="blue">{getCurrentCluster() || t('settings.none')}</Tag></div>
          <div><Typography.Text strong>{t('settings.version')}: </Typography.Text><Tag>1.0.0</Tag></div>
        </Space>
      </Card>
    </div>
  );
};

export default Settings;
