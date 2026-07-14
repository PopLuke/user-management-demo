package com.demo.user.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户信息 Redis Hash 缓存
 * <p>
 * Key 格式：{@code user:{id}}，字段包含 username、nickname
 */
@Service
public class RedisHashDemoService {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisHashDemoService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void saveUserHash(Long userId, String username, String nickname) {
        String key = "user:" + userId;
        stringRedisTemplate.opsForHash().put(key, "username", username);
        stringRedisTemplate.opsForHash().put(key, "nickname", nickname);
    }

    public Map<String, String> getUserHash(Long userId) {
        String key = "user:" + userId;
        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries(key);
        Map<String, String> result = new HashMap<>();
        entries.forEach((k, v) -> result.put(String.valueOf(k), String.valueOf(v)));
        return result;
    }
}
