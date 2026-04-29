import React, { useEffect, useState } from 'react';
import { Row, Col, Select, Button, Input, Space, Typography, Tag, Card } from 'antd';
import { SendOutlined, HistoryOutlined, ClearOutlined } from '@ant-design/icons';
import { listClusters } from '../api/clusters';
import { rawRequest } from '../api/resources';
import { setCurrentCluster, getCurrentCluster } from '../api/client';
import YamlEditor from '../components/YamlEditor';

interface HistoryItem { id: string; timestamp: number; method: string; url: string; status: number; time: number; }

const ApiExplorer: React.FC = () => {
  const [clusters, setClusters] = useState<string[]>([]);
  const [cluster, setCluster] = useState(getCurrentCluster());
  const [method, setMethod] = useState<'GET'|'POST'|'PUT'|'DELETE'|'PATCH'>('GET');
  const [url, setUrl] = useState('/api/v1/nodes');
  const [body, setBody] = useState('');
  const [response, setResponse] = useState<{status: number; body: unknown; time: number} | null>(null);
  const [sending, setSending] = useState(false);
  const [history, setHistory] = useState<HistoryItem[]>(JSON.parse(localStorage.getItem('api-history') || '[]'));
  useEffect(() => { (async () => { try { setClusters((await listClusters()).map(c => c.name)); } catch {} })(); }, []);

  const send = async () => {
    if (!url) return;
    setSending(true);
    const start = Date.now();
    try {
      setCurrentCluster(cluster);
      const res = await rawRequest(method, url, body || undefined);
      const elapsed = Date.now() - start;
      setResponse({ status: res.status, body: res.data, time: elapsed });
      const h = [{ id: Date.now().toString(), timestamp: Date.now(), method, url, status: res.status, time: elapsed }, ...history].slice(0, 50);
      setHistory(h);
      localStorage.setItem('api-history', JSON.stringify(h));
    } catch (e: unknown) {
      const err = e as { response?: { status: number; data: unknown } };
      setResponse({ status: err?.response?.status || 0, body: err?.response?.data || String(e), time: Date.now() - start });
    }
    setSending(false);
  };

  const methodColors: Record<string, string> = { GET: 'green', POST: 'blue', PUT: 'orange', DELETE: 'red', PATCH: 'purple' };

  return (
    <div>
      <Typography.Title level={3}>API Explorer</Typography.Title>
      <Row gutter={16}>
        <Col span={16}>
          <Card title="Request" size="small">
            <Space style={{ width: '100%', marginBottom: 12 }}>
              <Select value={cluster} onChange={v => setCluster(v)} style={{ width: 140 }} placeholder="Cluster" options={clusters.map(c => ({ value: c, label: c }))} />
              <Select value={method} onChange={setMethod} style={{ width: 100 }}
                options={(['GET','POST','PUT','DELETE','PATCH'] as const).map(m => ({ value: m, label: m }))} />
              <Input value={url} onChange={e => setUrl(e.target.value)} style={{ flex: 1 }} placeholder="/api/v1/nodes" />
              <Button type="primary" icon={<SendOutlined />} loading={sending} onClick={send}>Send</Button>
            </Space>
            {method !== 'GET' && <YamlEditor value={body} onChange={setBody} height={200} />}
          </Card>
          {response && (
            <Card title="Response" size="small" style={{ marginTop: 16 }}
              extra={<Space><Tag color={response.status < 400 ? 'green' : 'red'}>{response.status}</Tag><Typography.Text type="secondary">{response.time}ms</Typography.Text></Space>}>
              <YamlEditor value={typeof response.body === 'string' ? response.body : JSON.stringify(response.body, null, 2)} onChange={() => {}} height={300} />
            </Card>
          )}
        </Col>
        <Col span={8}>
          <Card title={<Space><HistoryOutlined /> History</Space>} size="small"
            extra={<Button size="small" icon={<ClearOutlined />} onClick={() => { setHistory([]); localStorage.removeItem('api-history'); }}>Clear</Button>}>
            {history.map(h => (
              <div key={h.id} style={{ padding: '4px 0', cursor: 'pointer', borderBottom: '1px solid #f0f0f0' }}
                onClick={() => { setMethod(h.method as 'GET'|'POST'|'PUT'|'DELETE'|'PATCH'); setUrl(h.url); }}>
                <Space><Tag color={methodColors[h.method]}>{h.method}</Tag><Typography.Text code style={{ fontSize: 12 }}>{h.url}</Typography.Text>
                  <Tag color={h.status < 400 ? 'green' : 'red'}>{h.status}</Tag><Typography.Text type="secondary" style={{ fontSize: 11 }}>{h.time}ms</Typography.Text></Space>
              </div>
            ))}
            {history.length === 0 && <Typography.Text type="secondary">No history yet</Typography.Text>}
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default ApiExplorer;
