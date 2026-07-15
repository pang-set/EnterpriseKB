package com.ekb.ai.function;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Spring AI Function Calling:AI 可调用此函数检索企业知识库
 * 通过 @Bean 注册 Function,Spring AI 自动识别为可调用工具
 */
@Configuration
public class SearchKnowledgeFunction {

    /**
     * 函数入参(避免与 Spring AI 的 SearchRequest 同名冲突)
     */
    public record KnowledgeSearchRequest(String query, Integer topK) {}

    /**
     * 知识库检索函数:接收问题,返回相关文档片段拼接文本
     *
     * @param vectorStore 向量存储
     */
    @Bean
    @Description("根据用户问题检索企业知识库,返回相关文档片段内容,用于回答用户关于企业知识库的问题")
    public Function<KnowledgeSearchRequest, String> searchKnowledge(
            @Autowired(required = false) VectorStore vectorStore) {
        if (vectorStore == null) {
            return request -> "向量存储不可用(未配置 Elasticsearch)";
        }
        return request -> {
            int topK = request.topK() == null ? 5 : request.topK();
            var docs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query(request.query())
                            .topK(topK)
                            .build());
            if (docs == null || docs.isEmpty()) {
                return "未检索到相关文档";
            }
            return docs.stream()
                    .map(doc -> "- " + doc.getText())
                    .collect(Collectors.joining("\n"));
        };
    }
}
