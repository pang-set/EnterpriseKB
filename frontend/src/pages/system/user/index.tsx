import { useRef, useState } from 'react';
import { PageContainer, ProTable, type ProColumns, type ActionType } from '@ant-design/pro-components';
import {
 Table, Button, Modal, Form, Input, Select, TreeSelect, Tag, Space, Popconfirm, message, Switch, Tooltip,
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, KeyOutlined, UserOutlined,
} from '@ant-design/icons';
import {
  getUsers, createUser, updateUser, deleteUser, resetUserPwd, assignUserRoles,
  getRoles, getDepts,
} from '@/services/auth';
import { buildTree } from '@/utils/tree';
import type { User, UserForm, Role, Dept } from '@/types';

const STATUS = [
  { value: 1, label: '正常', color: 'success' },
  { value: 0, label: '停用', color: 'error' },
];

export default function UserPage() {
  const actionRef = useRef<ActionType>(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<User | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm<UserForm>();
  const [roles, setRoles] = useState<Role[]>([]);
  const [depts, setDepts] = useState<Dept[]>([]);
  const [pwdOpen, setPwdOpen] = useState(false);
  const [pwdUser, setPwdUser] = useState<User | null>(null);
  const [pwdForm] = Form.useForm();
  const [roleOpen, setRoleOpen] = useState(false);
  const [roleUser, setRoleUser] = useState<User | null>(null);
  const [roleForm] = Form.useForm();

  const loadOptions = () => {
    getRoles().then((d) => setRoles(Array.isArray(d) ? d : [])).catch(() => {});
    getDepts().then((d) => setDepts(Array.isArray(d) ? buildTree(d as Dept[]) : [])).catch(() => {});
  };

  const openCreate = () => {
    loadOptions();
    setEditing(null);
    form.resetFields();
    setModalOpen(true);
  };

  const openEdit = (record: User) => {
    loadOptions();
    setEditing(record);
    form.setFieldsValue({
      username: record.username,
      realName: record.realName,
      deptId: record.deptId,
      email: record.email,
      phone: record.phone,
      roleIds: record.roleIds || [],
    });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      if (editing) {
        const { password, ...rest } = values;
        await updateUser(editing.id, password ? values : rest);
        message.success('更新成功');
      } else {
        await createUser(values);
        message.success('创建成功');
      }
      setModalOpen(false);
      actionRef.current?.reload();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteUser(id);
    message.success('删除成功');
    actionRef.current?.reload();
  };

  const openResetPwd = (record: User) => {
    setPwdUser(record);
    pwdForm.resetFields();
    setPwdOpen(true);
  };

  const handleResetPwd = async () => {
    const { password } = await pwdForm.validateFields();
    await resetUserPwd(pwdUser!.id, password);
    message.success('密码重置成功');
    setPwdOpen(false);
  };

  const openAssignRoles = (record: User) => {
    loadOptions();
    setRoleUser(record);
    roleForm.setFieldsValue({ roleIds: record.roleIds || [] });
    setRoleOpen(true);
  };

  const handleAssignRoles = async () => {
    const { roleIds } = await roleForm.validateFields();
    await assignUserRoles(roleUser!.id, roleIds);
    message.success('角色分配成功');
    setRoleOpen(false);
    actionRef.current?.reload();
  };

  const deptTreeData = (depts as Dept[]).map((d) => toDeptData(d));

  const columns: ProColumns<User>[] = [
    { title: '用户名', dataIndex: 'username', width: 120 },
    { title: '姓名', dataIndex: 'realName', width: 100, hideInSearch: true },
    { title: '部门', dataIndex: 'deptName', width: 110, hideInSearch: true },
    {
      title: '角色', dataIndex: 'roleNames', width: 140, hideInSearch: true,
      render: (_, r) => (r.roleNames?.length ? <Space wrap size={4}>{r.roleNames.map((n) => <Tag color="blue" key={n}>{n}</Tag>)}</Space> : <Tag>未分配</Tag>),
    },
    { title: '邮箱', dataIndex: 'email', width: 160, hideInSearch: true, ellipsis: true },
    { title: '手机', dataIndex: 'phone', width: 130, hideInSearch: true },
    {
      title: '状态', dataIndex: 'status', width: 90, valueType: 'select',
      valueEnum: { 1: { text: '正常' }, 0: { text: '停用' } },
      render: (_, r) => { const s = STATUS.find((i) => i.value === r.status) || STATUS[0]; return <Tag color={s.color}>{s.label}</Tag>; },
    },
    { title: '创建时间', dataIndex: 'createdAt', width: 170, hideInSearch: true, valueType: 'dateTime' },
    {
      title: '操作', key: 'action', width: 200, fixed: 'right', hideInSearch: true,
      render: (_, record) => (
        <Space size={4}>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => openEdit(record)}>编辑</Button>
          <Button type="link" size="small" icon={<KeyOutlined />} onClick={() => openResetPwd(record)}>重置密码</Button>
          <Button type="link" size="small" onClick={() => openAssignRoles(record)}>分配角色</Button>
          <Popconfirm title="确认删除该用户?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer header={{ title: '用户管理', extra: [<Button key="c" type="primary" icon={<PlusOutlined />} onClick={openCreate}>新建用户</Button>] }}>
      <ProTable<User>
        actionRef={actionRef}
        rowKey="id"
        columns={columns}
        scroll={{ x: 1200 }}
        search={{ labelWidth: 'auto' }}
        request={async (params) => {
          try {
            const res = await getUsers({ pageNum: params.current, pageSize: params.pageSize, username: params.username, status: params.status });
            return { data: res.records || [], total: res.total || 0, success: true };
          } catch {
            return { data: [], total: 0, success: false };
          }
        }}
      />

      {/* 新建/编辑 */}
      <Modal
        title={editing ? '编辑用户' : '新建用户'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={submitting}
        width={560}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="username" label="用户名" rules={[{ required: true, message: '请输入用户名' }]}>
            <Input prefix={<UserOutlined />} disabled={!!editing} placeholder="登录账号" />
          </Form.Item>
          <Form.Item name="realName" label="姓名">
            <Input placeholder="真实姓名" />
          </Form.Item>
          <Form.Item name="password" label={editing ? '密码(留空则不修改)' : '密码'} rules={editing ? [] : [{ required: true, message: '请输入密码' }]}>
            <Input.Password placeholder="请输入密码" />
          </Form.Item>
          <Form.Item name="deptId" label="部门">
            <TreeSelectDepts data={deptTreeData} />
          </Form.Item>
          <Form.Item name="email" label="邮箱" rules={[{ type: 'email', message: '邮箱格式不正确' }]}>
            <Input placeholder="邮箱地址" />
          </Form.Item>
          <Form.Item name="phone" label="手机号">
            <Input placeholder="手机号码" />
          </Form.Item>
          <Form.Item name="roleIds" label="角色">
            <Select mode="multiple" allowClear placeholder="分配角色" options={roles.map((r) => ({ label: r.name, value: r.id }))} />
          </Form.Item>
        </Form>
      </Modal>

      {/* 重置密码 */}
      <Modal
        title={`重置密码 - ${pwdUser?.username || ''}`}
        open={pwdOpen}
        onCancel={() => setPwdOpen(false)}
        onOk={handleResetPwd}
        destroyOnClose
      >
        <Form form={pwdForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="password" label="新密码" rules={[{ required: true, message: '请输入新密码' }, { min: 6, message: '密码至少6位' }]}>
            <Input.Password placeholder="请输入新密码" />
          </Form.Item>
          <Form.Item name="confirm" label="确认密码" dependencies={['password']} rules={[
            { required: true, message: '请确认密码' },
            ({ getFieldValue }) => ({ validator(_, value) { return !value || getFieldValue('password') === value ? Promise.resolve() : Promise.reject(new Error('两次密码不一致')); } }),
          ]}>
            <Input.Password placeholder="请再次输入密码" />
          </Form.Item>
        </Form>
      </Modal>

      {/* 分配角色 */}
      <Modal
        title={`分配角色 - ${roleUser?.username || ''}`}
        open={roleOpen}
        onCancel={() => setRoleOpen(false)}
        onOk={handleAssignRoles}
        destroyOnClose
      >
        <Form form={roleForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="roleIds" label="角色" rules={[{ required: true, message: '请选择角色' }]}>
            <Select mode="multiple" allowClear placeholder="选择角色" options={roles.map((r) => ({ label: r.name, value: r.id }))} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}

function toDeptData(d: Dept): { title: string; value: number; key: number; children?: any[] } {
  return {
    title: d.name,
    value: d.id,
    key: d.id,
    children: d.children?.map(toDeptData),
  };
}

function TreeSelectDepts({ data }: { data: { title: string; value: number; key: number; children?: any[] }[] }) {
  return <TreeSelect treeData={data} treeDefaultExpandAll placeholder="选择部门" allowClear treeLine style={{ width: '100%' }} />;
}
