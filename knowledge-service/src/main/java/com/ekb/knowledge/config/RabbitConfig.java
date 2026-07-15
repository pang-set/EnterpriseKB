package com.ekb.knowledge.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置:文档处理交换机与队列
 */
@Configuration
public class RabbitConfig {

    @Value("${ekb.rabbit.doc-exchange:ekb.doc.exchange}")
    private String docExchange;

    @Value("${ekb.rabbit.doc-queue:ekb.doc.process.queue}")
    private String docQueue;

    @Value("${ekb.rabbit.doc-routing-key:doc.process}")
    private String docRoutingKey;

    @Bean
    public DirectExchange docExchange() {
        return new DirectExchange(docExchange, true, false);
    }

    @Bean
    public Queue docProcessQueue() {
        return QueueBuilder.durable(docQueue).build();
    }

    @Bean
    public Binding docBinding(Queue docProcessQueue, DirectExchange docExchange) {
        return BindingBuilder.bind(docProcessQueue).to(docExchange).with(docRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
