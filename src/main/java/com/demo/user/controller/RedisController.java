package com.demo.user.controller;

import com.demo.user.common.Result;
import com.demo.user.redis.RedisHashDemoService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Redis 缓存相关接口
 */
@RestController
@RequestMapping("/redis")
public class RedisController {

    private final RedisHashDemoService redisHashDemoService;

    public RedisController(RedisHashDemoService redisHashDemoService) {
        this.redisHashDemoService = redisHashDemoService;
    }

    /**
     * 写入并读回用户 Hash 缓存
     */
    @PostMapping("/hash/test")
    public Result<Map<String, String>> hashTest(@RequestBody Map<String, String> body) {
        Long userId = Long.valueOf(body.get("userId"));
        String username = body.get("username");
        String nickname = body.get("nickname");

        redisHashDemoService.saveUserHash(userId, username, nickname);
        return Result.success(redisHashDemoService.getUserHash(userId));
    }

    /**
     * 按用户 ID 查询 Hash 缓存
     */
    @GetMapping("/hash/{userId}")
    public Result<Map<String, String>> getHash(@PathVariable Long userId) {
        return Result.success(redisHashDemoService.getUserHash(userId));
    }
}
