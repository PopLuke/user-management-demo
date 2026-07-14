package com.demo.user.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

/**
 * 消息生产者
 */
@Slf4j
@Component
public class DemoProducer {

    private final RocketMQTemplate rocketMQTemplate;

    public DemoProducer(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    public void send(String message) {
        rocketMQTemplate.convertAndSend(MqConstants.DEMO_TOPIC, message);
        log.info("消息已发送, topic={}, body={}", MqConstants.DEMO_TOPIC, message);
    }
}
