import { ConfigProvider, App as AntdApp } from 'antd';
import zhCN from 'antd/locale/zh_CN';
import dayjs from 'dayjs';
import 'dayjs/locale/zh-cn';
import { BrowserRouter } from 'react-router-dom';
import { UserProvider } from '@/store/user';
import AppRoutes from '@/routes';

dayjs.locale('zh-cn');

const theme = {
  token: {
    colorPrimary: '#3b5bdb',
    colorSuccess: '#10b981',
    colorWarning: '#f59e0b',
    colorError: '#ef4444',
    colorInfo: '#3b82f6',
    borderRadius: 8,
    borderRadiusLG: 12,
    borderRadiusSM: 6,
    fontSize: 14,
    fontSizeHeading1: 28,
    fontSizeHeading2: 22,
    fontSizeHeading3: 18,
    colorLink: '#3b5bdb',
    colorLinkHover: '#5f77e8',
    fontFamily: `-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Roboto, Helvetica, Arial, sans-serif`,
    colorBgContainer: '#ffffff',
    colorBgElevated: '#ffffff',
    colorBorderSecondary: '#edf0f5',
    boxShadow: '0 1px 3px rgba(0,0,0,0.04), 0 1px 2px rgba(0,0,0,0.06)',
    boxShadowSecondary: '0 4px 16px rgba(28,44,107,0.06)',
    motionUnit: 0.12,
  },
  components: {
    Layout: {
      headerBg: '#ffffff',
      siderBg: '#ffffff',
      bodyBg: '#f3f4f8',
      headerHeight: 56,
      triggerBg: '#f3f4f8',
    },
    Menu: {
      itemSelectedBg: 'rgba(59,91,219,0.10)',
      itemSelectedColor: '#3b5bdb',
      itemActiveBg: 'rgba(59,91,219,0.06)',
      itemHoverBg: 'rgba(59,91,219,0.04)',
      itemHeight: 40,
      itemMarginInline: 8,
      borderRadius: 8,
      iconSize: 18,
      collapsedIconSize: 18,
      subMenuItemBg: 'transparent',
    },
    Card: {
      borderRadiusLG: 12,
      paddingLG: 24,
      boxShadowTertiary: '0 1px 8px rgba(28,44,107,0.04)',
    },
    Button: {
      borderRadius: 8,
      borderRadiusSM: 6,
      borderRadiusLG: 10,
      controlHeight: 36,
      controlHeightLG: 44,
      controlHeightSM: 28,
      fontWeight: 500,
    },
    Table: {
      borderRadius: 10,
      borderRadiusLG: 12,
      headerBg: '#fafbfc',
      headerColor: '#4b5563',
      rowHoverBg: 'rgba(59,91,219,0.02)',
      cellPaddingBlock: 12,
      cellPaddingInline: 16,
    },
    Input: {
      borderRadius: 8,
      borderRadiusLG: 10,
      controlHeight: 36,
      controlHeightLG: 44,
    },
    Select: {
      borderRadius: 8,
      controlHeight: 36,
      controlHeightLG: 44,
    },
    Tag: {
      borderRadiusSM: 4,
      lineHeight: 1.6,
    },
    Modal: {
      borderRadiusLG: 14,
      paddingLG: 24,
    },
    Drawer: {
      paddingLG: 24,
    },
    Statistic: {
      contentFontSize: 28,
      titleFontSize: 13,
    },
  },
};

export default function App() {
  return (
    <ConfigProvider locale={zhCN} theme={theme}>
      <AntdApp>
        <UserProvider>
          <BrowserRouter>
            <AppRoutes />
          </BrowserRouter>
        </UserProvider>
      </AntdApp>
    </ConfigProvider>
  );
}
