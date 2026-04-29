import React, { useMemo } from 'react';
import { Card, Space, Empty } from 'antd';
import { ClusterOutlined, CloudServerOutlined, ContainerOutlined, DeploymentUnitOutlined, ApiOutlined } from '@ant-design/icons';
import type { K8sResource } from '../types';

interface GraphNode {
  id: string; label: string; kind: string; icon: React.ReactNode; x: number; y: number;
  metadata?: object; color: string;
}

interface Props {
  pods: K8sResource[]; deployments: K8sResource[]; services: K8sResource[]; nodes: K8sResource[];
  onNodeClick?: (kind: string, name: string) => void;
}

const BOX_W = 140, BOX_H = 50, GAP_X = 180, GAP_Y = 100;

const RelationshipGraph: React.FC<Props> = ({ pods=[], deployments=[], services=[], nodes=[], onNodeClick }) => {
  const graph = useMemo(() => {
    const items: GraphNode[] = [];
    let y = 40;

    const addRow = (kind: string, _label: string, icon: React.ReactNode, color: string, resources: K8sResource[]) => {
      const row = resources.map((r, i) => {
        const name = r.metadata?.name || '';
        return {
          id: `${kind}-${name}`, label: name, kind, icon,
          x: 40 + i * GAP_X, y, metadata: r.metadata as unknown as object, color
        };
      });
      if (row.length > 0) { items.push(...row); y += GAP_Y; }
      else { y += 40; }
    };

    if (services.length > 0) addRow('Service', 'Services', <ApiOutlined />, '#1890ff', services);
    if (deployments.length > 0) addRow('Deployment', 'Deployments', <DeploymentUnitOutlined />, '#722ed1', deployments);
    if (pods.length > 0) addRow('Pod', 'Pods', <ContainerOutlined />, '#52c41a', pods);
    if (nodes.length > 0) addRow('Node', 'Nodes', <CloudServerOutlined />, '#fa8c16', nodes);

    return items;
  }, [pods, deployments, services, nodes]);

  const allEmpty = pods.length === 0 && deployments.length === 0 && services.length === 0 && nodes.length === 0;
  const svgH = Math.max(200, graph.length > 0 ? graph[graph.length-1].y + 80 : 200);

  return (
    <Card title={<Space><ClusterOutlined /> 资源关系图</Space>} size="small" style={{ marginTop: 16 }}>
      {allEmpty ? <Empty description="暂无资源，创建资源后显示关系图" /> : (
        <div style={{ overflowX: 'auto' }}>
          <svg width="100%" height={svgH} style={{ minWidth: graph.length * 40 + 100 }}>
            {/* Connection lines */}
            {graph.map((gn, i) => {
              const parentKind = gn.kind === 'Pod' ? 'Deployment' : gn.kind === 'Deployment' ? 'Service' : null;
              if (!parentKind) return null;
              const parents = graph.filter(g => g.kind === parentKind);
              if (parents.length === 0) return null;
              const px = parents[0].x + BOX_W / 2;
              const py = parents[0].y + BOX_H;
              return <line key={`line-${i}`} x1={px} y1={py} x2={gn.x + BOX_W/2} y2={gn.y}
                stroke="#d9d9d9" strokeWidth={2} strokeDasharray="4,4" />;
            })}
            {/* Nodes */}
            {graph.map((gn) => (
              <g key={gn.id} onClick={() => onNodeClick?.(gn.kind, gn.label)} style={{ cursor: 'pointer' }}>
                <rect x={gn.x} y={gn.y} width={BOX_W} height={BOX_H} rx={8} fill={gn.color+'15'} stroke={gn.color} strokeWidth={1.5} />
                <text x={gn.x + 35} y={gn.y + 22} fontSize={12} fill={gn.color} fontWeight="bold">
                  {gn.kind.length > 8 ? gn.kind.slice(0,8)+'..' : gn.kind}
                </text>
                <text x={gn.x + 35} y={gn.y + 40} fontSize={11} fill="#666" textAnchor="start">
                  {gn.label.length > 14 ? gn.label.slice(0,14)+'..' : gn.label}
                </text>
                <foreignObject x={gn.x + 8} y={gn.y + 12} width={20} height={20}>
                  <div style={{ fontSize: 14 }}>{gn.icon}</div>
                </foreignObject>
              </g>
            ))}
          </svg>
        </div>
      )}
    </Card>
  );
};

export default RelationshipGraph;
