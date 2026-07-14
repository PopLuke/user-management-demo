package com.demo.user.mq;

/**
 * RocketMQ 主题与消费组常量
 */
public final class MqConstants {

    private MqConstants() {
    }

    public static final String DEMO_TOPIC = "demo-topic";

    public static final String PRODUCER_GROUP = "demo-producer-group";

    public static final String CONSUMER_GROUP = "demo-consumer-group";
}
