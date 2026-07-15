import { useState, useEffect, useCallback } from 'react';
import { Form, Input, Button, Card, Typography, message, Space, Checkbox, Divider } from 'antd';
import {
  UserOutlined, LockOutlined, BookOutlined, RobotOutlined,
  SearchOutlined, TeamOutlined, ThunderboltOutlined, SafetyOutlined,
} from '@ant-design/icons';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { login as loginApi } from '@/services/auth';
import { useUser } from '@/store/user';
import type { LoginRequest } from '@/types';

const { Title, Text, Paragraph } = Typography;

const features = [
  { icon: <BookOutlined />, title: '知识空间', desc: '多空间分类管理与团队协作', color: '#60a5fa' },
  { icon: <SearchOutlined />, title: '全文检索', desc: 'ES 引擎驱动，毫秒级精准搜索', color: '#34d399' },
  { icon: <RobotOutlined />, title: 'AI 问答', desc: 'RAG 流式响应，基于知识库推理', color: '#a78bfa' },
  { icon: <TeamOutlined />, title: '权限管控', desc: 'RBAC 模型，角色菜单细粒度授权', color: '#fb923c' },
];

const stats = [
  { value: '10K+', label: '知识文档' },
  { value: '99.9%', label: '服务可用率' },
  { value: '<100ms', label: '搜索响应' },
  { value: '7×24', label: '技术保障' },
];

