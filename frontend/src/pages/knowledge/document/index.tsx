import { useEffect, useState, useMemo, useCallback, useRef } from 'react';
import { PageContainer, ProTable, type ProColumns, type ActionType } from '@ant-design/pro-components';
import {
  Row, Col, Button, Tree, Input, Modal, Form, Select, Drawer, Space, Tag, Typography,
  message, Popconfirm, Upload, Dropdown, Tooltip, Empty, Card, Divider, InputNumber,
} from 'antd';
import type { DataNode } from 'antd/es/tree';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, UploadOutlined, FileTextOutlined,
  FolderOutlined, FolderAddOutlined, StarOutlined, StarFilled, LikeOutlined,
  HistoryOutlined, CloudUploadOutlined, EllipsisOutlined, EyeOutlined, SendOutlined,
} from '@ant-design/icons';
import { useSearchParams } from 'react-router-dom';
import {
  getDocuments, createDocument, updateDocument, deleteDocument, uploadDocument,
  getDocVersions, publishDocument, favoriteDocument, likeDocument,
  getCategories, createCategory, updateCategory, deleteCategory,
  getWorkspaces,
} from '@/services/kb';
import type { Document, Category, Workspace, DocVersion, DocumentForm } from '@/types';

const { Title, Text, Paragraph } = Typography;

const DOC_STATUS = [
  { value: 0, label: '草稿', color: 'default' },
  { value: 1, label: '已发布', color: 'success' },
];
const VEC_STATUS = [
  { value: 0, label: '未处理', color: 'default' },
  { value: 1, label: '处理中', color: 'processing' },
  { value: 2, label: '已向量化', color: 'success' },
  { value: 3, label: '失败', color: 'error' },
];

function buildTree(list: Category[]): Category[] {
  const map = new Map<number, Category>();
  list.forEach((c) => map.set(c.id, { ...c, children: [] }));
  const roots: Category[] = [];
  map.forEach((node) => {
    if (node.parentId && map.has(node.parentId)) {
      map.get(node.parentId)!.children!.push(node);
    } else {
      roots.push(node);
    }
  });
  // 清理空 children
  const clean = (nodes: Category[]) => {
    nodes.forEach((n) => {
      if (n.children && n.children.length === 0) delete n.children;
      else if (n.children) clean(n.children);
    });
  };
  clean(roots);
  return roots;
}

function toDataNode(nodes: Category[]): DataNode[] {
  return nodes.map((n) => ({
    key: n.id,
    title: n.name,
    children: n.children ? toDataNode(n.children) : undefined,
  }));
}

