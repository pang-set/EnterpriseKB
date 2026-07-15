package com.ekb.knowledge.service;

/**
 * 文档异步处理服务:上传后发 MQ 消息触发解析、向量化、入 ES
 */
public interface DocProcessService {

    /** 发送文档处理消息 */
    void sendProcessMessage(Long docId);
}
