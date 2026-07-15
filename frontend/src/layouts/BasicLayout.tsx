import { useEffect, useMemo, useState, useCallback } from 'react';
import { Outlet, useLocation, useNavigate, Link } from 'react-router-dom';
import { ProLayout, type MenuDataItem } from '@ant-design/pro-components';
import { Dropdown, Space, Badge, Popover, List, Typography, message, Button, Divider, Input, Tooltip } from 'antd';
import {
  BellOutlined,
  LogoutOutlined,
  ReloadOutlined,
  CheckCircleOutlined,
  InfoCircleOutlined,
  BookOutlined,
  RobotOutlined,
  SettingOutlined,
  SearchOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  HomeOutlined,
  UserOutlined,
  GlobalOutlined,
} from '@ant-design/icons';
import { useUser } from '@/store/user';
import { menuRoutes, type MenuRoute } from '@/constants/menu';
import { filterMenuByPerm } from '@/components/RequireAuth';
import { getNotices, readNotice } from '@/services/kb';
import { searchDocuments } from '@/services/kb';
import type { Notice } from '@/types';
import { logout as doLogout } from '@/services/auth';

const { Text, Title } = Typography;

const GREETINGS = [
  { emoji: '🌅', text: '早上好' },
  { emoji: '☀️', text: '上午好' },
  { emoji: '🌤️', text: '下午好' },
  { emoji: '🌙', text: '晚上好' },
];

function getGreeting(): { emoji: string; text: string } {
  const h = new Date().getHours();
  if (h < 9) return GREETINGS[0];
  if (h < 12) return GREETINGS[1];
  if (h < 18) return GREETINGS[2];
  return GREETINGS[3];
}