export default function Login() {
  const [loading, setLoading] = useState(false);
  const [visible, setVisible] = useState(false);
  const [focusedField, setFocusedField] = useState<string | null>(null);
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login } = useUser();

  useEffect(() => {
    const timer = setTimeout(() => setVisible(true), 80);
    return () => clearTimeout(timer);
  }, []);

  const onFinish = useCallback(async (values: LoginRequest) => {
    setLoading(true);
    try {
      const { token, userInfo } = await loginApi(values);
      login(token, userInfo);
      message.success(`欢迎回来，${userInfo.realName || userInfo.username}`);
      const redirect = searchParams.get('redirect');
      navigate(redirect || '/dashboard', { replace: true });
    } catch {
      // 错误信息已由拦截器提示
    } finally {
      setLoading(false);
    }
  }, [login, navigate, searchParams]);

  return (
    <div style={styles.wrap}>
      {/* 左侧品牌区 */}
      <div style={styles.brand}>
        {/* 动态网格背景 */}
        <div style={styles.gridBg} />

        {/* 浮动光晕 */}
        <div style={{
          ...styles.glowBase, ...styles.glow1,
          opacity: visible ? 1 : 0,
          transition: 'opacity 1.2s ease',
        }} />
        <div style={{
          ...styles.glowBase, ...styles.glow2,
          opacity: visible ? 0.7 : 0,
          transition: 'opacity 1.2s ease 0.3s',
        }} />
        <div style={{
          ...styles.glowBase, ...styles.glow3,
          opacity: visible ? 0.5 : 0,
          transition: 'opacity 1.2s ease 0.6s',
        }} />

        {/* 内容 */}
        <div style={{
          ...styles.brandInner,
          opacity: visible ? 1 : 0,
          transform: visible ? 'translateY(0)' : 'translateY(24px)',
          transition: 'opacity 0.7s cubic-bezier(0.16, 1, 0.3, 1), transform 0.7s cubic-bezier(0.16, 1, 0.3, 1)',
        }}>
          {/* Logo */}
          <div style={styles.logoRow}>
            <div style={styles.logoIcon}>
              <BookOutlined style={{ fontSize: 22, color: '#fff' }} />
            </div>
            <div>
              <span style={styles.brandTitle}>EnterpriseKB</span>
              <div style={styles.brandBadge}>企业版 v2.0</div>
            </div>
          </div>

          {/* 主标题 */}
          <Title level={1} style={styles.heroTitle}>
            让团队知识
            <br />
            触手可及
          </Title>
          <Paragraph style={styles.heroSub}>
            一站式知识沉淀、智能检索与 AI 问答平台，
            <br />
            助力企业构建高效的知识管理体系。
          </Paragraph>

          {/* 特性卡片 */}
          <div style={styles.featureGrid}>
            {features.map((f, i) => (
              <div
                key={f.title}
                style={{
                  ...styles.featureCard,
                  opacity: visible ? 1 : 0,
                  transform: visible ? 'translateX(0)' : 'translateX(-12px)',
                  transition: `all 0.5s cubic-bezier(0.16, 1, 0.3, 1) ${0.2 + i * 0.1}s`,
                }}
              >
                <div style={{ ...styles.featureIcon, color: f.color }}>{f.icon}</div>
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={styles.featureT}>{f.title}</div>
                  <div style={styles.featureD}>{f.desc}</div>
                </div>
              </div>
            ))}
          </div>

          {/* 底部统计 */}
          <div style={{
            ...styles.statsRow,
            opacity: visible ? 1 : 0,
            transition: 'opacity 0.6s ease 0.8s',
          }}>
            <Divider style={{ borderColor: 'rgba(255,255,255,0.08)', margin: '32px 0 20px' }} />
            <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
              {stats.map((s) => (
                <div key={s.label} style={{ textAlign: 'center', flex: 1 }}>
                  <div style={{ fontSize: 22, fontWeight: 800, color: 'rgba(255,255,255,0.9)', letterSpacing: '-0.5px' }}>{s.value}</div>
                  <div style={{ fontSize: 11, color: 'rgba(255,255,255,0.45)', marginTop: 4 }}>{s.label}</div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* 右侧登录表单 */}
      <div style={{
        ...styles.formSide,
        opacity: visible ? 1 : 0,
        transform: visible ? 'translateX(0)' : 'translateX(20px)',
        transition: 'opacity 0.6s ease 0.25s, transform 0.6s cubic-bezier(0.16, 1, 0.3, 1) 0.25s',
      }}>
        {/* 登录卡片 */}
        <div style={styles.cardWrap}>
          {/* 顶部切换标签 */}
          <div style={styles.tabs}>
            <div style={styles.tabActive}>密码登录</div>
            <div style={styles.tabInactive}>扫码登录</div>
          </div>

          <Card style={styles.card} variant="borderless">
            {/* 头部 */}
            <div style={{ textAlign: 'center', marginBottom: 28 }}>
              <div style={{
                width: 48, height: 48, borderRadius: 14,
                background: 'linear-gradient(135deg, rgba(59,91,219,0.12), rgba(59,91,219,0.04))',
                display: 'flex', alignItems: 'center', justifyContent: 'center',
                margin: '0 auto 14px',
              }}>
                <SafetyOutlined style={{ fontSize: 24, color: '#3b5bdb' }} />
              </div>
              <Title level={4} style={{ marginBottom: 4, fontWeight: 700, color: '#1c2c6b' }}>
                欢迎回来
              </Title>
              <Text type="secondary" style={{ fontSize: 13 }}>
                请使用您的账号密码登录系统
              </Text>
            </div>

            <Form
              name="login"
              size="large"
              onFinish={onFinish}
              initialValues={{ username: 'admin', password: 'admin123' }}
              autoComplete="off"
            >
              <Form.Item
                name="username"
                rules={[{ required: true, message: '请输入用户名' }]}
                style={{ marginBottom: 16 }}
              >
                <Input
                  prefix={<UserOutlined style={{ color: focusedField === 'username' ? '#3b5bdb' : '#c0c4cc', transition: 'color 0.25s' }} />}
                  placeholder="用户名"
                  autoComplete="username"
                  onFocus={() => setFocusedField('username')}
                  onBlur={() => setFocusedField(null)}
                  style={{
                    height: 48, borderRadius: 12,
                    borderColor: focusedField === 'username' ? '#3b5bdb' : '#edf0f5',
                    boxShadow: focusedField === 'username' ? '0 0 0 3px rgba(59,91,219,0.08)' : 'none',
                    transition: 'all 0.25s',
                  }}
                />
              </Form.Item>
              <Form.Item
                name="password"
                rules={[{ required: true, message: '请输入密码' }]}
                style={{ marginBottom: 20 }}
              >
                <Input.Password
                  prefix={<LockOutlined style={{ color: focusedField === 'password' ? '#3b5bdb' : '#c0c4cc', transition: 'color 0.25s' }} />}
                  placeholder="密码"
                  autoComplete="current-password"
                  onFocus={() => setFocusedField('password')}
                  onBlur={() => setFocusedField(null)}
                  style={{
                    height: 48, borderRadius: 12,
                    borderColor: focusedField === 'password' ? '#3b5bdb' : '#edf0f5',
                    boxShadow: focusedField === 'password' ? '0 0 0 3px rgba(59,91,219,0.08)' : 'none',
                    transition: 'all 0.25s',
                  }}
                />
              </Form.Item>

              {/* 记住密码 & 忘记密码 */}
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
                <Checkbox style={{ fontSize: 13 }}>记住密码</Checkbox>
                <Button type="link" size="small" style={{ fontSize: 13, padding: 0 }}>忘记密码？</Button>
              </div>

              <Form.Item style={{ marginBottom: 20 }}>
                <Button
                  type="primary"
                  htmlType="submit"
                  loading={loading}
                  block
                  style={{
                    height: 48,
                    borderRadius: 14,
                    fontSize: 16,
                    fontWeight: 600,
                    letterSpacing: '4px',
                    background: 'linear-gradient(135deg, #3b5bdb 0%, #2563eb 50%, #1864ab 100%)',
                    border: 'none',
                    boxShadow: '0 4px 20px rgba(59,91,219,0.40)',
                    transition: 'all 0.3s',
                  }}
                  onMouseEnter={(e) => {
                    e.currentTarget.style.boxShadow = '0 6px 28px rgba(59,91,219,0.55)';
                    e.currentTarget.style.transform = 'translateY(-1px)';
                  }}
                  onMouseLeave={(e) => {
                    e.currentTarget.style.boxShadow = '0 4px 20px rgba(59,91,219,0.40)';
                    e.currentTarget.style.transform = 'translateY(0)';
                  }}
                >
                  {loading ? '登录中...' : '登 录'}
                </Button>
              </Form.Item>
            </Form>

            {/* 其他登录方式 */}
            <Divider plain style={{ fontSize: 12, color: '#c0c4cc' }}>其他登录方式</Divider>
            <div style={{ display: 'flex', justifyContent: 'center', gap: 24, marginBottom: 20 }}>
              {[
                { icon: '📱', label: '手机' },
                { icon: '🔑', label: '密钥' },
                { icon: '🏢', label: '企业微信' },
              ].map((m) => (
                <div
                  key={m.label}
                  style={{
                    display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 6,
                    cursor: 'pointer', opacity: 0.6, transition: 'opacity 0.2s',
                  }}
                  onMouseEnter={(e) => { e.currentTarget.style.opacity = '1'; }}
                  onMouseLeave={(e) => { e.currentTarget.style.opacity = '0.6'; }}
                >
                  <div style={{
                    width: 40, height: 40, borderRadius: 12,
                    background: '#f3f4f8', display: 'flex', alignItems: 'center',
                    justifyContent: 'center', fontSize: 18,
                  }}>
                    {m.icon}
                  </div>
                  <Text type="secondary" style={{ fontSize: 11 }}>{m.label}</Text>
                </div>
              ))}
            </div>

            {/* 底部提示 */}
            <div style={{
              textAlign: 'center',
              background: '#f8fafd',
              borderRadius: 10,
              padding: '10px 14px',
              border: '1px solid #edf0f5',
            }}>
              <Space split={<span style={{ color: '#d0d4dd' }}>·</span>}>
                <Text type="secondary" style={{ fontSize: 11 }}>admin / admin123</Text>
                <Text type="secondary" style={{ fontSize: 11 }}>user / admin123</Text>
              </Space>
            </div>
          </Card>
        </div>

        {/* 底部版权 + 特性 */}
        <div style={{ textAlign: 'center', marginTop: 28 }}>
          <Space size={20} style={{ marginBottom: 8 }}>
            <Space size={4}>
              <ThunderboltOutlined style={{ color: '#10b981', fontSize: 12 }} />
              <Text type="secondary" style={{ fontSize: 11 }}>毫秒响应</Text>
            </Space>
            <Space size={4}>
              <SafetyOutlined style={{ color: '#3b5bdb', fontSize: 12 }} />
              <Text type="secondary" style={{ fontSize: 11 }}>数据加密</Text>
            </Space>
            <Space size={4}>
              <RobotOutlined style={{ color: '#9c36b5', fontSize: 12 }} />
              <Text type="secondary" style={{ fontSize: 11 }}>AI 驱动</Text>
            </Space>
          </Space>
          <div style={{ color: '#c0c4cc', fontSize: 11 }}>
            EnterpriseKB ©{new Date().getFullYear()} · Built with React + Ant Design
          </div>
        </div>
      </div>
    </div>
  );
}

/* ====== 样式定义 ====== */

const styles: Record<string, React.CSSProperties> = {
  // ── 布局 ──
  wrap: {
    display: 'flex',
    minHeight: '100vh',
    background: '#f3f4f8',
    overflow: 'hidden',
  },

  // ── 左侧品牌区 ──
  brand: {
    position: 'relative',
    flex: '1.25',
    background: 'linear-gradient(165deg, #0a1535 0%, #11245c 30%, #163d8c 60%, #0e3266 100%)',
    color: '#fff',
    overflow: 'hidden',
    display: 'flex',
    alignItems: 'center',
  },
  brandInner: {
    position: 'relative',
    zIndex: 3,
    padding: '0 10%',
    maxWidth: 580,
    width: '100%',
  },
  gridBg: {
    position: 'absolute', inset: 0, zIndex: 1,
    backgroundImage: `
      linear-gradient(rgba(255,255,255,0.02) 1px, transparent 1px),
      linear-gradient(90deg, rgba(255,255,255,0.02) 1px, transparent 1px)
    `,
    backgroundSize: '60px 60px',
    opacity: 0.6,
  },
  glowBase: {
    position: 'absolute',
    borderRadius: '50%',
    zIndex: 2,
    pointerEvents: 'none',
  },
  glow1: {
    width: 560, height: 560,
    background: 'radial-gradient(circle, rgba(59,130,246,0.28) 0%, transparent 65%)',
    top: -200, right: -160,
  },
  glow2: {
    width: 440, height: 440,
    background: 'radial-gradient(circle, rgba(34,211,238,0.16) 0%, transparent 65%)',
    bottom: -140, left: -80,
  },
  glow3: {
    width: 300, height: 300,
    background: 'radial-gradient(circle, rgba(168,85,247,0.12) 0%, transparent 65%)',
    top: '45%', left: '25%',
  },

  // ── Logo ──
  logoRow: {
    display: 'flex',
    alignItems: 'center',
    gap: 14,
    marginBottom: 44,
  },
  logoIcon: {
    width: 46, height: 46, borderRadius: 14,
    background: 'linear-gradient(135deg, rgba(255,255,255,0.22), rgba(255,255,255,0.06))',
    backdropFilter: 'blur(12px)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    boxShadow: '0 4px 16px rgba(0,0,0,0.2)',
    flexShrink: 0,
  },
  brandTitle: {
    fontSize: 22, fontWeight: 700, letterSpacing: '0.3px',
  },
  brandBadge: {
    fontSize: 10, color: 'rgba(255,255,255,0.45)', marginTop: 2, letterSpacing: '0.5px',
  },

  // ── 标题区 ──
  heroTitle: {
    color: '#fff !important' as unknown as string,
    fontSize: 44,
    fontWeight: 800,
    lineHeight: 1.15,
    marginBottom: 14,
    letterSpacing: '-0.8px',
  },
  heroSub: {
    color: 'rgba(255,255,255,0.65)',
    fontSize: 15,
    lineHeight: 1.8,
    marginBottom: 40,
  },

  // ── 功能卡片 ──
  featureGrid: {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: 16,
  },
  featureCard: {
    display: 'flex',
    gap: 12,
    alignItems: 'center',
    background: 'rgba(255,255,255,0.05)',
    borderRadius: 14,
    padding: '14px 16px',
    border: '1px solid rgba(255,255,255,0.06)',
    backdropFilter: 'blur(8px)',
  },
  featureIcon: {
    width: 38, height: 38, borderRadius: 12,
    background: 'rgba(255,255,255,0.10)',
    display: 'flex', alignItems: 'center', justifyContent: 'center',
    fontSize: 18, flexShrink: 0,
  },
  featureT: { fontSize: 14, fontWeight: 600, marginBottom: 1, color: '#fff' },
  featureD: { fontSize: 11, color: 'rgba(255,255,255,0.45)', lineHeight: 1.4 },

  // ── 统计区 ──
  statsRow: {},

  // ── 右侧表单 ──
  formSide: {
    flex: 1,
    display: 'flex',
    flexDirection: 'column',
    justifyContent: 'center',
    alignItems: 'center',
    padding: 32,
    maxWidth: 560,
  },
  cardWrap: {
    width: '100%',
    maxWidth: 420,
  },
  tabs: {
    display: 'flex',
    marginBottom: -1,
    position: 'relative',
    zIndex: 2,
  },
  tabActive: {
    padding: '10px 24px',
    fontSize: 14,
    fontWeight: 600,
    color: '#3b5bdb',
    background: '#fff',
    borderRadius: '14px 14px 0 0',
    cursor: 'pointer',
    border: '1px solid #edf0f5',
    borderBottomColor: '#fff',
  },
  tabInactive: {
    padding: '10px 24px',
    fontSize: 14,
    color: '#9ca3af',
    cursor: 'pointer',
    marginLeft: 8,
  },
  card: {
    width: '100%',
    boxShadow: '0 20px 60px rgba(24,100,171,0.10), 0 4px 12px rgba(0,0,0,0.04)',
    borderRadius: '0 18px 18px 18px',
    padding: '4px 6px',
    border: '1px solid #edf0f5',
  },
};
