import { useState, useCallback } from 'react';
import { PageContainer } from '@ant-design/pro-components';
import { Input, Select, Card, List, Tag, Empty, Pagination, Spin, Space, Typography, Button } from 'antd';
import { SearchOutlined, FileTextOutlined, EyeOutlined, FireOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { searchDocuments } from '@/services/kb';
import { getWorkspaces } from '@/services/kb';
import type { SearchResult, Workspace } from '@/types';
import { useEffect } from 'react';

const { Text } = Typography;

export default function SearchPage() {
  const [keyword, setKeyword] = useState('');
  const [workspaceId, setWorkspaceId] = useState<number | undefined>();
  const [workspaces, setWorkspaces] = useState<Workspace[]>([]);
  const [results, setResults] = useState<SearchResult[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [loading, setLoading] = useState(false);
  const [searched, setSearched] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    getWorkspaces().then((d) => setWorkspaces(Array.isArray(d) ? d : [])).catch(() => {});
  }, []);

  const doSearch = useCallback(async (kw = keyword, p = page, ps = pageSize, wsId = workspaceId) => {
    if (!kw.trim()) { setResults([]); setTotal(0); setSearched(false); return; }
    setLoading(true);
    setSearched(true);
    try {
      const res = await searchDocuments({ keyword: kw, pageNum: p, pageSize: ps, workspaceId: wsId });
      setResults(res.records || []);
      setTotal(res.total || 0);
    } catch {
      setResults([]);
      setTotal(0);
    } finally {
      setLoading(false);
    }
  }, [keyword, page, pageSize, workspaceId]);

  const handleSearch = (value: string) => {
    setKeyword(value);
    setPage(1);
    doSearch(value, 1, pageSize, workspaceId);
  };

  const onPageChange = (p: number, ps: number) => {
    setPage(p);
    setPageSize(ps);
    doSearch(keyword, p, ps, workspaceId);
  };

  return (
    <PageContainer header={{ title: '全文检索' }}>
      <Card style={{ borderRadius: 12, marginBottom: 16, background: 'linear-gradient(135deg, #f6f8ff 0%, #fff 100%)' }}>
        <Space.Compact style={{ width: '100%' }}>
          <Select
            style={{ width: 200 }}
            allowClear
            placeholder="全部知识空间"
            value={workspaceId}
            onChange={(v) => { setWorkspaceId(v); setPage(1); doSearch(keyword, 1, pageSize, v); }}
            options={(workspaces || []).map((w) => ({ label: w.name, value: w.id }))}
          />
          <Input.Search
            placeholder="输入关键词搜索知识文档..."
            enterButton={<><SearchOutlined /> 搜索</>}
            size="large"
            value={keyword}
            onChange={(e) => setKeyword(e.target.value)}
            onSearch={handleSearch}
            style={{ flex: 1 }}
            allowClear
          />
        </Space.Compact>
      </Card>

      <Spin spinning={loading}>
        {searched && (
          <div style={{ marginBottom: 12 }}>
            <Text type="secondary">
              共找到 <Text strong>{total}</Text> 条与 “<Text strong>{keyword}</Text>” 相关的结果
            </Text>
          </div>
        )}

        {!searched ? (
          <Card style={{ borderRadius: 12, textAlign: 'center' }}>
            <Empty description="输入关键词开始搜索" image={Empty.PRESENTED_IMAGE_SIMPLE} />
          </Card>
        ) : results.length === 0 ? (
          <Card style={{ borderRadius: 12 }}>
            <Empty description="未找到相关文档" />
          </Card>
        ) : (
          <List
            dataSource={results}
            renderItem={(item) => (
              <Card
                size="small"
                hoverable
                style={{ marginBottom: 12, borderRadius: 10 }}
                onClick={() => navigate(`/knowledge/document?workspaceId=${item.workspaceId}`)}
              >
                <Space align="start" size={12} style={{ width: '100%' }}>
                  <FileTextOutlined style={{ color: '#3b5bdb', fontSize: 20, marginTop: 4 }} />
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <Space size={8} style={{ marginBottom: 4 }}>
                      <a
                        style={{ fontSize: 16, fontWeight: 600 }}
                        dangerouslySetInnerHTML={{ __html: item.titleHighlight || item.title }}
                      />
                      {item.categoryName && <Tag>{item.categoryName}</Tag>}
                      {item.score != null && (
                        <Tag color="orange" icon={<FireOutlined />}>相关度 {(item.score * 100).toFixed(0)}%</Tag>
                      )}
                    </Space>
                    <div
                      style={{ color: '#666', fontSize: 13, lineHeight: 1.7 }}
                      dangerouslySetInnerHTML={{ __html: item.contentHighlight || '' }}
                    />
                    <Space size={16} style={{ marginTop: 8 }}>
                      <Text type="secondary" style={{ fontSize: 12 }}>作者:{item.authorName || '—'}</Text>
                      <Text type="secondary" style={{ fontSize: 12 }}><EyeOutlined /> {item.viewCount ?? 0}</Text>
                    </Space>
                  </div>
                </Space>
              </Card>
            )}
          />
        )}

        {total > 0 && (
          <div style={{ textAlign: 'right', marginTop: 16 }}>
            <Pagination
              current={page}
              pageSize={pageSize}
              total={total}
              showSizeChanger
              showTotal={(t) => `共 ${t} 条`}
              onChange={onPageChange}
            />
          </div>
        )}
      </Spin>

      {/* 高亮样式 */}
      <style>{`em{color:#3b5bdb;font-style:normal;background:rgba(59,91,219,0.12);padding:0 2px;border-radius:3px;font-weight:600;}`}</style>
    </PageContainer>
  );
}
