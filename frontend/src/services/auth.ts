import { request } from '@/utils/request';
import type {
  LoginRequest,
  LoginResponse,
  UserInfo,
  User,
  UserForm,
  Role,
  RoleForm,
  Dept,
  Menu,
  LoginLog,
  OperationLog,
  PageResult,
  PageParams,
} from '@/types';

// ===== 认证 =====
export const login = (data: LoginRequest) =>
  request.post<LoginResponse>('/api/auth/login', data);

export const register = (data: UserForm) =>
  request.post<number>('/api/auth/register', data);

export const getUserInfo = () => request.get<UserInfo>('/api/auth/info');

export const logout = () => request.post<void>('/api/auth/logout');

// ===== 用户管理 =====
export interface UserQuery extends PageParams {
  username?: string;
  status?: number;
}

export const getUsers = (params: UserQuery) =>
  request.get<PageResult<User>>('/api/auth/users', { params });

export const createUser = (data: UserForm) =>
  request.post<void>('/api/auth/users', data);

export const updateUser = (id: number, data: UserForm) =>
  request.put<void>(`/api/auth/users/${id}`, data);

export const deleteUser = (id: number) =>
  request.delete<void>(`/api/auth/users/${id}`);

export const resetUserPwd = (id: number, password: string) =>
  request.put<void>(`/api/auth/users/${id}/resetPwd`, { password });

export const assignUserRoles = (id: number, roleIds: number[]) =>
  request.put<void>(`/api/auth/users/${id}/roles`, { roleIds });

// ===== 角色管理 =====
export const getRoles = () => request.get<Role[]>('/api/auth/roles');

export const createRole = (data: RoleForm) =>
  request.post<void>('/api/auth/roles', data);

export const updateRole = (id: number, data: RoleForm) =>
  request.put<void>(`/api/auth/roles/${id}`, data);

export const deleteRole = (id: number) =>
  request.delete<void>(`/api/auth/roles/${id}`);

export const getRoleMenus = (id: number) =>
  request.get<number[]>(`/api/auth/roles/${id}/menus`);

// ===== 部门管理 =====
export const getDepts = () => request.get<Dept[]>('/api/auth/depts');

export const createDept = (data: Partial<Dept>) =>
  request.post<void>('/api/auth/depts', data);

export const updateDept = (id: number, data: Partial<Dept>) =>
  request.put<void>(`/api/auth/depts/${id}`, data);

export const deleteDept = (id: number) =>
  request.delete<void>(`/api/auth/depts/${id}`);

// ===== 菜单管理 =====
export const getMenus = () => request.get<Menu[]>('/api/auth/menus');

export const getMenuTree = () => request.get<Menu[]>('/api/auth/menus/trees');

export const createMenu = (data: Partial<Menu>) =>
  request.post<void>('/api/auth/menus', data);

export const updateMenu = (id: number, data: Partial<Menu>) =>
  request.put<void>(`/api/auth/menus/${id}`, data);

export const deleteMenu = (id: number) =>
  request.delete<void>(`/api/auth/menus/${id}`);

// ===== 日志 =====
export const getOperationLogs = (params: PageParams) =>
  request.get<PageResult<OperationLog>>('/api/auth/logs/operation', { params });

export const getLoginLogs = (params: PageParams) =>
  request.get<PageResult<LoginLog>>('/api/auth/logs/login', { params });
