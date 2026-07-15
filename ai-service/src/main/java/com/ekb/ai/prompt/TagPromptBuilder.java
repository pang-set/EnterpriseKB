package com.ekb.ai.prompt;

/**
 * 文档标签提取提示构建器
 */
public final class TagPromptBuilder {

    private static final String SYSTEM_PROMPT =
            "你是企业知识库的标签提取助手,请阅读以下文档内容,提取 3-5 个最能概括文档主题的关键词标签。";

    private TagPromptBuilder() {}

    /**
     * 构建标签提取提示
     */
    public static String build(String title, String content) {
        return SYSTEM_PROMPT + "\n\n文档标题:" + (title == null ? "未知" : title)
                + "\n文档内容:\n" + (content == null ? "" : content);
    }
}
