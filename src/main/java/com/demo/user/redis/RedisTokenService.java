package com.demo.user.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis String 的令牌存储实现
 */
@Service
public class RedisTokenService implements TokenService {

    private static final String TOKEN_KEY_PREFIX = "login:token:";

    private final StringRedisTemplate stringRedisTemplate;

    public RedisTokenService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    private String key(String token) {
        return TOKEN_KEY_PREFIX + token;
    }

    @Override
    public void save(String token, String username, long expireSeconds) {
        String redisKey = key(token);
        stringRedisTemplate.opsForValue().set(redisKey, username);
        stringRedisTemplate.expire(redisKey, expireSeconds, TimeUnit.SECONDS);
    }

    @Override
    public boolean isValid(String token) {
        if (!StringUtils.hasText(token)) {
            return false;
        }
        return StringUtils.hasText(stringRedisTemplate.opsForValue().get(key(token)));
    }

    @Override
    public void delete(String token) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        stringRedisTemplate.delete(key(token));
    }
}
