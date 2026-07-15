import { useEffect, useState, useCallback } from 'react';
import { PageContainer, ProCard } from '@ant-design/pro-components';
import {
  Card, Row, Col, Button, Modal, Form, Input, Select, Tag, Space, Dropdown,
  message, Popconfirm, Empty, Spin, Typography, Avatar, Tooltip,
} from 'antd';
import {
  PlusOutlined, AppstoreOutlined, EditOutlined, DeleteOutlined,
  TeamOutlined, LockOutlined, GlobalOutlined, EllipsisOutlined, UserOutlined,
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import {
  getWorkspaces, createWorkspace, updateWorkspace, deleteWorkspace, addWorkspaceMember,
} from '@/services/kb';
import { getUsers } from '@/services/auth';
import type { Workspace, WorkspaceForm } from '@/types';

const { Paragraph, Text } = Typography;

const VISIBILITY = [
  { value: 1, label: '公开', icon: <GlobalOutlined />, color: 'green' },
  { value: 2, label: '私有', icon: <LockOutlined />, color: 'orange' },
];
const MEMBER_ROLE = [
  { value: 2, label: '编辑者' },
  { value: 3, label: '查看者' },
];

export default function WorkspacePage() {
  const [list, setList] = useState<Workspace[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Workspace | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm<WorkspaceForm>();
  const [memberOpen, setMemberOpen] = useState(false);
  const [currentWs, setCurrentWs] = useState<Workspace | null>(null);
  const navigate = useNavigate();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const data = await getWorkspaces();
      setList(Array.isArray(data) ? data : []);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const openCreate = () => {
    setEditing(null);
    form.resetFields();
    form.setFieldsValue({ visibility: 1 });
    setModalOpen(true);
  };

  const openEdit = (ws: Workspace) => {
    setEditing(ws);
    form.setFieldsValue({
      name: ws.name,
      description: ws.description,
      visibility: ws.visibility,
    });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      if (editing) {
        await updateWorkspace(editing.id, values);
        message.success('更新成功');
      } else {
        await createWorkspace(values);
        message.success('创建成功');
      }
      setModalOpen(false);
      load();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteWorkspace(id);
    message.success('删除成功');
    load();
  };

  const visInfo = (v: number) => VISIBILITY.find((i) => i.value === v) || VISIBILITY[0];

  return (
    <PageContainer
      header={{ title: '知识空间', extra: [<Button key="create" type="primary" icon={<PlusOutlined />} onClick={openCreate}>新建空间</Button>] }}
    >
      <Spin spinning={loading}>
        {list.length === 0 && !loading ? (
          <Empty description="暂无知识空间" style={{ marginTop: 60 }}>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate}>立即创建</Button>
          </Empty>
        ) : (
          <Row gutter={[16, 16]}>
            {list.map((ws) => {
              const vi = visInfo(ws.visibility);
              return (
                <Col xs={24} sm={12} lg={8} xl={6} key={ws.id}>
                  <Card
                    hoverable
                    style={{ borderRadius: 12, height: '100%', borderColor: '#eef0f5' }}
                    actions={[
                      <Tooltip title="成员" key="member">
                        <TeamOutlined onClick={() => { setCurrentWs(ws); setMemberOpen(true); }} />
                      </Tooltip>,
                      <Tooltip title="编辑" key="edit"><EditOutlined onClick={() => openEdit(ws)} /></Tooltip>,
                      <Popconfirm
                        key="del"
                        title="确认删除该知识空间?"
                        description="空间下所有文档将一并删除"
                        onConfirm={() => handleDelete(ws.id)}
                      >
                        <DeleteOutlined style={{ color: '#ff4d4f' }} />
                      </Popconfirm>,
                    ]}
                  >
                    <div onClick={() => navigate(`/knowledge/document?workspaceId=${ws.id}`)} style={{ cursor: 'pointer' }}>
                      <Space align="start" size={12} style={{ width: '100%' }}>
                        <Avatar shape="square" size={44} style={{ background: '#3b5bdb', flexShrink: 0 }}>
                          <AppstoreOutlined />
                        </Avatar>
                        <div style={{ flex: 1, minWidth: 0 }}>
                          <Space size={6} style={{ width: '100%' }}>
                            <Text strong ellipsis style={{ fontSize: 15 }}>{ws.name}</Text>
                            <Tag color={vi.color} style={{ marginInlineStart: 0 }}>{vi.icon} {vi.label}</Tag>
                          </Space>
                          <Paragraph type="secondary" ellipsis={{ rows: 2 }} style={{ fontSize: 12, marginTop: 6, marginBottom: 0, minHeight: 34 }}>
                            {ws.description || '暂无描述'}
                          </Paragraph>
                        </div>
                      </Space>
                      <Row gutter={16} style={{ marginTop: 16, textAlign: 'center' }}>
                        <Col span={8}>
                          <div style={{ fontSize: 18, fontWeight: 700, color: '#1c2c6b' }}>{ws.docCount ?? 0}</div>
                          <Text type="secondary" style={{ fontSize: 12 }}>文档</Text>
                        </Col>
                        <Col span={8}>
                          <div style={{ fontSize: 18, fontWeight: 700, color: '#0c8599' }}>{ws.memberCount ?? 0}</div>
                          <Text type="secondary" style={{ fontSize: 12 }}>成员</Text>
                        </Col>
                        <Col span={8}>
                          <div style={{ fontSize: 12, fontWeight: 600, color: '#666', paddingTop: 4 }}>拥有者</div>
                          <Text type="secondary" style={{ fontSize: 12 }}>{ws.ownerName || '—'}</Text>
                        </Col>
                      </Row>
                    </div>
                  </Card>
                </Col>
              );
            })}
          </Row>
        )}
      </Spin>

      {/* 新建/编辑弹窗 */}
      <Modal
        title={editing ? '编辑知识空间' : '新建知识空间'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={submitting}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="name" label="空间名称" rules={[{ required: true, message: '请输入空间名称' }]}>
            <Input placeholder="请输入空间名称" maxLength={100} />
          </Form.Item>
          <Form.Item name="description" label="描述">
            <Input.TextArea placeholder="请输入描述" rows={3} maxLength={500} />
          </Form.Item>
          <Form.Item name="visibility" label="可见性" rules={[{ required: true }]}>
            <Select options={VISIBILITY.map((v) => ({ value: v.value, label: `${v.label}` }))} />
          </Form.Item>
        </Form>
      </Modal>

      <MemberModal
        open={memberOpen}
        workspace={currentWs}
        onClose={() => setMemberOpen(false)}
      />
    </PageContainer>
  );
}

function MemberModal({ open, workspace, onClose }: { open: boolean; workspace: Workspace | null; onClose: () => void }) {
  const [form] = Form.useForm();
  const [userOptions, setUserOptions] = useState<{ label: string; value: number }[]>([]);
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (open) {
      getUsers({ pageNum: 1, pageSize: 200, status: 1 })
        .then((res) => {
          setUserOptions((res.records || []).map((u) => ({ label: `${u.realName || u.username} (${u.username})`, value: u.id })));
        })
        .catch(() => {});
      form.resetFields();
      form.setFieldsValue({ role: 3 });
    }
  }, [open, form]);

  const handleAdd = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      await addWorkspaceMember(workspace!.id, values.userId, values.role);
      message.success('添加成员成功');
      form.resetFields();
      form.setFieldsValue({ role: 3 });
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      title={`成员管理 - ${workspace?.name || ''}`}
      open={open}
      onCancel={onClose}
      footer={null}
      destroyOnClose
    >
      <Form form={form} layout="inline" style={{ marginBottom: 16, marginTop: 8 }}>
        <Form.Item name="userId" label="用户" rules={[{ required: true, message: '请选择用户' }]}>
          <Select showSearch style={{ width: 220 }} options={userOptions} placeholder="选择用户" optionFilterProp="label" />
        </Form.Item>
        <Form.Item name="role" label="角色" rules={[{ required: true }]}>
          <Select style={{ width: 110 }} options={MEMBER_ROLE} />
        </Form.Item>
        <Form.Item>
          <Button type="primary" loading={submitting} onClick={handleAdd}>添加</Button>
        </Form.Item>
      </Form>
      <Text type="secondary" style={{ fontSize: 12 }}>
        提示:添加成员后,该用户即可在此知识空间内查看或编辑文档。
      </Text>
    </Modal>
  );
}
