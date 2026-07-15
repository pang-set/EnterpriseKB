import { useEffect, useState, useRef, useCallback } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import {
  Input, Button, Select, Space, Typography, Avatar, Empty, Tooltip, Tag,
  Drawer, List, message, Divider, Alert,
} from 'antd';
import {
  SendOutlined, RobotOutlined, UserOutlined, StopOutlined, ClearOutlined,
  BulbOutlined, CopyOutlined, HistoryOutlined,
  FileTextOutlined, CheckOutlined, ReloadOutlined, ExperimentOutlined, ApiOutlined,
} from '@ant-design/icons';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';
import { getWorkspaces } from '@/services/kb';
import { chatStream, getChatHistory, getChatSessions } from '@/services/ai';
import { useUser } from '@/store/user';
import type { Workspace } from '@/types';

const { Text } = Typography;

interface ChatItem {
  role: 'user' | 'assistant';
  content: string;
  streaming?: boolean;
  sources?: string[];
  error?: boolean;
  errorDetail?: string;
}

const SUGGESTIONS = [
  { icon: <FileTextOutlined />, text: '帮我总结一下最近新增的文档' },
  { icon: <BulbOutlined />, text: '系统支持哪些文档格式？' },
  { icon: <BulbOutlined />, text: '介绍下企业知识库的核心功能' },
  { icon: <FileTextOutlined />, text: '如何使用知识库的全文检索？' },
];

