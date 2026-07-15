package com.ekb.knowledge.service.impl;

import com.ekb.knowledge.service.MinioService;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;

    @Value("${ekb.minio.bucket:ekb-docs}")
    private String defaultBucket;

    @PostConstruct
    public void initBucket() {
        try {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(defaultBucket).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(defaultBucket).build());
                log.info("创建 MinIO bucket: {}", defaultBucket);
            }
        } catch (Exception e) {
            log.warn("初始化 MinIO bucket 失败: {}", e.getMessage());
        }
    }

    @Override
    public String uploadFile(String bucket, String objectName, MultipartFile file) throws Exception {
        if (bucket == null || bucket.isEmpty()) {
            bucket = defaultBucket;
        }
        // 确保 bucket 存在
        boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!exists) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
        try (InputStream is = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(is, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        }
        return "/" + bucket + "/" + objectName;
    }

    @Override
    public InputStream downloadFile(String objectName) throws Exception {
        // 兼容 "/bucket/object" 与 "object" 两种格式
        String bucket = defaultBucket;
        String obj = objectName;
        if (objectName != null && objectName.startsWith("/")) {
            String[] parts = objectName.substring(1).split("/", 2);
            if (parts.length == 2) {
                bucket = parts[0];
                obj = parts[1];
            }
        }
        return minioClient.getObject(GetObjectArgs.builder().bucket(bucket).object(obj).build());
    }

    @Override
    public void deleteFile(String objectName) throws Exception {
        String bucket = defaultBucket;
        String obj = objectName;
        if (objectName != null && objectName.startsWith("/")) {
            String[] parts = objectName.substring(1).split("/", 2);
            if (parts.length == 2) {
                bucket = parts[0];
                obj = parts[1];
            }
        }
        minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(obj).build());
    }
}
