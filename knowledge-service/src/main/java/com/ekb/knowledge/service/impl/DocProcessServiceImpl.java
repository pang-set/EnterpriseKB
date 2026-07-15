package com.ekb.knowledge.service.impl;

import com.ekb.knowledge.config.RabbitConfig;
import com.ekb.knowledge.service.DocProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocProcessServiceImpl implements DocProcessService {

    private final RabbitTemplate rabbitTemplate;
    private final RabbitConfig rabbitConfig;

    @Override
    public void sendProcessMessage(Long docId) {
        try {
            rabbitTemplate.convertAndSend(
                    rabbitConfig.docExchange().getName(),
                    "doc.process",
                    docId);
            log.info("发送文档处理消息 docId={}", docId);
        } catch (Exception e) {
            log.error("发送文档处理消息失败 docId={}", docId, e);
        }
    }
}