export default function BasicLayout() {
  const location = useLocation();
  const navigate = useNavigate();
  const { user, logout } = useUser();
  const [notices, setNotices] = useState<Notice[]>([]);
  const [noticeOpen, setNoticeOpen] = useState(false);
  const [activeTab, setActiveTab] = useState<'all' | 'unread'>('all');
  const [collapsed, setCollapsed] = useState(false);
  const [searchOpen, setSearchOpen] = useState(false);
  const [searchVal, setSearchVal] = useState('');
  const [searchResults, setSearchResults] = useState<{ title: string; id: number; workspaceId: number }[]>([]);
  const [searching, setSearching] = useState(false);

  const greeting = useMemo(() => getGreeting(), []);

  const loadNotices = async () => {
    try {
      const list = await getNotices();
      setNotices(Array.isArray(list) ? list : []);
    } catch { /* ignore */ }
  };

  useEffect(() => {
    void loadNotices();
    const interval = setInterval(loadNotices, 60000);
    return () => clearInterval(interval);
  }, []);

  // 全局快捷键
  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      if ((e.metaKey || e.ctrlKey) && e.key === 'k') {
        e.preventDefault();
        setSearchOpen(true);
      }
    };
    window.addEventListener('keydown', handler);
    return () => window.removeEventListener('keydown', handler);
  }, []);

  const handleSearch = useCallback(async (val: string) => {
    if (!val.trim()) { setSearchResults([]); return; }
    setSearching(true);
    try {
      const res = await searchDocuments({ keyword: val, pageNum: 1, pageSize: 5 });
      setSearchResults((res.records || []).slice(0, 5));
    } catch {
      setSearchResults([]);
    } finally {
      setSearching(false);
    }
  }, []);

  const unread = (notices || []).filter((n) => !n.isRead).length;

  const filteredNotices = useMemo(() => {
    if (activeTab === 'unread') return (notices || []).filter((n) => !n.isRead);
    return notices || [];
  }, [notices, activeTab]);

  const routes = useMemo<MenuDataItem>(() => {
    const filtered = filterMenuByPerm(menuRoutes, user);
    return { path: '/', routes: filtered } as unknown as MenuDataItem;
  }, [user]);

  const handleLogout = async () => {
    await logout();
    await doLogout().catch(() => {});
    message.success('已退出登录');
    navigate('/login', { replace: true });
  };

  const handleRead = async (id: number) => {
    try {
      await readNotice(id);
      setNotices((prev) => prev.map((n) => (n.id === id ? { ...n, isRead: 1 } : n)));
    } catch { /* ignore */ }
  };

  const handleReadAll = async () => {
    const unreadList = notices.filter((n) => !n.isRead);
    try {
      await Promise.all(unreadList.map((n) => readNotice(n.id)));
      setNotices((prev) => prev.map((n) => ({ ...n, isRead: 1 })));
      message.success('全部标记已读');
    } catch { /* ignore */ }
  };

  const avatarProps = {
    size: 'small' as const,
    title: user?.realName || user?.username || '用户',
    render: (_props: unknown, dom: React.ReactNode) => (
      <Dropdown
        menu={{
          items: [
            {
              key: 'user-info',
              label: (
                <div style={{ padding: '4px 0', minWidth: 160 }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 6 }}>
                    <div style={{
                      width: 36, height: 36, borderRadius: 12,
                      background: 'linear-gradient(135deg, #3b5bdb, #1864ab)',
                      display: 'flex', alignItems: 'center', justifyContent: 'center',
                      color: '#fff', fontSize: 16, fontWeight: 700,
                    }}>
                      {(user?.realName || user?.username || 'U')[0].toUpperCase()}
                    </div>
                    <div>
                      <Text strong style={{ fontSize: 14, display: 'block', lineHeight: 1.3 }}>{user?.realName || user?.username || '用户'}</Text>
                      <Text type="secondary" style={{ fontSize: 11 }}>{user?.username || ''}</Text>
                    </div>
                  </div>
                </div>
              ),
              disabled: true,
            },
            { type: 'divider' as const },
            { key: 'profile', icon: <UserOutlined />, label: '个人中心' },
            { key: 'refresh', icon: <ReloadOutlined />, label: '刷新数据' },
            { type: 'divider' as const },
            { key: 'logout', icon: <LogoutOutlined />, label: '退出登录', danger: true },
          ],
          onClick: ({ key }) => {
            if (key === 'logout') void handleLogout();
            else if (key === 'profile') message.info('个人中心开发中');
            else if (key === 'refresh') { void loadNotices(); message.success('数据已刷新'); }
          },
        }}
      >
        {dom}
      </Dropdown>
    ),
  };

  const noticeContent = (
    <div style={{ width: 400, maxHeight: 480 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
        <Title level={5} style={{ margin: 0, fontSize: 16 }}>通知中心</Title>
        <Space size={4}>
          <Button type="link" size="small" onClick={loadNotices} icon={<ReloadOutlined />}>刷新</Button>
          {unread > 0 && <Button type="link" size="small" onClick={handleReadAll}>全部已读</Button>}
        </Space>
      </div>

      <div style={{ marginBottom: 8 }}>
        <Space size={0}>
          <Button
            type={activeTab === 'all' ? 'primary' : 'text'} size="small"
            onClick={() => setActiveTab('all')}
            style={{ borderRadius: '6px 0 0 6px' }}
          >全部 ({notices.length})</Button>
          <Button
            type={activeTab === 'unread' ? 'primary' : 'text'} size="small"
            onClick={() => setActiveTab('unread')}
            style={{ borderRadius: '0 6px 6px 0' }}
          >未读 {unread > 0 && <Badge count={unread} size="small" style={{ marginLeft: 4 }} />}</Button>
        </Space>
      </div>

      <Divider style={{ margin: '0 0 8px 0' }} />

      <div style={{ maxHeight: 340, overflowY: 'auto' }}>
        {filteredNotices.length === 0 ? (
          <div style={{ textAlign: 'center', color: '#9ca3af', padding: 40 }}>
            <InfoCircleOutlined style={{ fontSize: 40, marginBottom: 10, display: 'block', opacity: 0.4 }} />
            {activeTab === 'unread' ? '没有未读通知' : '暂无通知'}
          </div>
        ) : (
          <List
            dataSource={filteredNotices.slice(0, 30)}
            renderItem={(n) => (
              <div
                style={{
                  cursor: !n.isRead ? 'pointer' : 'default',
                  padding: '10px 14px', marginBottom: 2, borderRadius: 10,
                  background: !n.isRead ? 'rgba(59,91,219,0.02)' : 'transparent',
                  transition: 'background 0.15s',
                  borderLeft: !n.isRead ? '3px solid #3b5bdb' : '3px solid transparent',
                }}
                onClick={() => !n.isRead && handleRead(n.id)}
              >
                <div style={{ display: 'flex', alignItems: 'flex-start', gap: 10 }}>
                  <div style={{
                    width: 30, height: 30, borderRadius: 8,
                    background: !n.isRead ? 'rgba(59,91,219,0.08)' : '#f3f4f6',
                    color: !n.isRead ? '#3b5bdb' : '#9ca3af',
                    display: 'flex', alignItems: 'center', justifyContent: 'center',
                    flexShrink: 0, fontSize: 13,
                  }}>
                    {n.isRead ? <CheckCircleOutlined /> : <BellOutlined />}
                  </div>
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ fontWeight: !n.isRead ? 600 : 400, fontSize: 13, marginBottom: 2 }}>
                      {n.title}
                    </div>
                    <div style={{ fontSize: 12, color: '#6b7280', lineHeight: 1.5, marginBottom: 4 }}>
                      {n.content}
                    </div>
                    <Text type="secondary" style={{ fontSize: 11, color: '#c0c4cc' }}>{n.createdAt}</Text>
                  </div>
                  {!n.isRead && <Badge status="processing" style={{ marginTop: 8 }} />}
                </div>
              </div>
            )}
          />
        )}
      </div>

      <Divider style={{ margin: '8px 0' }} />
      <div style={{ textAlign: 'center' }}>
        <Text type="secondary" style={{ fontSize: 11 }}>仅显示最近 30 条 · 每 60 秒自动刷新</Text>
      </div>
    </div>
  );

  return (
    <ProLayout
      title="EnterpriseKB"
      logo={null}
      layout="mix"
      fixedHeader
      fixSiderbar
      collapsed={collapsed}
      onCollapse={setCollapsed}
      route={routes}
      location={{ pathname: location.pathname }}
      navTheme="light"
      colorPrimary="#3b5bdb"
      contentWidth="Fluid"
      collapsedButtonRender={false}
      avatarProps={avatarProps}
      actionsRender={() => [
        // 折叠按钮
        <Tooltip key="collapse" title={collapsed ? '展开侧栏' : '收起侧栏'}>
          <div
            onClick={() => setCollapsed(!collapsed)}
            style={{
              width: 36, height: 36, borderRadius: 10, cursor: 'pointer',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              transition: 'all 0.2s', color: '#6b7280', fontSize: 17,
            }}
            onMouseEnter={(e) => { e.currentTarget.style.background = 'rgba(59,91,219,0.06)'; e.currentTarget.style.color = '#3b5bdb'; }}
            onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; e.currentTarget.style.color = '#6b7280'; }}
          >
            {collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
          </div>
        </Tooltip>,

        // 全局搜索
        <Popover
          key="search"
          open={searchOpen}
          onOpenChange={(v) => { setSearchOpen(v); setSearchVal(''); setSearchResults([]); }}
          trigger="click"
          placement="bottomRight"
          styles={{ body: { width: 420, padding: 0 } }}
          content={
            <div>
              <div style={{ padding: '12px 16px' }}>
                <Input
                  size="large"
                  prefix={<SearchOutlined style={{ color: '#9ca3af' }} />}
                  suffix={
                    <Text type="secondary" style={{ fontSize: 11, background: '#f3f4f6', padding: '2px 6px', borderRadius: 4 }}>
                      ⌘K
                    </Text>
                  }
                  placeholder="搜索文档、知识空间..."
                  value={searchVal}
                  onChange={(e) => { setSearchVal(e.target.value); handleSearch(e.target.value); }}
                  autoFocus
                  bordered={false}
                  style={{ padding: 0 }}
                />
              </div>
              {searchVal && (
                <>
                  <Divider style={{ margin: 0 }} />
                  <div style={{ maxHeight: 280, overflow: 'auto', padding: '8px' }}>
                    {searching ? (
                      <div style={{ textAlign: 'center', padding: 24, color: '#9ca3af' }}>搜索中...</div>
                    ) : searchResults.length === 0 ? (
                      <div style={{ textAlign: 'center', padding: 24, color: '#9ca3af' }}>
                        <SearchOutlined style={{ fontSize: 24, opacity: 0.3, display: 'block', marginBottom: 8 }} />
                        未找到相关结果
                      </div>
                    ) : (
                      searchResults.map((r) => (
                        <div
                          key={r.id}
                          style={{
                            padding: '10px 12px', borderRadius: 8, cursor: 'pointer',
                            display: 'flex', alignItems: 'center', gap: 10,
                            transition: 'background 0.15s',
                          }}
                          onMouseEnter={(e) => { e.currentTarget.style.background = 'rgba(59,91,219,0.04)'; }}
                          onMouseLeave={(e) => { e.currentTarget.style.background = 'transparent'; }}
                          onClick={() => {
                            setSearchOpen(false);
                            navigate(`/knowledge/document?workspaceId=${r.workspaceId}`);
                          }}
                        >
                          <BookOutlined style={{ color: '#3b5bdb', fontSize: 16 }} />
                          <Text ellipsis style={{ flex: 1 }}>{r.title}</Text>
                          <Text type="secondary" style={{ fontSize: 11 }}>文档</Text>
                        </div>
                      ))
                    )}
                  </div>
                  <Divider style={{ margin: 0 }} />
                  <div style={{ padding: '8px 16px', textAlign: 'center' }}>
                    <Text type="secondary" style={{ fontSize: 11 }}>
                      <SearchOutlined style={{ marginRight: 4 }} />
                      按 <Text keyboard>↑</Text> <Text keyboard>↓</Text> 导航 · <Text keyboard>Enter</Text> 打开 · <Text keyboard>Esc</Text> 关闭
                    </Text>
                  </div>
                </>
              )}
            </div>
          }
        >
          <Tooltip title="全局搜索 (⌘K)">
            <div style={{
              width: 36, height: 36, borderRadius: 10,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              cursor: 'pointer', transition: 'all 0.2s',
              background: searchOpen ? 'rgba(59,91,219,0.08)' : 'transparent',
              color: searchOpen ? '#3b5bdb' : '#6b7280',
            }}>
              <SearchOutlined style={{ fontSize: 18 }} />
            </div>
          </Tooltip>
        </Popover>,

        // 通知
        <Popover
          key="notice"
          content={noticeContent}
          trigger="click"
          open={noticeOpen}
          onOpenChange={(v) => { setNoticeOpen(v); if (v) setActiveTab('all'); }}
          placement="bottomRight"
          styles={{ body: { width: 400 } }}
        >
          <Tooltip title="通知中心">
            <div style={{
              width: 36, height: 36, borderRadius: 10,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              cursor: 'pointer', transition: 'all 0.2s',
              background: noticeOpen ? 'rgba(59,91,219,0.08)' : 'transparent',
            }}>
              <Badge count={unread} size="small" offset={[-2, 2]}>
                <BellOutlined style={{ fontSize: 18, color: noticeOpen ? '#3b5bdb' : '#6b7280' }} />
              </Badge>
            </div>
          </Tooltip>
        </Popover>,

        // 问候语
        <div key="greeting" style={{
          display: 'flex', alignItems: 'center', gap: 6, padding: '0 4px 0 8px',
          fontSize: 13, color: '#4b5563', whiteSpace: 'nowrap',
          borderLeft: '1px solid #edf0f5', marginLeft: 4,
        }}>
          <span>{greeting.emoji}</span>
          <span style={{ fontWeight: 500 }}>{greeting.text}，{user?.realName || user?.username || '用户'}</span>
        </div>,
      ]}
      menuHeaderRender={() => (
        <Link to="/dashboard" style={{ display: 'flex', alignItems: 'center', gap: 10, paddingLeft: 0 }}>
          <div style={{
            width: 36, height: 36, borderRadius: 12,
            background: 'linear-gradient(135deg, #3b5bdb 0%, #2563eb 50%, #1864ab 100%)',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            boxShadow: '0 3px 10px rgba(59,91,219,0.35)',
            flexShrink: 0,
          }}>
            <BookOutlined style={{ color: '#fff', fontSize: 19 }} />
          </div>
          {!collapsed && (
            <div>
              <div style={{ fontWeight: 700, fontSize: 16, color: '#1c2c6b', lineHeight: 1.2, letterSpacing: '-0.3px' }}>
                EnterpriseKB
              </div>
              <div style={{ fontSize: 10, color: '#9ca3af', lineHeight: 1 }}>
                企业智能知识库
              </div>
            </div>
          )}
        </Link>
      )}
      menuItemRender={(item, dom) => (
        <Link to={item.path || '/'} style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', width: '100%' }}>
          <span>{dom}</span>
        </Link>
      )}
      subMenuItemRender={(_item, dom) => dom}
      footerRender={() => (
        <div style={{ textAlign: 'center', padding: '14px 0 8px' }}>
          {!collapsed && (
            <div style={{ display: 'flex', justifyContent: 'center', gap: 14, marginBottom: 8 }}>
              <Tooltip title="帮助文档"><BookOutlined style={{ color: '#c0c4cc', fontSize: 13, cursor: 'pointer' }} /></Tooltip>
              <Tooltip title="AI 助手"><RobotOutlined style={{ color: '#c0c4cc', fontSize: 13, cursor: 'pointer' }} /></Tooltip>
              <Tooltip title="系统设置"><SettingOutlined style={{ color: '#c0c4cc', fontSize: 13, cursor: 'pointer' }} /></Tooltip>
              <Tooltip title="语言"><GlobalOutlined style={{ color: '#c0c4cc', fontSize: 13, cursor: 'pointer' }} /></Tooltip>
            </div>
          )}
          <div style={{ height: 1, background: '#edf0f5', margin: '0 16px 10px', opacity: collapsed ? 1 : 1 }} />
          <Text type="secondary" style={{ fontSize: 10, color: '#c0c4cc' }}>
            {collapsed ? 'EKB' : `©${new Date().getFullYear()} EnterpriseKB`}
          </Text>
        </div>
      )}
      token={{
        colorPrimary: '#3b5bdb',
        sider: {
          colorMenuBackground: '#fff',
          colorTextMenu: '#4b5563',
          colorTextMenuActive: '#3b5bdb',
        },
        header: {
          colorBgHeader: '#fff',
          colorTextMenu: '#4b5563',
        },
        pageContainer: {
          paddingBlockPageContainerContent: 20,
          paddingInlinePageContainerContent: 24,
        },
      }}
    >
      <Outlet />
    </ProLayout>
  );
}

export type { MenuRoute };