function newSessionId(): string {
  return `s-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}

function extractSources(content: string): { cleanContent: string; sources: string[] } {
  const match = content.match(/\n\n---\n📚\s*引用来源：\n([\s\S]*?)$/);
  if (match) {
    const sources = match[1]
      .split('\n')
      .map((l) => l.replace(/^[\d]+\.\s*/, '').trim())
      .filter(Boolean);
    return { cleanContent: content.slice(0, match.index), sources };
  }
  return { cleanContent: content, sources: [] };
}

export default function ChatPage() {
  const [messages, setMessages] = useState<ChatItem[]>([]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [workspaces, setWorkspaces] = useState<Workspace[]>([]);
  const [workspaceId, setWorkspaceId] = useState<number | undefined>();
  const [sessionId, setSessionId] = useState<string>(newSessionId);
  const [sessions, setSessions] = useState<string[]>([]);
  const [historyOpen, setHistoryOpen] = useState(false);
  const [loadingHistory, setLoadingHistory] = useState(false);
  const [copiedIdx, setCopiedIdx] = useState<number | null>(null);
  const [mockMode, setMockMode] = useState<boolean | null>(null);
  const { user } = useUser();
  const abortRef = useRef<AbortController | null>(null);
  const listRef = useRef<HTMLDivElement>(null);

  // 检测 AI 服务健康状态
  useEffect(() => {
    void fetch('/api/ai/health', { headers: { Authorization: `Bearer ${localStorage.getItem('ekb_token') || ''}` } })
      .then((r) => r.ok ? r.json() : null)
      .then((data) => { if (data) setMockMode(data.mockMode === true); })
      .catch(() => setMockMode(false));
  }, []);

  // 加载知识空间
  useEffect(() => {
    getWorkspaces()
      .then((d) => {
        const list = Array.isArray(d) ? d : [];
        setWorkspaces(list);
        if (list.length) setWorkspaceId(list[0].id);
      })
      .catch(() => {});
  }, []);

  // 加载会话列表
  const loadSessions = useCallback(async () => {
    try {
      const res = await getChatSessions();
      const data = (res as unknown as { data?: string[] })?.data ?? (Array.isArray(res) ? res : []);
      setSessions(Array.isArray(data) ? data : []);
    } catch {
      // 表未创建或服务未连接时静默处理
      setSessions([]);
    }
  }, []);

  useEffect(() => {
    loadSessions();
  }, [loadSessions]);

  // 自动滚动
  useEffect(() => {
    if (listRef.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight;
    }
  }, [messages]);

  // 加载历史会话
  const loadHistory = async (sid: string) => {
    setLoadingHistory(true);
    setHistoryOpen(false);
    try {
      const res = await getChatHistory(sid);
      const data = (res as unknown as { data?: { role: string; content: string }[] })?.data
        ?? (Array.isArray(res) ? res : []);
      if (Array.isArray(data)) {
        const items: ChatItem[] = data.map((m: { role: string; content: string }) => {
          const { cleanContent, sources } = extractSources(m.content);
          return { role: m.role as 'user' | 'assistant', content: cleanContent, sources };
        });
        setMessages(items);
        setSessionId(sid);
      }
    } catch {
      message.error('加载对话失败');
    } finally {
      setLoadingHistory(false);
    }
  };

  const send = useCallback(async (text: string) => {
    const content = text.trim();
    if (!content || loading) return;
    setInput('');

    const userMsg: ChatItem = { role: 'user', content };
    const aiMsg: ChatItem = { role: 'assistant', content: '', streaming: true };
    setMessages((prev) => [...prev, userMsg, aiMsg]);
    setLoading(true);

    const controller = new AbortController();
    abortRef.current = controller;

    // 延迟刷新会话列表（等后端保存完）
    setTimeout(() => loadSessions(), 2000);

    await chatStream(
      { message: content, sessionId, workspaceId },
      controller.signal,
      {
        onMessage: (chunk) => {
          setMessages((prev) => {
            const next = [...prev];
            const last = next[next.length - 1];
            if (last && last.role === 'assistant') {
              next[next.length - 1] = { ...last, content: last.content + chunk };
            }
            return next;
          });
        },
        onDone: () => {
          setMessages((prev) => {
            const next = [...prev];
            const last = next[next.length - 1];
            if (last && last.role === 'assistant') {
              const { cleanContent, sources } = extractSources(last.content);
              next[next.length - 1] = {
                ...last,
                content: cleanContent,
                sources,
                streaming: false,
              };
            }
            return next;
          });
          setLoading(false);
          abortRef.current = null;
        },
        onError: (err) => {
          const errorMsg = (err as Error)?.message || '';
          let hint = '请稍后重试';
          if (errorMsg.includes('500')) hint = 'AI 服务内部错误';
          else if (errorMsg.includes('503')) hint = 'AI 服务暂时不可用';
          else if (errorMsg.includes('401') || errorMsg.includes('403')) hint = 'AI 服务认证失败';
          else if (errorMsg.includes('Failed to fetch') || errorMsg.includes('NetworkError')) hint = '无法连接到 AI 服务';

          setMessages((prev) => {
            const next = [...prev];
            const last = next[next.length - 1];
            if (last && last.role === 'assistant') {
              next[next.length - 1] = {
                ...last,
                content: last.content || `抱歉，AI 服务响应失败 (${hint})`,
                streaming: false,
                error: true,
                errorDetail: errorMsg,
              };
            }
            return next;
          });
          setLoading(false);
          abortRef.current = null;
        },
      },
    );
  }, [loading, sessionId, workspaceId, loadSessions]);

  const stop = () => {
    abortRef.current?.abort();
    abortRef.current = null;
    setLoading(false);
    setMessages((prev) => {
      const next = [...prev];
      const last = next[next.length - 1];
      if (last && last.role === 'assistant' && last.streaming) {
        next[next.length - 1] = { ...last, streaming: false, content: last.content || '（已停止生成）' };
      }
      return next;
    });
  };

  const newChat = () => {
    stop();
    setMessages([]);
    setSessionId(newSessionId());
    setInput('');
  };

  const copyMessage = (text: string, idx: number) => {
    navigator.clipboard.writeText(text).then(() => {
      setCopiedIdx(idx);
      message.success('已复制到剪贴板');
      setTimeout(() => setCopiedIdx(null), 2000);
    });
  };

  const hasMessages = messages.length > 0;

  return (
    <PageContainer
      header={{
        title: '智能问答',
        subTitle: (
          <Space>
            <span>基于知识库的 RAG 流式问答</span>
            {mockMode && (
              <Tag icon={<ExperimentOutlined />} color="orange" style={{ marginLeft: 8 }}>
                模拟模式
              </Tag>
            )}
            {mockMode === false && (
              <Tag icon={<ApiOutlined />} color="blue" style={{ marginLeft: 8 }}>
                真实模式
              </Tag>
            )}
          </Space>
        ),
        extra: [
          <Button
            key="history"
            icon={<HistoryOutlined />}
            onClick={() => setHistoryOpen(true)}
          >
            历史对话
          </Button>,
          <Select
            key="ws"
            style={{ width: 180 }}
            placeholder="选择知识空间"
            value={workspaceId}
            onChange={setWorkspaceId}
            options={(workspaces || []).map((w) => ({ label: w.name, value: w.id }))}
          />,
          <Button key="new" icon={<ClearOutlined />} onClick={newChat} disabled={!hasMessages && !loading}>
            新对话
          </Button>,
        ],
      }}
    >
      {mockMode ? (
        <Alert
          banner
          type="warning"
          showIcon
          icon={<ExperimentOutlined />}
          message={
            <span>
              当前运行在 <strong>AI 模拟模式</strong>，回答由本地规则生成（未调用真实 LLM）。
              如需启用真实模式，请配置 <Text code>DEEPSEEK_API_KEY</Text> 环境变量后重启 ai-service。
            </span>
          }
          style={{ marginBottom: 12, borderRadius: 8 }}
        />
      ) : mockMode === false ? (
        <Alert
          banner
          type="info"
          showIcon
          icon={<ApiOutlined />}
          message="AI 服务运行在真实模式，已连接到 DeepSeek 大模型。"
          style={{ marginBottom: 12, borderRadius: 8 }}
        />
      ) : null}
      <div style={{ display: 'flex', height: 'calc(100vh - 280px)', minHeight: 480 }}>
        {/* ── 消息区域 ── */}
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0 }}>
          <div
            ref={listRef}
            style={{
              flex: 1, overflowY: 'auto', padding: '16px 4px',
              background: '#fafbfc', borderRadius: 14, border: '1px solid #edf0f5',
            }}
          >
            {!hasMessages ? (
              <div style={{ padding: '12px 4px 16px' }}>
                <div style={{
                  display: 'flex', flexDirection: 'column', alignItems: 'center',
                  justifyContent: 'center', minHeight: 360, padding: 40,
                }}>
                  <div style={{
                    width: 72, height: 72, borderRadius: 20,
                  background: 'linear-gradient(135deg, rgba(59,91,219,0.12), rgba(24,100,171,0.06))',
                  display: 'flex', alignItems: 'center', justifyContent: 'center',
                  marginBottom: 20,
                }}>
                  <RobotOutlined style={{ fontSize: 36, color: '#3b5bdb' }} />
                </div>
                <Text strong style={{ fontSize: 20, marginBottom: 6, color: '#1c2c6b' }}>
                  企业智能知识助手
                </Text>
                <Text type="secondary" style={{ marginBottom: 28, fontSize: 14 }}>
                  基于知识库内容为你精准解答，支持 Markdown 格式输出
                </Text>
                <Space wrap style={{ maxWidth: 520, justifyContent: 'center' }}>
                  {SUGGESTIONS.map((s) => (
                    <div
                      key={s.text}
                      onClick={() => send(s.text)}
                      style={{
                        cursor: 'pointer', padding: '10px 16px',
                        background: '#fff', borderRadius: 12,
                        border: '1px solid #edf0f5',
                        display: 'flex', alignItems: 'center', gap: 8,
                        transition: 'all 0.2s', fontSize: 13,
                        boxShadow: '0 1px 3px rgba(0,0,0,0.03)',
                      }}
                      onMouseEnter={(e) => {
                        e.currentTarget.style.borderColor = '#3b5bdb';
                        e.currentTarget.style.background = 'rgba(59,91,219,0.02)';
                      }}
                      onMouseLeave={(e) => {
                        e.currentTarget.style.borderColor = '#edf0f5';
                        e.currentTarget.style.background = '#fff';
                      }}
                    >
                      <span style={{ color: '#3b5bdb', fontSize: 15 }}>{s.icon}</span>
                      {s.text}
                    </div>
                  ))}
                </Space>
              </div>
              </div>
            ) : (
              <div style={{ maxWidth: 800, margin: '0 auto', width: '100%' }}>
                {messages.map((msg, idx) => {
                  const isUser = msg.role === 'user';
                  return (
                    <div
                      key={idx}
                      style={{
                        display: 'flex', flexDirection: isUser ? 'row-reverse' : 'row',
                        gap: 10, marginBottom: 16, alignItems: 'flex-start',
                      }}
                    >
                      <Avatar
                        size={34}
                        style={{
                          flexShrink: 0,
                          background: isUser
                            ? 'linear-gradient(135deg, #0c8599, #15aabf)'
                            : 'linear-gradient(135deg, #3b5bdb, #1864ab)',
                          boxShadow: isUser
                            ? '0 2px 8px rgba(12,133,153,0.3)'
                            : '0 2px 8px rgba(59,91,219,0.3)',
                        }}
                      >
                        {isUser ? <UserOutlined /> : <RobotOutlined />}
                      </Avatar>

                      <div style={{ flex: 1, minWidth: 0, maxWidth: isUser ? '65%' : '100%' }}>
                        {/* 角色标签 */}
                        <div style={{
                          fontSize: 11, color: '#9ca3af', marginBottom: 4,
                          textAlign: isUser ? 'right' : 'left',
                          padding: isUser ? '0 4px 0 0' : '0 0 0 4px',
                        }}>
                          {isUser ? (user?.realName || user?.username || '我') : 'AI 助手'}
                        </div>

                        {/* 消息气泡 */}
                        <div style={{ position: 'relative' }}>
                          <div style={{
                            background: isUser
                              ? 'linear-gradient(135deg, #e6f4ff, #d0ebff)'
                              : '#ffffff',
                            border: isUser ? '1px solid #bae0ff' : '1px solid #edf0f5',
                            borderRadius: isUser ? '16px 4px 16px 16px' : '4px 16px 16px 16px',
                            padding: '12px 18px',
                            boxShadow: '0 1px 4px rgba(0,0,0,0.03)',
                            lineHeight: 1.8,
                          }}>
                            {isUser ? (
                              <Text style={{ whiteSpace: 'pre-wrap', fontSize: 14 }}>{msg.content}</Text>
                            ) : msg.streaming && !msg.content ? (
                              <Text type="secondary" style={{ fontStyle: 'italic' }}>思考中...</Text>
                            ) : (
                              <div className="markdown-body">
                                <ReactMarkdown
                                  remarkPlugins={[remarkGfm]}
                                  components={{
                                    h1: ({ children, ...props }) => <h2 style={{ fontSize: 18, fontWeight: 700, marginTop: 16, marginBottom: 8, color: '#1c2c6b' }} {...props}>{children}</h2>,
                                    h2: ({ children, ...props }) => <h3 style={{ fontSize: 16, fontWeight: 600, marginTop: 12, marginBottom: 6, color: '#1c2c6b' }} {...props}>{children}</h3>,
                                    h3: ({ children, ...props }) => <h4 style={{ fontSize: 14, fontWeight: 600, marginTop: 10, marginBottom: 4 }} {...props}>{children}</h4>,
                                    ul: ({ children, ...props }) => <ul style={{ paddingLeft: 20, margin: '6px 0' }} {...props}>{children}</ul>,
                                    ol: ({ children, ...props }) => <ol style={{ paddingLeft: 20, margin: '6px 0' }} {...props}>{children}</ol>,
                                    li: ({ children, ...props }) => <li style={{ marginBottom: 2 }} {...props}>{children}</li>,
                                    p: ({ children, ...props }) => <p style={{ marginBottom: 8, lineHeight: 1.8 }} {...props}>{children}</p>,
                                    code: ({ className, children, ...props }) => {
                                      const isInline = !className;
                                      return isInline
                                        ? <code style={{ background: '#f0f2f5', padding: '2px 6px', borderRadius: 4, fontSize: 13, color: '#e8590c' }} {...props}>{children}</code>
                                        : <code className={className} style={{ display: 'block', background: '#1e293b', color: '#e2e8f0', padding: '12px 16px', borderRadius: 8, fontSize: 13, overflowX: 'auto', margin: '8px 0' }} {...props}>{children}</code>;
                                    },
                                    pre: ({ children, ...props }) => <pre style={{ margin: 0 }} {...props}>{children}</pre>,
                                    blockquote: ({ children, ...props }) => (
                                      <blockquote style={{ borderLeft: '3px solid #3b5bdb', paddingLeft: 12, margin: '8px 0', color: '#6b7280', background: 'rgba(59,91,219,0.03)', borderRadius: '0 8px 8px 0', padding: '8px 14px' }} {...props}>{children}</blockquote>
                                    ),
                                    table: ({ children, ...props }) => (
                                      <div style={{ overflowX: 'auto', margin: '8px 0' }}>
                                        <table style={{ borderCollapse: 'collapse', width: '100%', fontSize: 13 }} {...props}>{children}</table>
                                      </div>
                                    ),
                                    th: ({ children, ...props }) => <th style={{ border: '1px solid #e5e7eb', padding: '8px 12px', background: '#f9fafb', fontWeight: 600, textAlign: 'left' }} {...props}>{children}</th>,
                                    td: ({ children, ...props }) => <td style={{ border: '1px solid #e5e7eb', padding: '8px 12px' }} {...props}>{children}</td>,
                                    hr: ({ ...props }) => <hr style={{ border: 'none', borderTop: '1px solid #edf0f5', margin: '12px 0' }} {...props} />,
                                    strong: ({ children, ...props }) => <strong style={{ color: '#1c2c6b' }} {...props}>{children}</strong>,
                                    a: ({ children, ...props }) => <a style={{ color: '#3b5bdb', textDecoration: 'underline' }} target="_blank" rel="noopener noreferrer" {...props}>{children}</a>,
                                  }}
                                >
                                  {msg.content}
                                </ReactMarkdown>
                                {msg.streaming && <span className="cursor-blink">▍</span>}
                              </div>
                            )}

                            {/* 引用来源 */}
                            {msg.sources && msg.sources.length > 0 && !msg.streaming && (
                              <div style={{ marginTop: 10 }}>
                                <Divider style={{ margin: '8px 0' }} />
                                <div style={{ display: 'flex', alignItems: 'center', gap: 6, marginBottom: 6 }}>
                                  <FileTextOutlined style={{ color: '#3b5bdb', fontSize: 13 }} />
                                  <Text type="secondary" style={{ fontSize: 12 }}>引用来源</Text>
                                </div>
                                <Space wrap size={4}>
                                  {msg.sources.map((s, i) => (
                                    <Tag key={i} color="blue" style={{ fontSize: 11, borderRadius: 6 }}>
                                      {s}
                                    </Tag>
                                  ))}
                                </Space>
                              </div>
                            )}
                          </div>

                          {/* 复制按钮 */}
                          {!isUser && msg.content && !msg.streaming && (
                            <Tooltip title={copiedIdx === idx ? '已复制' : '复制回答'}>
                              <Button
                                type="text"
                                size="small"
                                icon={copiedIdx === idx ? <CheckOutlined style={{ color: '#10b981' }} /> : <CopyOutlined />}
                                onClick={() => copyMessage(msg.content, idx)}
                                style={{
                                  position: 'absolute', top: 4, right: 4,
                                  opacity: 0, transition: 'opacity 0.2s',
                                }}
                                className="copy-btn-visible"
                              />
                            </Tooltip>
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })}

                {/* 加载历史中 */}
                {loadingHistory && (
                  <div style={{ textAlign: 'center', padding: 24, color: '#9ca3af' }}>
                    <ReloadOutlined spin /> 加载中...
                  </div>
                )}

                <div style={{ height: 8 }} />
              </div>
            )}
          </div>

          {/* ── 输入区 ── */}
          <div style={{ marginTop: 12 }}>
            <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
              <Input.TextArea
                placeholder={loading ? 'AI 正在回复中...' : '输入你的问题，Enter 发送，Shift+Enter 换行'}
                value={input}
                onChange={(e) => setInput(e.target.value)}
                onPressEnter={(e) => {
                  if (!e.shiftKey) {
                    e.preventDefault();
                    send(input);
                  }
                }}
                disabled={loading}
                autoSize={{ minRows: 1, maxRows: 5 }}
                style={{
                  flex: 1, borderRadius: 14,
                  padding: '10px 16px', fontSize: 14,
                  resize: 'none', border: '1px solid #e5e7eb',
                }}
              />
              {loading ? (
                <Button
                  danger
                  size="large"
                  icon={<StopOutlined />}
                  onClick={stop}
                  style={{ borderRadius: 12, height: 48, width: 80, fontWeight: 600 }}
                >
                  停止
                </Button>
              ) : (
                <Button
                  type="primary"
                  size="large"
                  icon={<SendOutlined />}
                  onClick={() => send(input)}
                  disabled={!input.trim()}
                  style={{
                    borderRadius: 12, height: 48, width: 72,
                    fontWeight: 600,
                    background: input.trim() ? 'linear-gradient(135deg, #3b5bdb, #1864ab)' : undefined,
                    border: input.trim() ? 'none' : undefined,
                    boxShadow: input.trim() ? '0 3px 12px rgba(59,91,219,0.3)' : undefined,
                  }}
                />
              )}
            </div>
            <div style={{ textAlign: 'center', marginTop: 6 }}>
              <Text type="secondary" style={{ fontSize: 11 }}>
                会话 ID: {sessionId.slice(0, 16)}… · 回答基于知识库检索，仅供参考 · AI 可能产生不准确信息
              </Text>
            </div>
          </div>
        </div>
      </div>

      {/* ── 历史对话抽屉 ── */}
      <Drawer
        title={
          <Space>
            <HistoryOutlined />
            <span>历史对话</span>
          </Space>
        }
        open={historyOpen}
        onClose={() => setHistoryOpen(false)}
        width={340}
        extra={
          <Button size="small" icon={<ReloadOutlined />} onClick={loadSessions}>刷新</Button>
        }
      >
        {sessions.length === 0 ? (
          <Empty description="暂无历史对话" style={{ marginTop: 40 }} />
        ) : (
          <List
            dataSource={sessions}
            renderItem={(sid) => (
              <div
                key={sid}
                onClick={() => loadHistory(sid)}
                style={{
                  padding: '12px 16px', borderRadius: 10, cursor: 'pointer',
                  marginBottom: 6, border: '1px solid #edf0f5',
                  background: sid === sessionId ? 'rgba(59,91,219,0.04)' : '#fff',
                  borderColor: sid === sessionId ? '#3b5bdb' : '#edf0f5',
                  transition: 'all 0.15s',
                }}
                onMouseEnter={(e) => {
                  if (sid !== sessionId) e.currentTarget.style.background = '#f9fafb';
                }}
                onMouseLeave={(e) => {
                  if (sid !== sessionId) e.currentTarget.style.background = '#fff';
                }}
              >
                <Space>
                  <RobotOutlined style={{ color: sid === sessionId ? '#3b5bdb' : '#9ca3af' }} />
                  <Text ellipsis style={{ maxWidth: 200, color: sid === sessionId ? '#3b5bdb' : '#1c2c6b' }}>
                    {sid.slice(0, 16)}...
                  </Text>
                  {sid === sessionId && <Tag color="blue" style={{ fontSize: 10 }}>当前</Tag>}
                </Space>
                <div style={{ fontSize: 11, color: '#c0c4cc', marginTop: 4 }}>
                  会话 ID
                </div>
              </div>
            )}
          />
        )}
      </Drawer>

      <style>{`
        .cursor-blink{animation:blink 1s steps(2,start) infinite;color:#3b5bdb;font-weight:600;}
        @keyframes blink{to{visibility:hidden}}
        .copy-btn-visible:hover{opacity:1!important;}
        .markdown-body { font-size: 14px; color: #374151; line-height: 1.8; }
        .markdown-body code { font-family: 'SF Mono', 'Fira Code', monospace; }
      `}</style>
    </PageContainer>
  );
}
