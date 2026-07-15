import { request } from '@/utils/request';
import { fetchSSE } from '@/utils/sse';
import type { ChatMessage } from '@/types';

export interface ChatStreamParams {
  message: string;
  sessionId?: string;
  workspaceId?: number;
}

/** SSE 流式问答 */
export function chatStream(
  params: ChatStreamParams,
  signal: AbortSignal,
  callbacks: { onMessage: (c: string) => void; onDone?: () => void; onError?: (e: unknown) => void },
) {
  return fetchSSE(
    '/api/ai/chat',
    { message: params.message, sessionId: params.sessionId, workspaceId: params.workspaceId },
    signal,
    callbacks,
  );
}

/** 获取对话历史 */
export const getChatHistory = (sessionId: string) =>
  request.get<ChatMessage[]>(`/api/ai/chat/history/${sessionId}`);

/** 获取最近会话列表 */
export const getChatSessions = () =>
  request.get<string[]>('/api/kb/chat/sessions');
