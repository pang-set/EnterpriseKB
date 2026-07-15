import React from 'react';
import {
  DashboardOutlined,
  BookOutlined,
  AppstoreOutlined,
  FileTextOutlined,
  SearchOutlined,
  RobotOutlined,
  MessageOutlined,
  SettingOutlined,
  UserOutlined,
  TeamOutlined,
  ApartmentOutlined,
  MenuOutlined,
  ProfileOutlined,
} from '@ant-design/icons';

export interface MenuRoute {
  path: string;
  name: string;
  icon?: React.ReactNode;
  perm?: string;
  hideInMenu?: boolean;
  routes?: MenuRoute[];
}

export const menuRoutes: MenuRoute[] = [
  { path: '/dashboard', name: '工作台', icon: <DashboardOutlined /> },
  {
    path: '/knowledge',
    name: '知识库',
    icon: <BookOutlined />,
    routes: [
      { path: '/knowledge/workspace', name: '知识空间', icon: <AppstoreOutlined />, perm: 'kb:workspace:list' },
      { path: '/knowledge/document', name: '文档管理', icon: <FileTextOutlined />, perm: 'kb:document:list' },
      { path: '/knowledge/search', name: '全文检索', icon: <SearchOutlined />, perm: 'kb:search:list' },
    ],
  },
  {
    path: '/ai',
    name: 'AI 助手',
    icon: <RobotOutlined />,
    routes: [
      { path: '/ai/chat', name: '智能问答', icon: <MessageOutlined />, perm: 'ai:chat:list' },
    ],
  },
  {
    path: '/system',
    name: '系统管理',
    icon: <SettingOutlined />,
    routes: [
      { path: '/system/user', name: '用户管理', icon: <UserOutlined />, perm: 'system:user:list' },
      { path: '/system/role', name: '角色管理', icon: <TeamOutlined />, perm: 'system:role:list' },
      { path: '/system/dept', name: '部门管理', icon: <ApartmentOutlined />, perm: 'system:dept:list' },
      { path: '/system/menu', name: '菜单管理', icon: <MenuOutlined />, perm: 'system:menu:list' },
      { path: '/system/log', name: '日志管理', icon: <ProfileOutlined />, perm: 'system:log:list' },
    ],
  },
];
