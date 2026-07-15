import { useEffect, useState, useCallback } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import {
  Table, Button, Modal, Form, Input, InputNumber, Select, TreeSelect, Tag, Space, Popconfirm, message, Card,
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined } from '@ant-design/icons';
import { getDepts, createDept, updateDept, deleteDept } from '@/services/auth';
import { buildTree } from '@/utils/tree';
import type { Dept } from '@/types';

export default function DeptPage() {
  const [tree, setTree] = useState<Dept[]>([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<Dept | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm();

  const load = useCallback(async () => {
    setLoading(true);
    try {
      const data = await getDepts();
      setTree(Array.isArray(data) ? buildTree(data as Dept[]) : []);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { load(); }, [load]);

  const openCreate = (parentId?: number) => {
    setEditing(null);
    form.resetFields();
    form.setFieldsValue({ parentId: parentId ?? 0, sort: 0, status: 1 });
    setModalOpen(true);
  };

  const openEdit = (record: Dept) => {
    setEditing(record);
    form.setFieldsValue({ name: record.name, parentId: record.parentId, sort: record.sort, leader: record.leader, status: record.status });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      if (editing) {
        await updateDept(editing.id, values);
        message.success('更新成功');
      } else {
        await createDept(values);
        message.success('创建成功');
      }
      setModalOpen(false);
      load();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteDept(id);
    message.success('删除成功');
    load();
  };

  const treeData = (depts: Dept[]): Dept[] => (Array.isArray(depts) ? depts : []).map((d) => ({ ...d, children: d.children ? treeData(d.children) : undefined }));

  const columns = [
    { title: '部门名称', dataIndex: 'name', width: 220 },
    { title: '排序', dataIndex: 'sort', width: 80, align: 'center' as const },
    { title: '负责人', dataIndex: 'leader', width: 120 },
    { title: '状态', dataIndex: 'status', width: 90, render: (_: unknown, r: Dept) => <Tag color={r.status === 1 ? 'success' : 'error'}>{r.status === 1 ? '正常' : '停用'}</Tag> },
    { title: '创建时间', dataIndex: 'createdAt', width: 170 },
    {
      title: '操作', key: 'action', width: 200,
      render: (_: unknown, record: Dept) => (
        <Space>
          <Button type="link" size="small" icon={<PlusOutlined />} onClick={() => openCreate(record.id)}>新增</Button>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => openEdit(record)}>编辑</Button>
          <Popconfirm title="确认删除该部门?" onConfirm={() => handleDelete(record.id)}>
            <Button type="link" size="small" danger icon={<DeleteOutlined />}>删除</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer header={{ title: '部门管理', extra: [<Button key="c" type="primary" icon={<PlusOutlined />} onClick={() => openCreate(0)}>新建部门</Button>] }}>
      <Card style={{ borderRadius: 12 }}>
        <Table<Dept>
          rowKey="id"
          loading={loading}
          columns={columns}
          dataSource={treeData(tree)}
          pagination={false}
          scroll={{ x: 900 }}
        />
      </Card>

      <Modal
        title={editing ? '编辑部门' : '新建部门'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={submitting}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="parentId" label="上级部门">
            <TreeSelect
              treeDefaultExpandAll
              treeLine
              treeData={[{ title: '无(顶级)', value: 0 }, ...tree.map(toOption)] as any}
            />
          </Form.Item>
          <Form.Item name="name" label="部门名称" rules={[{ required: true, message: '请输入部门名称' }]}>
            <Input placeholder="请输入部门名称" />
          </Form.Item>
          <Form.Item name="leader" label="负责人">
            <Input placeholder="负责人姓名" />
          </Form.Item>
          <Form.Item name="sort" label="排序">
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="status" label="状态">
            <Select options={[{ value: 1, label: '正常' }, { value: 0, label: '停用' }]} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}

function toOption(d: Dept): { title: string; value: number; key: number; children?: any[] } {
  return { title: d.name, value: d.id, key: d.id, children: d.children?.map(toOption) };
}