export default function DocumentPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const actionRef = useRef<ActionType>(null);
  const [workspaces, setWorkspaces] = useState<Workspace[]>([]);
  const [workspaceId, setWorkspaceId] = useState<number | undefined>(() => {
    const v = searchParams.get('workspaceId');
    return v ? Number(v) : undefined;
  });
  const [categories, setCategories] = useState<Category[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<number | undefined>();
  const [editOpen, setEditOpen] = useState(false);
  const [editing, setEditing] = useState<Document | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [form] = Form.useForm<DocumentForm>();
  const [detailOpen, setDetailOpen] = useState(false);
  const [current, setCurrent] = useState<Document | null>(null);
  const [versions, setVersions] = useState<DocVersion[]>([]);
  const [uploadOpen, setUploadOpen] = useState(false);

  // 分类管理
  const [catModalOpen, setCatModalOpen] = useState(false);
  const [editingCat, setEditingCat] = useState<Category | null>(null);
  const [catParentId, setCatParentId] = useState<number | undefined>();
  const [catForm] = Form.useForm();

  // 加载知识空间
  useEffect(() => {
    getWorkspaces().then((data) => {
      const list = Array.isArray(data) ? data : [];
      setWorkspaces(list);
      if (!workspaceId && list.length) {
        setWorkspaceId(list[0].id);
      }
    });
  }, []);

  // 加载分类
  const loadCategories = useCallback(async () => {
    if (!workspaceId) return;
    try {
      const data = await getCategories(workspaceId);
      setCategories(Array.isArray(data) ? buildTree(data) : []);
    } catch {
      setCategories([]);
    }
  }, [workspaceId]);

  useEffect(() => {
    loadCategories();
    setSelectedCategory(undefined);
  }, [loadCategories]);

  // 同步 URL
  useEffect(() => {
    if (workspaceId) {
      setSearchParams({ workspaceId: String(workspaceId) }, { replace: true });
    }
  }, [workspaceId, setSearchParams]);

  const categoryTree = useMemo(() => toDataNode(categories), [categories]);
  const flatCategories = useMemo(() => {
    const flat: { label: string; value: number }[] = [];
    const walk = (nodes: Category[], prefix: string) => {
      nodes.forEach((n) => {
        flat.push({ label: prefix + n.name, value: n.id });
        if (n.children) walk(n.children, prefix + '— ');
      });
    };
    walk(categories, '');
    return flat;
  }, [categories]);

  const reloadTable = () => actionRef.current?.reload();

  // ===== 文档 CRUD =====
  const openCreate = () => {
    setEditing(null);
    form.resetFields();
    form.setFieldsValue({ workspaceId, categoryId: selectedCategory });
    setEditOpen(true);
  };

  const openEdit = (doc: Document) => {
    setEditing(doc);
    form.setFieldsValue({
      workspaceId: doc.workspaceId,
      categoryId: doc.categoryId,
      title: doc.title,
      content: doc.content,
    });
    setEditOpen(true);
  };

  const handleSubmit = async () => {
    const values = await form.validateFields();
    setSubmitting(true);
    try {
      if (editing) {
        await updateDocument(editing.id, values);
        message.success('更新成功');
      } else {
        await createDocument(values);
        message.success('创建成功');
      }
      setEditOpen(false);
      reloadTable();
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteDocument(id);
    message.success('删除成功');
    reloadTable();
  };

  const openDetail = async (doc: Document) => {
    setCurrent(doc);
    setDetailOpen(true);
    try {
      const v = await getDocVersions(doc.id);
      setVersions(Array.isArray(v) ? v : []);
    } catch {
      setVersions([]);
    }
  };

  const handlePublish = async (doc: Document) => {
    await publishDocument(doc.id);
    message.success('发布成功');
    reloadTable();
    if (current?.id === doc.id) setCurrent({ ...doc, status: 1 });
  };

  const handleFavorite = async (doc: Document) => {
    await favoriteDocument(doc.id);
    reloadTable();
    if (current?.id === doc.id) setCurrent({ ...doc, favorited: !doc.favorited });
  };

  const handleLike = async (doc: Document) => {
    await likeDocument(doc.id);
    reloadTable();
    if (current?.id === doc.id) setCurrent({ ...doc, likeCount: doc.likeCount + 1 });
  };

  // ===== 分类 CRUD =====
  const openCatCreate = (parentId?: number) => {
    setEditingCat(null);
    setCatParentId(parentId);
    catForm.resetFields();
    catForm.setFieldsValue({ parentId: parentId ?? 0, sort: 0 });
    setCatModalOpen(true);
  };

  const openCatEdit = (cat: Category) => {
    setEditingCat(cat);
    catForm.setFieldsValue({ name: cat.name, sort: cat.sort, parentId: cat.parentId });
    setCatModalOpen(true);
  };

  const handleCatSubmit = async () => {
    const values = await catForm.validateFields();
    if (editingCat) {
      await updateCategory(editingCat.id, values);
      message.success('更新成功');
    } else {
      await createCategory({ ...values, workspaceId });
      message.success('创建成功');
    }
    setCatModalOpen(false);
    loadCategories();
  };

  const handleCatDelete = async (id: number) => {
    await deleteCategory(id);
    message.success('删除成功');
    loadCategories();
  };

  const findCategoryName = (id?: number) => flatCategories.find((c) => c.value === id)?.label || '未分类';

  const columns: ProColumns<Document>[] = [
    {
      title: '标题',
      dataIndex: 'title',
      ellipsis: true,
      width: 280,
      render: (_, record) => (
        <Space>
          <FileTextOutlined style={{ color: '#3b5bdb' }} />
          <a onClick={() => openDetail(record)}>{record.title}</a>
        </Space>
      ),
    },
    { title: '分类', dataIndex: 'categoryId', width: 140, hideInSearch: true, render: (_, r) => <Tag>{findCategoryName(r.categoryId)}</Tag> },
    { title: '作者', dataIndex: 'authorName', width: 100, hideInSearch: true },
    {
      title: '状态', dataIndex: 'status', width: 90, hideInSearch: true,
      render: (_, r) => { const s = DOC_STATUS.find((i) => i.value === r.status) || DOC_STATUS[0]; return <Tag color={s.color}>{s.label}</Tag>; },
    },
    {
      title: '向量化', dataIndex: 'vectorStatus', width: 100, hideInSearch: true,
      render: (_, r) => { const s = VEC_STATUS.find((i) => i.value === r.vectorStatus) || VEC_STATUS[0]; return <Tag color={s.color}>{s.label}</Tag>; },
    },
    { title: '浏览', dataIndex: 'viewCount', width: 80, hideInSearch: true, align: 'center' },
    { title: '版本', dataIndex: 'version', width: 70, hideInSearch: true, align: 'center' },
    { title: '更新时间', dataIndex: 'updatedAt', width: 170, hideInSearch: true, valueType: 'dateTime' },
    {
      title: '操作', key: 'action', width: 120, fixed: 'right', hideInSearch: true,
      render: (_, record) => (
        <Space size={4}>
          <Tooltip title="详情"><Button type="text" size="small" icon={<EyeOutlined />} onClick={() => openDetail(record)} /></Tooltip>
          <Tooltip title="编辑"><Button type="text" size="small" icon={<EditOutlined />} onClick={() => openEdit(record)} /></Tooltip>
          <Popconfirm title="确认删除该文档?" onConfirm={() => handleDelete(record.id)}>
            <Button type="text" size="small" danger icon={<DeleteOutlined />} />
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <PageContainer
      header={{
        title: '文档管理',
        extra: [
          <Button key="upload" icon={<CloudUploadOutlined />} onClick={() => setUploadOpen(true)}>上传文档</Button>,
          <Button key="create" type="primary" icon={<PlusOutlined />} onClick={openCreate}>新建文档</Button>,
        ],
      }}
    >
      <Row gutter={16}>
        {/* 分类树 */}
        <Col xs={24} lg={5}>
          <Card
            size="small"
            title={<Space><FolderOutlined /> 分类</Space>}
            extra={
              <Dropdown
                menu={{
                  items: [
                    { key: 'root', label: '新建根分类', icon: <FolderAddOutlined />, onClick: () => openCatCreate(undefined) },
                  ],
                }}
              >
                <Button type="text" size="small" icon={<PlusOutlined />} />
              </Dropdown>
            }
            style={{ borderRadius: 10 }}
          >
            <Tree
              treeData={[
                { key: '__all__', title: <Text strong>全部文档</Text> },
                ...categoryTree.map((n) => ({
                  ...n,
                  title: (
                    <Dropdown
                      trigger={['contextMenu']}
                      menu={{
                        items: [
                          { key: 'add', label: '新建子分类', icon: <FolderAddOutlined />, onClick: () => openCatCreate(Number(n.key)) },
                          { key: 'edit', label: '编辑', icon: <EditOutlined />, onClick: () => openCatEdit(categories.find((c) => c.id === Number(n.key))!) },
                          { key: 'del', label: '删除', icon: <DeleteOutlined />, danger: true, onClick: () => handleCatDelete(Number(n.key)) },
                        ],
                      }}
                    >
                      <span>{n.title as React.ReactNode}</span>
                    </Dropdown>
                  ),
                })),
              ]}
              selectedKeys={selectedCategory ? [String(selectedCategory)] : ['__all__']}
              onSelect={(keys) => {
                const k = keys[0];
                if (!k || k === '__all__') setSelectedCategory(undefined);
                else setSelectedCategory(Number(k));
                reloadTable();
              }}
            />
            <Divider style={{ margin: '8px 0' }} />
            <Text type="secondary" style={{ fontSize: 12 }}>右键分类可进行编辑/删除</Text>
          </Card>
        </Col>

        {/* 文档列表 */}
        <Col xs={24} lg={19}>
          <ProTable<Document>
            actionRef={actionRef}
            rowKey="id"
            columns={columns}
            scroll={{ x: 1100 }}
            search={{ labelWidth: 'auto', defaultCollapsed: false }}
            form={{
              initialValues: { workspaceId },
              onValuesChange: (_, all) => {
                if (all.workspaceId !== workspaceId) setWorkspaceId(all.workspaceId);
              },
            }}
            request={async (params) => {
              const { current, pageSize, keyword } = params;
              try {
                const res = await getDocuments({
                  pageNum: current,
                  pageSize,
                  workspaceId,
                  categoryId: selectedCategory,
                  keyword,
                });
                return { data: res.records || [], total: res.total || 0, success: true };
              } catch {
                return { data: [], total: 0, success: false };
              }
            }}
            toolbar={{
              menu: {
                type: 'inline',
                activeKey: selectedCategory ? String(selectedCategory) : 'all',
                items: [],
              },
            }}
          />
        </Col>
      </Row>

      {/* 新建/编辑文档 */}
      <Drawer
        title={editing ? '编辑文档' : '新建文档'}
        open={editOpen}
        onClose={() => setEditOpen(false)}
        width={680}
        extra={<Button type="primary" loading={submitting} onClick={handleSubmit}>保存</Button>}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item name="workspaceId" label="知识空间" rules={[{ required: true, message: '请选择知识空间' }]}>
            <Select options={(workspaces || []).map((w) => ({ label: w.name, value: w.id }))} placeholder="请选择" />
          </Form.Item>
          <Form.Item name="categoryId" label="分类">
            <Select options={flatCategories} allowClear placeholder="请选择分类" />
          </Form.Item>
          <Form.Item name="title" label="标题" rules={[{ required: true, message: '请输入标题' }]}>
            <Input placeholder="请输入文档标题" maxLength={200} />
          </Form.Item>
          <Form.Item name="content" label="正文 (支持 Markdown)">
            <Input.TextArea autoSize={{ minRows: 14, maxRows: 28 }} placeholder="请输入文档正文..." />
          </Form.Item>
        </Form>
      </Drawer>

      {/* 文档详情 */}
      <Drawer
        title="文档详情"
        open={detailOpen}
        onClose={() => setDetailOpen(false)}
        width={720}
        extra={
          current && (
            <Space>
              <Tooltip title={current.favorited ? '取消收藏' : '收藏'}>
                <Button type="text" icon={current.favorited ? <StarFilled style={{ color: '#faad14' }} /> : <StarOutlined />} onClick={() => handleFavorite(current)} />
              </Tooltip>
              <Tooltip title="点赞">
                <Button type="text" icon={<LikeOutlined />} onClick={() => handleLike(current)} />
              </Tooltip>
              {current.status === 0 && (
                <Popconfirm title="确认发布该文档?" onConfirm={() => handlePublish(current)}>
                  <Button type="primary" icon={<SendOutlined />} size="small">发布</Button>
                </Popconfirm>
              )}
            </Space>
          )
        }
      >
        {current && (
          <>
            <Title level={4} style={{ marginBottom: 4 }}>{current.title}</Title>
            <Space size={12} style={{ marginBottom: 16 }}>
              <Tag color="blue">{findCategoryName(current.categoryId)}</Tag>
              <Tag color={current.status === 1 ? 'success' : 'default'}>{current.status === 1 ? '已发布' : '草稿'}</Tag>
              <Text type="secondary">作者:{current.authorName || '—'}</Text>
              <Text type="secondary">浏览 {current.viewCount}</Text>
              <Text type="secondary">点赞 {current.likeCount}</Text>
              <Text type="secondary">v{current.version}</Text>
            </Space>
            {current.summary && (
              <Card size="small" style={{ background: '#f6f8fc', marginBottom: 16, borderRadius: 8 }}>
                <Text type="secondary" style={{ fontSize: 12 }}>AI 摘要</Text>
                <Paragraph style={{ marginBottom: 0, marginTop: 4 }}>{current.summary}</Paragraph>
              </Card>
            )}
            <div style={{ background: '#fafafa', padding: 16, borderRadius: 8, whiteSpace: 'pre-wrap', minHeight: 200, lineHeight: 1.8 }}>
              {current.content || '（无正文内容）'}
            </div>

            <Divider><Space><HistoryOutlined /> 版本历史</Space></Divider>
            {versions.length === 0 ? (
              <Empty description="暂无版本记录" />
            ) : (
              versions.map((v) => (
                <Card key={v.id} size="small" style={{ marginBottom: 8 }}>
                  <Space style={{ justifyContent: 'space-between', width: '100%' }}>
                    <Text strong>v{v.versionNo}</Text>
                    <Text type="secondary">{v.modifierName || '—'}</Text>
                    <Text type="secondary">{v.createdAt}</Text>
                  </Space>
                </Card>
              ))
            )}
          </>
        )}
      </Drawer>

      {/* 上传文档 */}
      <UploadModal
        open={uploadOpen}
        workspaces={workspaces}
        categories={flatCategories}
        defaultWorkspaceId={workspaceId}
        onClose={() => setUploadOpen(false)}
        onSuccess={reloadTable}
      />

      {/* 分类表单 */}
      <Modal
        title={editingCat ? '编辑分类' : '新建分类'}
        open={catModalOpen}
        onCancel={() => setCatModalOpen(false)}
        onOk={handleCatSubmit}
        destroyOnClose
      >
        <Form form={catForm} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="name" label="分类名称" rules={[{ required: true, message: '请输入分类名称' }]}>
            <Input placeholder="请输入分类名称" maxLength={100} />
          </Form.Item>
          <Form.Item name="parentId" label="上级分类">
            <Select allowClear options={[{ label: '无(根分类)', value: 0 }, ...flatCategories]} placeholder="选择上级分类" />
          </Form.Item>
          <Form.Item name="sort" label="排序">
            <InputNumber min={0} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </PageContainer>
  );
}

function UploadModal({
  open, workspaces, categories, defaultWorkspaceId, onClose, onSuccess,
}: {
  open: boolean;
  workspaces: Workspace[];
  categories: { label: string; value: number }[];
  defaultWorkspaceId?: number;
  onClose: () => void;
  onSuccess: () => void;
}) {
  const [wsId, setWsId] = useState<number | undefined>(defaultWorkspaceId);
  const [catId, setCatId] = useState<number | undefined>();
  const [file, setFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);

  useEffect(() => {
    if (open) {
      setWsId(defaultWorkspaceId);
      setCatId(undefined);
      setFile(null);
    }
  }, [open, defaultWorkspaceId]);

  const handleUpload = async () => {
    if (!wsId) { message.warning('请选择知识空间'); return; }
    if (!file) { message.warning('请选择文件'); return; }
    setUploading(true);
    try {
      await uploadDocument(file, wsId, catId);
      message.success('上传成功');
      onSuccess();
      onClose();
    } finally {
      setUploading(false);
    }
  };

  return (
    <Modal
      title="上传文档"
      open={open}
      onCancel={onClose}
      onOk={handleUpload}
      confirmLoading={uploading}
      destroyOnClose
    >
      <Form layout="vertical" style={{ marginTop: 16 }}>
        <Form.Item label="知识空间" required>
          <Select value={wsId} onChange={setWsId} options={(workspaces || []).map((w) => ({ label: w.name, value: w.id }))} placeholder="请选择" />
        </Form.Item>
        <Form.Item label="分类">
          <Select value={catId} onChange={setCatId} options={categories} allowClear placeholder="可选分类" />
        </Form.Item>
        <Form.Item label="文件" required>
          <Upload.Dragger
            maxCount={1}
            beforeUpload={(f) => { setFile(f); return false; }}
            onRemove={() => setFile(null)}
            fileList={file ? [{ uid: '-1', name: file.name, status: 'done' }] : []}
          >
            <p className="ant-upload-drag-icon"><CloudUploadOutlined /></p>
            <p className="ant-upload-text">点击或拖拽文件到此处上传</p>
            <p className="ant-upload-hint">支持 txt / md / docx / pdf 等格式</p>
          </Upload.Dragger>
        </Form.Item>
      </Form>
    </Modal>
  );
}
