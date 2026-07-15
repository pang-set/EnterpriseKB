import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react';
import type { UserInfo } from '@/types';
import { getToken, setToken, clearToken } from '@/utils/request';
import { getStoredUser, setStoredUser, clearStoredUser } from '@/utils/auth';
import { getUserInfo as fetchUserInfo, logout as logoutApi } from '@/services/auth';

interface UserContextValue {
  user: UserInfo | null;
  initialized: boolean;
  login: (token: string, user: UserInfo) => void;
  refreshUser: () => Promise<UserInfo | null>;
  logout: () => Promise<void>;
}

const UserContext = createContext<UserContextValue>({
  user: null,
  initialized: false,
  login: () => {},
  refreshUser: async () => null,
  logout: async () => {},
});

export function UserProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserInfo | null>(() => getStoredUser());
  const [initialized, setInitialized] = useState<boolean>(!getToken());

  // 应用启动时若存在 token,自动拉取最新用户信息
  useEffect(() => {
    if (getToken()) {
      refreshUser();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const login = useCallback((token: string, info: UserInfo) => {
    setToken(token);
    setStoredUser(info);
    setUser(info);
    setInitialized(true);
  }, []);

  const refreshUser = useCallback(async () => {
    if (!getToken()) {
      setUser(null);
      setInitialized(true);
      return null;
    }
    try {
      const info = await fetchUserInfo();
      setStoredUser(info);
      setUser(info);
      setInitialized(true);
      return info;
    } catch {
      clearToken();
      clearStoredUser();
      setUser(null);
      setInitialized(true);
      return null;
    }
  }, []);

  const logout = useCallback(async () => {
    try {
      await logoutApi();
    } catch {
      // 忽略登出接口错误
    }
    clearToken();
    clearStoredUser();
    setUser(null);
  }, []);

  return (
    <UserContext.Provider value={{ user, initialized, login, refreshUser, logout }}>
      {children}
    </UserContext.Provider>
  );
}

export function useUser() {
  return useContext(UserContext);
}
