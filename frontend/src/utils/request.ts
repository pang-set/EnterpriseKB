import axios, { type AxiosInstance, type AxiosRequestConfig, type InternalAxiosRequestConfig } from 'axios';
import { message } from 'antd';
import type { Result } from '@/types';

const TOKEN_KEY = 'ekb_token';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

const baseURL = import.meta.env.VITE_API_BASE_URL || '';

/** 扩展的 Axios 配置:支持 silent 模式(不弹错误提示) */
export interface RequestConfig extends AxiosRequestConfig {
  silent?: boolean;
}

const instance: AxiosInstance = axios.create({
  baseURL,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

// 请求拦截:注入 Token
instance.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error),
);

// 响应拦截:统一处理 { code, message, data }
instance.interceptors.response.use(
  (response) => {
    const res = response.data as Result;
    // 非 JSON / 文件流直接返回
    if (res == null || typeof res.code !== 'number') {
      return response.data;
    }
    if (res.code === 200) {
      return res.data;
    }
    // 业务错误 — silent 模式不弹 toast
    const silent = (response.config as RequestConfig)?.silent;
    if (!silent) {
      message.error(res.message || '请求失败');
    }
    // 401 / Token 失效
    if (res.code === 401 || res.code === 40101 || res.code === 40102) {
      clearToken();
      redirectToLogin();
    }
    return Promise.reject(new Error(res.message || '请求失败'));
  },
  (error) => {
    const silent = (error?.config as RequestConfig)?.silent;
    const status = error?.response?.status;
    if (status === 401) {
      clearToken();
      redirectToLogin();
      if (!silent) message.error('登录已过期,请重新登录');
    } else if (status === 403) {
      if (!silent) message.error('无权限访问');
    } else if (status >= 500) {
      // 5xx 服务端错误, silent 模式不提示
      if (!silent) message.error('服务暂不可用,请稍后重试');
    } else {
      if (!silent) message.error(error?.response?.data?.message || error.message || '网络异常');
    }
    return Promise.reject(error);
  },
);

function redirectToLogin() {
  const { pathname, search } = window.location;
  if (!pathname.startsWith('/login')) {
    window.location.href = `/login?redirect=${encodeURIComponent(pathname + search)}`;
  }
}

// 封装便捷方法,返回 data 部分
export const request = {
  get<T = unknown>(url: string, config?: RequestConfig): Promise<T> {
    return instance.get(url, config) as unknown as Promise<T>;
  },
  post<T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> {
    return instance.post(url, data, config) as unknown as Promise<T>;
  },
  put<T = unknown>(url: string, data?: unknown, config?: RequestConfig): Promise<T> {
    return instance.put(url, data, config) as unknown as Promise<T>;
  },
  delete<T = unknown>(url: string, config?: RequestConfig): Promise<T> {
    return instance.delete(url, config) as unknown as Promise<T>;
  },
};

export default instance;
