import { getToken } from './request';

const baseURL = import.meta.env.VITE_API_BASE_URL || '';

export interface SSEOptions {
  onMessage: (chunk: string) => void;
  onDone?: () => void;
  onError?: (err: unknown) => void;
}

/**
 * 通过 fetch + ReadableStream 接收 SSE 流式响应。
 * 用于 AI 问答,需携带 Authorization 头(EventSource 不支持自定义头)。
 */
export async function fetchSSE(
  url: string,
  params: Record<string, string | number | undefined>,
  signal: AbortSignal,
  { onMessage, onDone, onError }: SSEOptions,
): Promise<void> {
  const qs = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v !== undefined && v !== null && `${v}` !== '') {
      qs.append(k, `${v}`);
    }
  });
  const fullUrl = `${baseURL}${url}?${qs.toString()}`;
  const token = getToken();

  try {
    const resp = await fetch(fullUrl, {
      method: 'GET',
      headers: {
        Accept: 'text/event-stream',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      signal,
    });
    if (!resp.ok || !resp.body) {
      throw new Error(`SSE 请求失败: ${resp.status}`);
    }

    const reader = resp.body.getReader();
    const decoder = new TextDecoder('utf-8');
    let buffer = '';

    // eslint-disable-next-line no-constant-condition
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      buffer += decoder.decode(value, { stream: true });

      const lines = buffer.split('\n');
      // 保留最后不完整的一行
      buffer = lines.pop() || '';

      for (const raw of lines) {
        const line = raw.trim();
        if (!line || !line.startsWith('data:')) continue;
        const data = line.slice(5).trim();
        if (data === '[DONE]') {
          onDone?.();
          return;
        }
        if (data) onMessage(data);
      }
    }
    // 流结束但未收到 [DONE]
    onDone?.();
  } catch (err) {
    if ((err as Error)?.name === 'AbortError') {
      onDone?.();
      return;
    }
    onError?.(err);
  }
}
