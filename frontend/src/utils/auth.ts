import { getToken, clearToken } from './request';
import type { UserInfo } from '@/types';

const USER_KEY = 'ekb_user';

export function getStoredUser(): UserInfo | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as UserInfo;
  } catch {
    return null;
  }
}

export function setStoredUser(user: UserInfo): void {
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

export function clearStoredUser(): void {
  localStorage.removeItem(USER_KEY);
}

export function isLoggedIn(): boolean {
  return !!getToken();
}

export function logout(): void {
  clearToken();
  clearStoredUser();
}

/** 是否拥有某权限标识 */
export function hasPerm(perm: string, perms?: string[]): boolean {
  const list = perms ?? getStoredUser()?.perms ?? [];
  if (list.includes('*:*:*')) return true;
  return list.includes(perm);
}

/** 是否为管理员 */
export function isAdmin(roles?: string[]): boolean {
  const list = roles ?? getStoredUser()?.roles ?? [];
  return list.includes('admin');
}
