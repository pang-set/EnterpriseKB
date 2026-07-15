package com.ekb.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 配置
 * - ChatClient 由 OpenAI starter 自动注入 ChatClient.Builder,这里构建为 Bean
 * - EmbeddingModel 由 Ollama starter 自动配置(model=bge-m3)
 * - VectorStore 由 elasticsearch-store starter 自动配置(index=kb_doc_vector)
 */
@Configuration
public class AiConfig {

    /**
     * 构建 ChatClient Bean,业务层统一注入使用
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }
}
