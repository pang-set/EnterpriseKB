import { useEffect, useState, useMemo } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import { Card, Col, Row, Statistic, Tooltip, Typography, Space, Button, Skeleton, Tag, Progress } from 'antd';
import {
  AppstoreOutlined,
  FileTextOutlined,
  RiseOutlined,
  RobotOutlined,
  ArrowRightOutlined,
  ClockCircleOutlined,
  ThunderboltOutlined,
  SearchOutlined,
  PlusOutlined,
  FireOutlined,
  AimOutlined,
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { getDashboardStats } from '@/services/kb';
import { useUser } from '@/store/user';
import type { DashboardStats } from '@/types';

const { Text, Title } = Typography;

const GREETINGS = [
  { emoji: '☕', text: '早上好！新的一天从知识开始。' },
  { emoji: '💡', text: '上午好！精力充沛，事半功倍。' },
  { emoji: '🌤️', text: '下午好！专注每一刻，沉淀每一份知识。' },
  { emoji: '🌙', text: '晚上好！回顾今日，复盘成长。' },
];

function getGreeting() {
  const h = new Date().getHours();
  if (h < 9) return GREETINGS[0];
  if (h < 12) return GREETINGS[1];
  if (h < 18) return GREETINGS[2];
  return GREETINGS[3];
}

export default function Dashboard() {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();
  const { user } = useUser();
  const greeting = useMemo(() => getGreeting(), []);

  useEffect(() => {
    getDashboardStats()
      .then((d) => setStats(Array.isArray(d) ? null : d))
      .finally(() => setLoading(false));
  }, []);

  const statCards = [
    {
      key: 'workspaceCount' as const,
      title: '知识空间',
      icon: <AppstoreOutlined />,
      color: '#3b5bdb',
      gradient: 'linear-gradient(135deg, #3b5bdb 0%, #5f77e8 100%)',
      bg: 'rgba(59,91,219,0.06)',
      link: '/knowledge/workspace',
      description: '管理知识空间与团队',
    },
    {
      key: 'documentCount' as const,
      title: '文档总数',
      icon: <FileTextOutlined />,
      color: '#0c8599',
      gradient: 'linear-gradient(135deg, #0c8599 0%, #15aabf 100%)',
      bg: 'rgba(12,133,153,0.06)',
      link: '/knowledge/document',
      description: '知识沉淀与积累',
    },
    {
      key: 'monthNew' as const,
      title: '本月新增',
      icon: <FireOutlined />,
      color: '#e8590c',
      gradient: 'linear-gradient(135deg, #e8590c 0%, #f08c00 100%)',
      bg: 'rgba(232,89,12,0.06)',
      link: '/knowledge/document',
      description: '月度新增文档数',
    },
    {
      key: 'aiChatCount' as const,
      title: 'AI 问答',
      icon: <RobotOutlined />,
      color: '#9c36b5',
      gradient: 'linear-gradient(135deg, #9c36b5 0%, #ae3ec9 100%)',
      bg: 'rgba(156,54,181,0.06)',
      link: '/ai/chat',
      description: '智能问答调用次数',
    },
  ];

  const quickActions = [
    {
      icon: <PlusOutlined />,
      title: '新建文档',
      description: '撰写或上传知识文档',
      color: '#3b5bdb',
      bg: 'linear-gradient(135deg, rgba(59,91,219,0.06), rgba(59,91,219,0.02))',
      link: '/knowledge/document',
    },
    {
      icon: <SearchOutlined />,
      title: '全文检索',
      description: '快速查找所需知识内容',
      color: '#0c8599',
      bg: 'linear-gradient(135deg, rgba(12,133,153,0.06), rgba(12,133,153,0.02))',
      link: '/knowledge/search',
    },
    {
      icon: <RobotOutlined />,
      title: 'AI 智能问答',
      description: '基于 RAG 的知识库问答',
      color: '#9c36b5',
      bg: 'linear-gradient(135deg, rgba(156,54,181,0.06), rgba(156,54,181,0.02))',
      link: '/ai/chat',
    },
    {
      icon: <AimOutlined />,
      title: '知识空间',
      description: '管理空间、成员与权限',
      color: '#e8590c',
      bg: 'linear-gradient(135deg, rgba(232,89,12,0.06), rgba(232,89,12,0.02))',
      link: '/knowledge/workspace',
    },
  ];

  return (
    <PageContainer
      header={{
        breadcrumb: {},
        title: false,
        style: { display: 'none' },
      }}
    >
      {/* 欢迎横幅 */}
      <Card
        style={{
          borderRadius: 16,
          border: 'none',
          background: 'linear-gradient(135deg, #1c2c6b 0%, #26418f 40%, #1864ab 100%)',
          overflow: 'hidden',
          position: 'relative',
          marginBottom: 20,
        }}
      >
        {/* 装饰元素 */}
        <div style={{
          position: 'absolute', top: -40, right: -20,
          width: 180, height: 180, borderRadius: '50%',
          background: 'radial-gradient(circle, rgba(255,255,255,0.10) 0%, transparent 70%)',
        }} />
        <div style={{
          position: 'absolute', bottom: -30, left: '40%',
          width: 120, height: 120, borderRadius: '50%',
          background: 'radial-gradient(circle, rgba(95,119,232,0.15) 0%, transparent 70%)',
        }} />
        <div style={{ position: 'relative', zIndex: 1, padding: '4px 0' }}>
          <Space size={8} style={{ marginBottom: 8 }}>
            <span style={{ fontSize: 28 }}>{greeting.emoji}</span>
            <Title level={3} style={{ margin: 0, color: '#fff', fontWeight: 700, letterSpacing: '-0.3px' }}>
              {greeting.text}
            </Title>
          </Space>
          <div style={{ color: 'rgba(255,255,255,0.7)', fontSize: 14, marginBottom: 16 }}>
            用户：{user?.realName || user?.username || '—'} &nbsp;|&nbsp;
            上次登录：{new Date().toLocaleDateString('zh-CN')}
          </div>
          <Space size={12}>
            <Button
              type="primary"
              ghost
              icon={<PlusOutlined />}
              onClick={() => navigate('/knowledge/document')}
              style={{ borderRadius: 8 }}
            >
              新建文档
            </Button>
            <Button
              ghost
              icon={<SearchOutlined />}
              onClick={() => navigate('/knowledge/search')}
              style={{ borderRadius: 8, color: 'rgba(255,255,255,0.85)', borderColor: 'rgba(255,255,255,0.3)' }}
            >
              搜索知识
            </Button>
          </Space>
        </div>
      </Card>

      {/* 统计卡片 */}
      <Row gutter={[16, 16]}>
        {statCards.map((c, i) => {
          const value = (stats?.[c.key] as number) ?? 0;
          return (
            <Col xs={24} sm={12} xl={6} key={c.key} className={`animate-fade-in-up stagger-${i + 1}`}>
              <Card
                hoverable
                className="card-hover"
                style={{
                  borderRadius: 14,
                  border: 'none',
                  overflow: 'hidden',
                  boxShadow: '0 1px 8px rgba(28,44,107,0.04)',
                }}
                bodyStyle={{ padding: '22px 24px' }}
                onClick={() => navigate(c.link)}
              >
                {/* 顶部条形装饰 */}
                <div style={{
                  position: 'absolute', top: 0, left: 0, right: 0, height: 3,
                  background: c.gradient,
                }} />

                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                  <div style={{ flex: 1 }}>
                    <Text type="secondary" style={{ fontSize: 13, display: 'block', marginBottom: 8 }}>
                      {c.title}
                    </Text>
                    {loading ? (
                      <Skeleton.Input active size="small" style={{ width: 80, height: 36 }} />
                    ) : (
                      <Statistic
                        value={value}
                        valueStyle={{ fontSize: 32, fontWeight: 800, color: c.color, lineHeight: 1, fontFamily: "'Inter', sans-serif" }}
                      />
                    )}
                    <Text type="secondary" style={{ fontSize: 11, display: 'block', marginTop: 6 }}>
                      {c.description}
                    </Text>
                  </div>
                  <Tooltip title={c.description}>
                    <div style={{
                      width: 48, height: 48, borderRadius: 14,
                      background: c.bg, color: c.color,
                      display: 'flex', alignItems: 'center', justifyContent: 'center',
                      fontSize: 22, flexShrink: 0, marginTop: 4,
                    }}>
                      {c.icon}
                    </div>
                  </Tooltip>
                </div>

                {/* 进度条装饰 */}
                <Progress
                  percent={value > 0 ? 100 : 0}
                  showInfo={false}
                  strokeColor={{ '0%': c.gradient.split(',')[0]?.replace('linear-gradient(135deg,', '') || c.color, '100%': c.color }}
                  trailColor="rgba(0,0,0,0.03)"
                  size="small"
                  style={{ marginTop: 16, marginBottom: 0 }}
                />
              </Card>
            </Col>
          );
        })}
      </Row>

      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        {/* 最近活动 */}
        <Col xs={24} xl={16} className="animate-fade-in-up stagger-5">
          <Card
            title={
              <Space>
                <div style={{
                  width: 32, height: 32, borderRadius: 10,
                  background: 'rgba(59,91,219,0.08)', color: '#3b5bdb',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                }}>
                  <ClockCircleOutlined style={{ fontSize: 16 }} />
                </div>
                <span style={{ fontSize: 16, fontWeight: 600, color: '#1c2c6b' }}>最近活动</span>
                {!loading && stats?.recentActivities?.length ? (
                  <Tag color="blue" style={{ marginLeft: 4 }}>{stats.recentActivities.length}</Tag>
                ) : null}
              </Space>
            }
            style={{ borderRadius: 14, border: 'none', boxShadow: '0 1px 8px rgba(28,44,107,0.04)' }}
            extra={
              <Button type="link" onClick={() => navigate('/knowledge/document')} icon={<ArrowRightOutlined />} iconPosition="end">
                查看全部
              </Button>
            }
          >
            {loading ? (
              <div style={{ padding: '8px 0' }}>
                {[1, 2, 3, 4].map((i) => (
                  <div key={i} className="timeline-line" style={{ position: 'relative', paddingLeft: 20, marginBottom: 20 }}>
                    <Skeleton active avatar paragraph={{ rows: 1 }} />
                  </div>
                ))}
              </div>
            ) : (
              <div style={{ padding: '4px 0' }}>
                {(stats?.recentActivities || []).length === 0 ? (
                  <div style={{ textAlign: 'center', color: '#9ca3af', padding: 48 }}>
                    <ThunderboltOutlined style={{ fontSize: 40, marginBottom: 12, display: 'block' }} />
                    <div>暂无最近活动记录</div>
                    <div style={{ fontSize: 12, marginTop: 4 }}>创建文档后活动将显示在此处</div>
                  </div>
                ) : (
                  (stats?.recentActivities || []).slice(0, 8).map((item, idx) => {
                    const actionColors: Record<string, string> = {
                      '创建': 'blue', '更新': 'green', '发布': 'purple', '删除': 'red',
                      '收藏': 'orange', '点赞': 'magenta', '上传': 'cyan',
                    };
                    const tagColor = actionColors[item.action || ''] || 'blue';
                    return (
                      <div
                        key={idx}
                        className="timeline-line"
                        style={{
                          position: 'relative',
                          paddingLeft: 20,
                          marginBottom: idx < (stats?.recentActivities || []).length - 1 ? 20 : 0,
                        }}
                      >
                        <div
                          className="timeline-dot"
                          style={{ position: 'absolute', left: 0, top: 4, background: tagColor === 'blue' ? '#3b5bdb' : tagColor === 'green' ? '#10b981' : tagColor === 'purple' ? '#9c36b5' : tagColor === 'red' ? '#ef4444' : '#e8590c' }}
                        />
                        {idx < (stats?.recentActivities || []).length - 1 && (
                          <div style={{ position: 'absolute', left: 4, top: 14, bottom: -14, width: 2, background: '#edf0f5' }} />
                        )}
                        <div>
                          <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 2 }}>
                            <Tag color={tagColor} style={{ lineHeight: '18px', fontSize: 11 }}>{item.action || '操作'}</Tag>
                            <Text strong style={{ fontSize: 14, color: '#1c2c6b' }}>{item.target || '—'}</Text>
                          </div>
                          <Text type="secondary" style={{ fontSize: 12, marginLeft: 2 }}>
                            {item.operator || '系统'} · {item.time || ''}
                          </Text>
                        </div>
                      </div>
                    );
                  })
                )}
              </div>
            )}
          </Card>
        </Col>

        {/* 快捷入口 */}
        <Col xs={24} xl={8} className="animate-fade-in-up stagger-5">
          <Card
            title={
              <Space>
                <div style={{
                  width: 32, height: 32, borderRadius: 10,
                  background: 'rgba(232,89,12,0.08)', color: '#e8590c',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                }}>
                  <ThunderboltOutlined style={{ fontSize: 16 }} />
                </div>
                <span style={{ fontSize: 16, fontWeight: 600, color: '#1c2c6b' }}>快捷入口</span>
              </Space>
            }
            style={{ borderRadius: 14, border: 'none', boxShadow: '0 1px 8px rgba(28,44,107,0.04)', height: '100%' }}
          >
            <Space direction="vertical" size={12} style={{ width: '100%', paddingTop: 4 }}>
              {quickActions.map((q, i) => (
                <Card
                  key={i}
                  size="small"
                  hoverable
                  className="quick-link-card"
                  onClick={() => navigate(q.link)}
                  style={{
                    borderRadius: 12,
                    cursor: 'pointer',
                    background: q.bg,
                    borderColor: 'transparent',
                  }}
                  bodyStyle={{ padding: '14px 16px' }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: 14 }}>
                    <div style={{
                      width: 40, height: 40, borderRadius: 12,
                      background: 'rgba(255,255,255,0.8)',
                      color: q.color, display: 'flex',
                      alignItems: 'center', justifyContent: 'center',
                      fontSize: 18, flexShrink: 0,
                      boxShadow: '0 2px 8px rgba(0,0,0,0.06)',
                    }}>
                      {q.icon}
                    </div>
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div style={{ fontWeight: 600, fontSize: 14, color: '#1c2c6b', marginBottom: 2 }}>{q.title}</div>
                      <Text type="secondary" style={{ fontSize: 12 }}>{q.description}</Text>
                    </div>
                    <ArrowRightOutlined style={{ color: q.color, opacity: 0.4, fontSize: 14 }} />
                  </div>
                </Card>
              ))}
            </Space>

            {/* 系统状态 */}
            <div style={{
              marginTop: 20, padding: '14px 16px',
              background: 'linear-gradient(135deg, #f0f4ff, #fafbfe)',
              borderRadius: 12,
            }}>
              <Text strong style={{ fontSize: 13, color: '#1c2c6b', display: 'block', marginBottom: 8 }}>系统状态</Text>
              <Space direction="vertical" size={8} style={{ width: '100%' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Text type="secondary" style={{ fontSize: 12 }}>知识库服务</Text>
                  <Tag color="success" style={{ fontSize: 11 }}>运行中</Tag>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Text type="secondary" style={{ fontSize: 12 }}>AI 问答服务</Text>
                  <Tag color="success" style={{ fontSize: 11 }}>运行中</Tag>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <Text type="secondary" style={{ fontSize: 12 }}>认证服务</Text>
                  <Tag color="success" style={{ fontSize: 11 }}>运行中</Tag>
                </div>
              </Space>
            </div>
          </Card>
        </Col>
      </Row>
    </PageContainer>
  );
}
