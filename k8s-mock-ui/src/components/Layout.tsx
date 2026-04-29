import React, { useState } from 'react';
import { Layout as AntLayout, Menu, theme, Typography, Button, Dropdown } from 'antd';
import { DashboardOutlined, ClusterOutlined, SettingOutlined, CodeOutlined, DatabaseOutlined, GlobalOutlined } from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

const { Sider, Header, Content } = AntLayout;

const AppLayout: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [collapsed, setCollapsed] = useState(false);
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const { token } = theme.useToken();

  const menuItems = [
    { key: '/', icon: <DashboardOutlined />, label: t('menu.dashboard') },
    { key: '/clusters', icon: <ClusterOutlined />, label: t('menu.clusters') },
    { key: '/resources', icon: <DatabaseOutlined />, label: t('menu.resources') },
    { key: '/api-explorer', icon: <CodeOutlined />, label: t('menu.apiExplorer') },
    { key: '/settings', icon: <SettingOutlined />, label: t('menu.settings') },
  ];

  const switchLang = (lang: string) => {
    i18n.changeLanguage(lang);
    localStorage.setItem('i18nextLng', lang);
  };

  return (
    <AntLayout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={setCollapsed} theme="dark">
        <div style={{ height: 48, margin: 16, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <Typography.Text strong style={{ color: token.colorWhite, fontSize: collapsed ? 14 : 16 }}>
            {collapsed ? 'K8s' : 'K8s Mock'}
          </Typography.Text>
        </div>
        <Menu theme="dark" mode="inline" selectedKeys={[location.pathname === '/clusters/' ? '/clusters' : location.pathname.startsWith('/clusters/') ? '/clusters' : location.pathname]}
          items={menuItems} onClick={({ key }) => navigate(key)} />
      </Sider>
      <AntLayout>
        <Header style={{ background: token.colorBgContainer, padding: '0 24px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', borderBottom: `1px solid ${token.colorBorderSecondary}` }}>
          <Typography.Title level={4} style={{ margin: 0 }}>{t('title')}</Typography.Title>
          <Dropdown menu={{
            items: [
              { key: 'zh', label: '中文', onClick: () => switchLang('zh') },
              { key: 'en', label: 'English', onClick: () => switchLang('en') },
            ]
          }}>
            <Button icon={<GlobalOutlined />} type="text">{i18n.language === 'zh' ? '中文' : 'EN'}</Button>
          </Dropdown>
        </Header>
        <Content style={{ margin: 16, padding: 24, background: token.colorBgContainer, borderRadius: 8, overflow: 'auto' }}>
          {children}
        </Content>
      </AntLayout>
    </AntLayout>
  );
};

export default AppLayout;
