// ===== 通用响应 =====
export interface Result<T = unknown> {
  code: number;
  message: string;
  data: T;
}

export interface PageResult<T = unknown> {
  total: number;
  records: T[];
}

export interface PageParams {
  pageNum?: number;
  pageSize?: number;
}

// ===== 认证 =====
export interface LoginRequest {
  username: string;
  password: string;
}

export interface UserInfo {
  userId: number;
  username: string;
  realName: string;
  deptId?: number;
  roles: string[];
  perms: string[];
}

export interface LoginResponse {
  token: string;
  userInfo: UserInfo;
}

// ===== 用户 =====
export interface User {
  id: number;
  username: string;
  realName?: string;
  deptId?: number;
  deptName?: string;
  email?: string;
  phone?: string;
  avatar?: string;
  status: number;
  roleIds?: number[];
  roleNames?: string[];
  createdAt?: string;
}

export interface UserForm {
  username: string;
  realName?: string;
  password?: string;
  deptId?: number;
  email?: string;
  phone?: string;
  roleIds?: number[];
}

// ===== 角色 =====
export interface Role {
  id: number;
  name: string;
  code: string;
  dataScope: number;
  sort: number;
  status: number;
  createdAt?: string;
}

export interface RoleForm {
  id?: number;
  name: string;
  code: string;
  dataScope: number;
  sort: number;
  menuIds?: number[];
}

// ===== 部门 =====
export interface Dept {
  id: number;
  parentId: number;
  name: string;
  sort: number;
  leader?: string;
  status: number;
  children?: Dept[];
  createdAt?: string;
}

// ===== 菜单 =====
export interface Menu {
  id: number;
  parentId: number;
  name: string;
  path?: string;
  component?: string;
  perms?: string;
  type: number;
  icon?: string;
  sort: number;
  visible: number;
  status: number;
  children?: Menu[];
  createdAt?: string;
}

// ===== 日志 =====
export interface LoginLog {
  id: number;
  userId?: number;
  username: string;
  ip: string;
  location?: string;
  browser?: string;
  os?: string;
  status: number;
  msg?: string;
  loginTime: string;
}

export interface OperationLog {
  id: number;
  userId?: number;
  module: string;
  businessType: string;
  method: string;
  requestUrl: string;
  requestParam?: string;
  response?: string;
  ip: string;
  costTime: number;
  createTime: string;
}

// ===== 知识库 =====
export interface Workspace {
  id: number;
  name: string;
  description?: string;
  ownerId: number;
  ownerName?: string;
  visibility: number;
  currentRole?: number;
  memberCount?: number;
  docCount?: number;
  createdAt?: string;
}

export interface WorkspaceForm {
  id?: number;
  name: string;
  description?: string;
  visibility: number;
}

export interface WorkspaceMember {
  id?: number;
  workspaceId: number;
  userId: number;
  role: number;
  joinedAt?: string;
}

export interface Category {
  id: number;
  workspaceId: number;
  parentId: number;
  name: string;
  sort: number;
  children?: Category[];
  createdAt?: string;
}

export interface Document {
  id: number;
  workspaceId: number;
  categoryId?: number;
  categoryName?: string;
  title: string;
  content?: string;
  summary?: string;
  filePath?: string;
  fileType?: string;
  status: number;
  authorId?: number;
  authorName?: string;
  viewCount: number;
  likeCount: number;
  version: number;
  vectorStatus: number;
  favorited?: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface DocumentForm {
  workspaceId: number;
  categoryId?: number;
  title: string;
  content?: string;
}

export interface DocVersion {
  id: number;
  docId: number;
  versionNo: number;
  content?: string;
  modifierId?: number;
  modifierName?: string;
  createdAt: string;
}

export interface SearchResult {
  docId: number;
  workspaceId: number;
  title: string;
  titleHighlight?: string;
  contentHighlight?: string;
  categoryName?: string;
  authorName?: string;
  viewCount?: number;
  score?: number;
}

export interface Notice {
  id: number;
  userId?: number;
  type?: string;
  title: string;
  content?: string;
  isRead: number;
  relatedId?: number;
  createdAt: string;
}

export interface DashboardStats {
  workspaceCount: number;
  documentCount: number;
  monthNew: number;
  aiChatCount: number;
  recentActivities?: RecentActivity[];
}

export interface RecentActivity {
  id?: number;
  action?: string;
  target?: string;
  operator?: string;
  time?: string;
}

// ===== AI =====
export interface ChatMessage {
  role: 'USER' | 'ASSISTANT' | string;
  content: string;
  createdAt?: string;
}
