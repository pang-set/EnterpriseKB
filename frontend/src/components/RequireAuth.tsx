import { Navigate } from 'react-router-dom';
import { Spin } from 'antd';
import { useUser } from '@/store/user';
import { hasPerm, isAdmin } from '@/utils/auth';
import type { MenuRoute } from '@/constants/menu';

interface RequireAuthProps {
  children: React.ReactNode;
  perm?: string;
}

export default function RequireAuth({ children, perm }: RequireAuthProps) {
  const { user, initialized } = useUser();

  if (!initialized) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>
        <Spin size="large" tip="加载中..." />
      </div>
    );
  }

  if (!user) {
    const redirect = encodeURIComponent(window.location.pathname + window.location.search);
    return <Navigate to={`/login?redirect=${redirect}`} replace />;
  }

  if (perm && !isAdmin(user.roles) && !hasPerm(perm, user.perms)) {
    return (
      <div style={{ textAlign: 'center', padding: 80, color: '#999' }}>
        <h3>无权限访问该页面</h3>
        <p>您当前角色未授予该功能权限,请联系管理员。</p>
      </div>
    );
  }

  return <>{children}</>;
}

/** 过滤菜单,仅保留有权限的项 */
export function filterMenuByPerm(routes: MenuRoute[], user?: { roles: string[]; perms: string[] } | null): MenuRoute[] {
  if (!user) return [];
  const admin = isAdmin(user.roles);
  return routes
    .map((r) => ({ ...r }))
    .filter((r) => {
      if (r.hideInMenu) return false;
      if (r.perm && !admin && !hasPerm(r.perm, user.perms)) return false;
      if (r.routes && r.routes.length) {
        r.routes = filterMenuByPerm(r.routes, user);
        return r.routes.length > 0;
      }
      return true;
    });
}
