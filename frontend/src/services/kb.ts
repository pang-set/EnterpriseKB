import { request } from '@/utils/request';
import type {
  Workspace,
  WorkspaceForm,
  Category,
  Document,
  DocumentForm,
  DocVersion,
  SearchResult,
  Notice,
  DashboardStats,
  PageResult,
  PageParams,
} from '@/types';

// ===== 知识空间 =====
export const getWorkspaces = () =>
  request.get<Workspace[]>('/api/kb/workspaces', { silent: true });

export const createWorkspace = (data: WorkspaceForm) =>
  request.post<void>('/api/kb/workspaces', data);

export const updateWorkspace = (id: number, data: WorkspaceForm) =>
  request.put<void>(`/api/kb/workspaces/${id}`, data);

export const deleteWorkspace = (id: number) =>
  request.delete<void>(`/api/kb/workspaces/${id}`);

export const addWorkspaceMember = (id: number, userId: number, role: number) =>
  request.post<void>(`/api/kb/workspaces/${id}/members`, { userId, role });

// ===== 分类 =====
export const getCategories = (workspaceId: number) =>
  request.get<Category[]>('/api/kb/categories', { params: { workspaceId }, silent: true });

export const createCategory = (data: Partial<Category>) =>
  request.post<void>('/api/kb/categories', data);

export const updateCategory = (id: number, data: Partial<Category>) =>
  request.put<void>(`/api/kb/categories/${id}`, data);

export const deleteCategory = (id: number) =>
  request.delete<void>(`/api/kb/categories/${id}`);

// ===== 文档 =====
export interface DocumentQuery extends PageParams {
  workspaceId?: number;
  categoryId?: number;
  keyword?: string;
}

export const getDocuments = (params: DocumentQuery) =>
  request.get<PageResult<Document>>('/api/kb/documents', { params, silent: true });

export const getDocument = (id: number) =>
  request.get<Document>(`/api/kb/documents/${id}`);

export const createDocument = (data: DocumentForm) =>
  request.post<number>('/api/kb/documents', data);

export const updateDocument = (id: number, data: DocumentForm) =>
  request.put<void>(`/api/kb/documents/${id}`, data);

export const deleteDocument = (id: number) =>
  request.delete<void>(`/api/kb/documents/${id}`);

export const uploadDocument = (
  file: File,
  workspaceId: number,
  categoryId: number | undefined,
) => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('workspaceId', `${workspaceId}`);
  if (categoryId !== undefined) formData.append('categoryId', `${categoryId}`);
  return request.post<void>('/api/kb/documents/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  });
};

export const getDocVersions = (id: number) =>
  request.get<DocVersion[]>(`/api/kb/documents/${id}/versions`);

export const publishDocument = (id: number) =>
  request.post<void>(`/api/kb/documents/${id}/publish`);

export const favoriteDocument = (id: number) =>
  request.post<void>(`/api/kb/documents/${id}/favorite`);

export const likeDocument = (id: number) =>
  request.post<void>(`/api/kb/documents/${id}/like`);

// ===== 搜索 =====
export interface SearchQuery extends PageParams {
  keyword: string;
  workspaceId?: number;
}

export const searchDocuments = (params: SearchQuery) =>
  request.get<PageResult<SearchResult>>('/api/kb/search', { params });

// ===== 通知 =====
export const getNotices = () => request.get<Notice[]>('/api/kb/notices', { silent: true });

export const readNotice = (id: number) =>
  request.put<void>(`/api/kb/notices/${id}/read`);

// ===== 仪表盘 =====
export const getDashboardStats = () =>
  request.get<DashboardStats>('/api/kb/dashboard/stats', { silent: true });
