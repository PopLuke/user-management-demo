package com.demo.user.redis;

/**
 * 登录令牌存储
 */
public interface TokenService {

    /**
     * 保存令牌
     *
     * @param token          令牌
     * @param username       关联用户名
     * @param expireSeconds  过期时间（秒）
     */
    void save(String token, String username, long expireSeconds);

    /** 校验令牌是否有效 */
    boolean isValid(String token);

    /** 删除令牌 */
    void delete(String token);
}
