package com.ekb.knowledge.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 配置
 */
@Configuration
public class MinioConfig {

    @Value("${ekb.minio.endpoint:http://127.0.0.1:9000}")
    private String endpoint;

    @Value("${ekb.minio.access-key:minioadmin}")
    private String accessKey;

    @Value("${ekb.minio.secret-key:minioadmin123}")
    private String secretKey;

    @Value("${ekb.minio.bucket:ekb-docs}")
    private String bucket;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }

    public String getBucket() {
        return bucket;
    }
}
