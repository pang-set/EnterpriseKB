package com.ekb.knowledge.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * MinIO 文件存储服务
 */
public interface MinioService {

    /** 上传文件,返回可访问的对象路径 */
    String uploadFile(String bucket, String objectName, MultipartFile file) throws Exception;

    /** 下载文件流 */
    InputStream downloadFile(String objectName) throws Exception;

    /** 删除文件 */
    void deleteFile(String objectName) throws Exception;
}
