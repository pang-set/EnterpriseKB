package com.ekb.ai.prompt;

/**
 * 文档摘要提示构建器
 */
public final class SummaryPromptBuilder {

    private static final String SYSTEM_PROMPT =
            "你是企业知识库的内容总结助手,请阅读以下文档内容,生成一段 200 字以内的精炼摘要,涵盖核心要点。";

    private SummaryPromptBuilder() {}

    /**
     * 构建摘要提示
     */
    public static String build(String title, String content) {
        return SYSTEM_PROMPT + "\n\n文档标题:" + (title == null ? "未知" : title)
                + "\n文档内容:\n" + (content == null ? "" : content);
    }
}
