import { useRef } from 'react';
import { PageContainer, ProTable, type ProColumns, type ActionType } from '@ant-design/pro-components';
import { Tabs, Tag, Typography } from 'antd';
import { FileSearchOutlined, LoginOutlined } from '@ant-design/icons';
import { getOperationLogs, getLoginLogs } from '@/services/auth';
import type { OperationLog, LoginLog } from '@/types';

const { Text } = Typography;

export default function LogPage() {
  const opRef = useRef<ActionType>(null);
  const loginRef = useRef<ActionType>(null);

  const opColumns: ProColumns<OperationLog>[] = [
    { title: '模块', dataIndex: 'module', width: 120 },
    { title: '业务类型', dataIndex: 'businessType', width: 100 },
    { title: '方法', dataIndex: 'method', width: 280, ellipsis: true },
    { title: '请求地址', dataIndex: 'requestUrl', width: 220, ellipsis: true },
    { title: 'IP', dataIndex: 'ip', width: 130 },
    {
      title: '耗时', dataIndex: 'costTime', width: 100, align: 'center',
      render: (_, r) => <Tag color={r.costTime > 1000 ? 'red' : r.costTime > 300 ? 'orange' : 'green'}>{r.costTime}ms</Tag>,
    },
    { title: '时间', dataIndex: 'createTime', width: 170, valueType: 'dateTime' },
  ];

  const loginColumns: ProColumns<LoginLog>[] = [
    { title: '用户名', dataIndex: 'username', width: 130 },
    { title: 'IP', dataIndex: 'ip', width: 140 },
    { title: '登录地点', dataIndex: 'location', width: 140 },
    { title: '浏览器', dataIndex: 'browser', width: 130 },
    { title: '操作系统', dataIndex: 'os', width: 130 },
    {
      title: '状态', dataIndex: 'status', width: 90,
      render: (_, r) => <Tag color={r.status === 1 ? 'success' : 'error'}>{r.status === 1 ? '成功' : '失败'}</Tag>,
    },
    { title: '描述', dataIndex: 'msg', width: 140, ellipsis: true },
    { title: '登录时间', dataIndex: 'loginTime', width: 170, valueType: 'dateTime' },
  ];

  return (
    <PageContainer header={{ title: '日志管理' }}>
      <Tabs
        defaultActiveKey="operation"
        items={[
          {
            key: 'operation',
            label: <span><FileSearchOutlined /> 操作日志</span>,
            children: (
              <ProTable<OperationLog>
                actionRef={opRef}
                rowKey="id"
                columns={opColumns}
                scroll={{ x: 1200 }}
                search={false}
                request={async (params) => {
                  try {
                    const res = await getOperationLogs({ pageNum: params.current, pageSize: params.pageSize });
                    return { data: res.records || [], total: res.total || 0, success: true };
                  } catch {
                    return { data: [], total: 0, success: false };
                  }
                }}
              />
            ),
          },
          {
            key: 'login',
            label: <span><LoginOutlined /> 登录日志</span>,
            children: (
              <ProTable<LoginLog>
                actionRef={loginRef}
                rowKey="id"
                columns={loginColumns}
                scroll={{ x: 1100 }}
                search={false}
                request={async (params) => {
                  try {
                    const res = await getLoginLogs({ pageNum: params.current, pageSize: params.pageSize });
                    return { data: res.records || [], total: res.total || 0, success: true };
                  } catch {
                    return { data: [], total: 0, success: false };
                  }
                }}
              />
            ),
          },
        ]}
      />
    </PageContainer>
  );
}
