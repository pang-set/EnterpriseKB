import { lazy, Suspense } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { Spin } from 'antd';
import BasicLayout from '@/layouts/BasicLayout';
import RequireAuth from '@/components/RequireAuth';

const Login = lazy(() => import('@/pages/login'));
const Dashboard = lazy(() => import('@/pages/dashboard'));
const Workspace = lazy(() => import('@/pages/knowledge/workspace'));
const Document = lazy(() => import('@/pages/knowledge/document'));
const Search = lazy(() => import('@/pages/knowledge/search'));
const Chat = lazy(() => import('@/pages/ai/chat'));
const UserPage = lazy(() => import('@/pages/system/user'));
const RolePage = lazy(() => import('@/pages/system/role'));
const DeptPage = lazy(() => import('@/pages/system/dept'));
const MenuPage = lazy(() => import('@/pages/system/menu'));
const LogPage = lazy(() => import('@/pages/system/log'));

const fallback = (
  <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '60vh' }}>
    <Spin size="large" />
  </div>
);

function Lazy({ children }: { children: React.ReactNode }) {
  return <Suspense fallback={fallback}>{children}</Suspense>;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      <Route
        path="/"
        element={
          <RequireAuth>
            <BasicLayout />
          </RequireAuth>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<Lazy><Dashboard /></Lazy>} />

        <Route path="knowledge" element={<Navigate to="/knowledge/workspace" replace />} />
        <Route
          path="knowledge/workspace"
          element={
            <RequireAuth perm="kb:workspace:list">
              <Lazy><Workspace /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="knowledge/document"
          element={
            <RequireAuth perm="kb:document:list">
              <Lazy><Document /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="knowledge/search"
          element={
            <RequireAuth perm="kb:search:list">
              <Lazy><Search /></Lazy>
            </RequireAuth>
          }
        />

        <Route path="ai" element={<Navigate to="/ai/chat" replace />} />
        <Route
          path="ai/chat"
          element={
            <RequireAuth perm="ai:chat:list">
              <Lazy><Chat /></Lazy>
            </RequireAuth>
          }
        />

        <Route path="system" element={<Navigate to="/system/user" replace />} />
        <Route
          path="system/user"
          element={
            <RequireAuth perm="system:user:list">
              <Lazy><UserPage /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="system/role"
          element={
            <RequireAuth perm="system:role:list">
              <Lazy><RolePage /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="system/dept"
          element={
            <RequireAuth perm="system:dept:list">
              <Lazy><DeptPage /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="system/menu"
          element={
            <RequireAuth perm="system:menu:list">
              <Lazy><MenuPage /></Lazy>
            </RequireAuth>
          }
        />
        <Route
          path="system/log"
          element={
            <RequireAuth perm="system:log:list">
              <Lazy><LogPage /></Lazy>
            </RequireAuth>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
