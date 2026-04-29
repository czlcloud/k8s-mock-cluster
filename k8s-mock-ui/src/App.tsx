import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ConfigProvider } from 'antd';
import AppLayout from './components/Layout';
import Dashboard from './pages/Dashboard';
import ClusterList from './pages/ClusterList';
import ClusterDetail from './pages/ClusterDetail';
import ResourceManagement from './pages/ResourceManagement';
import ApiExplorer from './pages/ApiExplorer';
import Settings from './pages/Settings';

function App() {
  return (
    <ConfigProvider>
      <BrowserRouter>
        <AppLayout>
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/clusters" element={<ClusterList />} />
            <Route path="/clusters/:name" element={<ClusterDetail />} />
            <Route path="/resources" element={<ResourceManagement />} />
            <Route path="/api-explorer" element={<ApiExplorer />} />
            <Route path="/settings" element={<Settings />} />
          </Routes>
        </AppLayout>
      </BrowserRouter>
    </ConfigProvider>
  );
}

export default App;
