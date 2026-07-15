package com.ekb.ai.prompt;

import com.ekb.ai.dto.DocChunk;

import java.util.List;

/**
 * RAG 问答系统提示构建器
 */
public final class ChatPromptBuilder {

    /** 系统人设 */
    private static final String SYSTEM_PROMPT =
            "你是企业知识库助手,请仅基于提供的上下文回答用户问题,如果上下文中没有相关信息请说明,回答末尾标注引用来源编号。";

    private ChatPromptBuilder() {}

    /**
     * 构建完整 RAG 提示
     *
     * @param question 用户问题
     * @param chunks   检索到的上下文片段
     * @return 拼接后的提示文本
     */
    public static String build(String question, List<DocChunk> chunks) {
        StringBuilder context = new StringBuilder();
        if (chunks == null || chunks.isEmpty()) {
            context.append("(暂无相关上下文)");
        } else {
            for (int i = 0; i < chunks.size(); i++) {
                DocChunk chunk = chunks.get(i);
                context.append("[来源").append(i + 1).append("] ")
                        .append("文档《").append(chunk.getTitle() == null ? "未知" : chunk.getTitle()).append("》\n")
                        .append(chunk.getChunkText() == null ? "" : chunk.getChunkText())
                        .append("\n\n");
            }
        }
        return SYSTEM_PROMPT + "\n\n上下文:\n" + context + "\n用户问题:" + question;
    }

    /**
     * 获取系统人设(用于 system 消息)
     */
    public static String systemPrompt() {
        return SYSTEM_PROMPT;
    }
}
