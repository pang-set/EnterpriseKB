import { useEffect, useState, useCallback } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import {
  Table, Button, Modal, Form, Input, InputNumber, Select, TreeSelect, Tag, Space, Popconfirm, message, Card, Tooltip,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, FolderOutlined, MenuOutlined, LinkOutlined,
} from '@ant-design/icons';
import { getMenus, createMenu, updateMenu, deleteMenu } from '@/services/auth';
import { buildTree } from '@/utils/tree';
import * as Icons from '@ant-design/icons';
import type { Menu } from '@/types';

const MENU_TYPE = [
  { value: 0, label: '目录', color: 'blue', icon: <FolderOutlined /> },
  { value: 1, label: '菜单', color: 'green', icon: <MenuOutlined /> },
  { value: 2, label: '按钮', color: 'orange', icon: <LinkOutlined /> },
];

// 将字符串图标名渲染为图标组件
function renderIcon(name?: string) {
  if (!name || name === '#') return <MenuOutlined style={{ color: '#999' }} />;
  const IconComp = (Icons as unknown as Record<string, React.ComponentType<{ style?: React.CSSProperties }>>)[name];
  return IconComp ? <IconComp style={{ color: '#3b5bdb' }} /> : <MenuOutlined style={{ color: '#999' }} />;
}

export default function MenuPage() {
  const [tree, setTree] = useState<Menu[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Menu | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const data = await getMenus();
      setTree(Array.isArray(data) ? buildTree(data as Menu[]) : []);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const openCreate = (parentId?: number, type = 1) => {
    setEditing(null);
    form.resetFields();
    form.setFieldsValue({ parentId: parentId ?? 0, type, sort: 0, visible: 1, status: 1, icon: '#' });
    setModalOpen(true);
  };

  const openEdit = (record: Menu) => {
    setEditing(record);
    form.setFieldsValue({ ...record });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      if (editing) {
        await updateMenu(editing.id, values);
        message.success('更新成功');
      } else {
        await createMenu(values);
        message.success('创建成功');
      }
      setModalOpen(false);
      load();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteMenu(id);
    message.success('删除成功');
    load();
  };

  const columns = [
    { title: '菜单名称', dataIndex: 'name', width: 200, render: (name: string, r: Menu) => <Space><Tooltip title={r.icon}>{renderIcon(r.icon)}</Tooltip><span>{name}</span></Space> },
    { title: '类型', dataIndex: 'type', width: 90, render: (v: number) => { const t = MENU_TYPE.find((i) => i.value === v) || MENU_TYPE[1]; return <Tag color={t.color}>{t.icon} {t.label}</Tag>; } },
    { title: '路由地址', dataIndex: 'path', width: 180, ellipsis: true },
    { title: '组件', dataIndex: 'component', width: 160, ellipsis: true },
    { title: '权限标识', dataIndex: 'perms', width: 160, render: (v?: string) => v ? <Tag>{v}</Tag> : '—' },
    { title: '排序', dataIndex: 'sort', width: 70, align: 'center' as const },
    { title: '可见', dataIndex: 'visible', width: 80, render: (v: number) => <Tag color={v === 1 ? 'success' : 'default'}>{v === 1 ? '是' : '否'}</Tag> },
    { title: '状态', dataIndex: 'status', width: 80, render: (v: number) => <Tag color={v === 1 ? 'success' : 'error'}>{v === 1 ? '正常' : '停用'}</Tag> },
    {
      title: '操作', key: 'action', width: 200,
      render: (_: unknown, record: Menu) => (
        <Space>
          <Button type="link" size="small" icon={<PlusOutlined />} onClick={() => openCreate(record.id)}>新增</Button>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => openEdit(record)}>编辑</Button>
          <Popconfirm title="确认删除该菜单?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer header={{ title: '菜单管理', extra: [<Button key="c" type="primary" icon={<PlusOutlined />} onClick={() => openCreate(0, 0)}>新建目录</Button>] }}>
      <Card style={{ borderRadius: 12 }}>
        <Table<Menu>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={tree}
          pagination={false}
          scroll={{ x: 1200 }}
        />
      </Card>

      <Modal
        title={editing ? '编辑菜单' : '新建菜单'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={submitting}
        width={640}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="parentId" label="上级菜单">
            <TreeSelect treeDefaultExpandAll treeLine treeData={[{ title: '无(根目录)', value: 0 }, ...tree.map(toOption)] as any} />
          </Form.Item>
          <Form.Item name="type" label="菜单类型" rules={[{ required: true }]}>
            <Select options={MENU_TYPE.map((t) => ({ value: t.value, label: t.label }))} />
          </Form.Item>
          <Form.Item name="name" label="菜单名称" rules={[{ required: true, message: '请输入菜单名称' }]}>
            <Input placeholder="请输入菜单名称" />
          </Form.Item>
          <Form.Item name="icon" label="图标">
            <Input placeholder="如:DashboardOutlined" />
          </Form.Item>
          <Form.Item name="path" label="路由地址">
            <Input placeholder="如:/system/user" />
          </Form.Item>
          <Form.Item name="component" label="组件路径">
            <Input placeholder="如:system/User" />
          </Form.Item>
          <Form.Item name="perms" label="权限标识">
            <Input placeholder="如:system:user:list" />
          </Form.Item>
          <Space size={24}>
            <Form.Item name="sort" label="排序">
              <InputNumber min={0} style={{ width: 120 }} />
            </Form.Item>
            <Form.Item name="visible" label="是否可见">
              <Select options={[{ value: 1, label: '是' }, { value: 0, label: '否' }]} style={{ width: 120 }} />
            </Form.Item>
            <Form.Item name="status" label="状态">
              <Select options={[{ value: 1, label: '正常' }, { value: 0, label: '停用' }]} style={{ width: 120 }} />
            </Form.Item>
          </Space>
        </Form>
      </Modal>
    </PageContainer>
  );
}

function toOption(m: Menu): { title: string; value: number; key: number; children?: any[] } {
  return { title: m.name, value: m.id, key: m.id, children: m.children?.map(toOption) };
}
