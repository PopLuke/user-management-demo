package com.demo.user.controller;

import com.demo.user.common.BusinessException;
import com.demo.user.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * 优惠券相关接口（含分布式锁示例）
 */
@Slf4j
@RestController
@RequestMapping("/coupon")
public class CouponController {

    private static final String LOCK_KEY = "coupon:lock";

    private final RedissonClient redissonClient;

    public CouponController(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 模拟抢券：加锁 → 处理业务 → 释放锁
     */
    @PostMapping("/test")
    public Result<String> grabCoupon() {
        RLock lock = redissonClient.getLock(LOCK_KEY);
        boolean locked = false;
        try {
            locked = lock.tryLock(10, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException("抢锁失败，请稍后重试");
            }

            log.info("获取分布式锁成功，开始处理抢券逻辑");
            Thread.sleep(3000);
            log.info("抢券处理完成");
            return Result.success("抢优惠券成功");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("抢优惠券被中断");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("释放分布式锁");
            }
        }
    }
}
