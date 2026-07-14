package com.demo.user.controller;

import com.demo.user.common.Result;
import com.demo.user.mq.DemoProducer;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息发送接口
 */
@RestController
@RequestMapping("/message")
public class MessageController {

    private final DemoProducer demoProducer;

    public MessageController(DemoProducer demoProducer) {
        this.demoProducer = demoProducer;
    }

    /**
     * 发送示例消息到 RocketMQ
     */
    @PostMapping("/send")
    public Result<String> send() {
        demoProducer.send("Hello RocketMQ");
        return Result.success("消息已发送");
    }
}
