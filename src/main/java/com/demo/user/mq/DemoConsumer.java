package com.demo.user.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * 消息消费者
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = MqConstants.DEMO_TOPIC,
        consumerGroup = MqConstants.CONSUMER_GROUP
)
public class DemoConsumer implements RocketMQListener<String> {

    @Override
    public void onMessage(String message) {
        log.info("收到 RocketMQ 消息: {}", message);
    }
}
