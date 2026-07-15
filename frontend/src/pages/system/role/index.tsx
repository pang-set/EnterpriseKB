import { useEffect, useRef, useState } from 'react';
import { PageContainer, ProTable, type ProColumns, type ActionType } from '@ant-design/pro-components';
import {
  Button, Modal, Form, Input, InputNumber, Select, Tag, Space, Popconfirm, message, Tree,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SafetyOutlined } from '@ant-design/icons';
import {
  getRoles, createRole, updateRole, deleteRole, getRoleMenus, getMenuTree,
} from '@/services/auth';
import type { Role, RoleForm, Menu } from '@/types';

const DATA_SCOPE = [
  { value: 1, label: '全部数据' },
  { value: 2, label: '本部门数据' },
  { value: 3, label: '本部门及以下' },
  { value: 4, label: '仅本人数据' },
];

function toMenuTreeData(menus: Menu[]): any[] {
  if (!Array.isArray(menus)) return [];
  return menus.map((m) => ({
    title: m.name,
    value: m.id,
    key: m.id,
    children: m.children ? toMenuTreeData(m.children) : undefined,
  }));
}

export default function RolePage() {
  const actionRef = useRef<ActionType>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Role | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm<RoleForm>();
  const [menuTree, setMenuTree] = useState<Menu[]>([]);
  const [checkedMenus, setCheckedMenus] = useState<number[]>([]);

  useEffect(() => {
    getMenuTree().then((d) => setMenuTree(Array.isArray(d) ? d : [])).catch(() => {});
  }, []);

  const openCreate = () => {
    setEditing(null);
    form.resetFields();
    form.setFieldsValue({ dataScope: 1, sort: 0 });
    setCheckedMenus([]);
    setModalOpen(true);
  };

  const openEdit = async (record: Role) => {
    setEditing(record);
    form.setFieldsValue({
      name: record.name,
      code: record.code,
      dataScope: record.dataScope,
      sort: record.sort,
    });
    setModalOpen(true);
    try {
      const ids = await getRoleMenus(record.id);
      setCheckedMenus(Array.isArray(ids) ? ids : []);
    } catch {
      setCheckedMenus([]);
    }
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      const payload = { ...values, menuIds: checkedMenus };
      if (editing) {
        await updateRole(editing.id, payload);
        message.success('更新成功');
      } else {
        await createRole(payload);
        message.success('创建成功');
      }
      setModalOpen(false);
      actionRef.current?.reload();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteRole(id);
    message.success('删除成功');
    actionRef.current?.reload();
  };

  const columns: ProColumns<Role>[] = [
    { title: '角色名称', dataIndex: 'name', width: 140 },
    { title: '角色编码', dataIndex: 'code', width: 140, render: (_, r) => <Tag color="blue">{r.code}</Tag> },
    {
      title: '数据范围', dataIndex: 'dataScope', width: 140, hideInSearch: true,
      render: (_, r) => DATA_SCOPE.find((i) => i.value === r.dataScope)?.label || '—',
    },
    { title: '排序', dataIndex: 'sort', width: 80, hideInSearch: true, align: 'center' },
    {
      title: '状态', dataIndex: 'status', width: 90, hideInSearch: true,
      render: (_, r) => <Tag color={r.status === 1 ? 'success' : 'error'}>{r.status === 1 ? '正常' : '停用'}</Tag>,
    },
    { title: '创建时间', dataIndex: 'createdAt', width: 170, hideInSearch: true, valueType: 'dateTime' },
    {
      title: '操作', key: 'action', width: 160, fixed: 'right', hideInSearch: true,
      render: (_, record) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => openEdit(record)}>编辑</Button>
          <Popconfirm title="确认删除该角色?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer header={{ title: '角色管理', extra: [<Button key="c" type="primary" icon={<PlusOutlined />} onClick={openCreate}>新建角色</Button>] }}>
      <ProTable<Role>
        actionRef={actionRef}
        rowKey="id"
        columns={columns}
        scroll={{ x: 900 }}
        search={false}
        request={async () => {
          try {
            const data = await getRoles();
            return { data: Array.isArray(data) ? data : [], total: data?.length || 0, success: true };
          } catch {
            return { data: [], total: 0, success: false };
          }
        }}
      />

      <Modal
        title={editing ? '编辑角色' : '新建角色'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={submitting}
        width={620}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="name" label="角色名称" rules={[{ required: true, message: '请输入角色名称' }]}>
            <Input placeholder="如:普通用户" />
          </Form.Item>
          <Form.Item name="code" label="角色编码" rules={[{ required: true, message: '请输入角色编码' }]}>
            <Input placeholder="如:user" disabled={!!editing} />
          </Form.Item>
          <Space size={24}>
            <Form.Item name="dataScope" label="数据范围" rules={[{ required: true }]}>
              <Select options={DATA_SCOPE} style={{ width: 180 }} />
            </Form.Item>
            <Form.Item name="sort" label="排序">
              <InputNumber min={0} style={{ width: 120 }} />
            </Form.Item>
          </Space>
          <Form.Item label={<Space><SafetyOutlined /> 菜单权限</Space>}>
            <div style={{ border: '1px solid #f0f0f0', borderRadius: 8, padding: 12, maxHeight: 280, overflow: 'auto' }}>
              <Tree
                checkable
                defaultExpandAll
                treeData={toMenuTreeData(menuTree)}
                checkedKeys={checkedMenus}
                onCheck={(keys) => setCheckedMenus((Array.isArray(keys) ? keys : (keys as { checked: number[] }).checked) as number[])}
              />
            </div>
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}
