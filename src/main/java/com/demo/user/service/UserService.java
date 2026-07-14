package com.demo.user.service;

import com.demo.user.entity.User;

import java.util.List;

/**
 * 用户业务接口
 */
public interface UserService {

    /** 统计用户总数 */
    long countUsers();

    /** 注册用户 */
    void register(User user);

    /**
     * 注册并模拟失败（用于校验事务回滚）
     */
    void registerRollbackDemo(User user);

    /**
     * 登录并返回访问令牌
     *
     * @return token
     */
    String login(String username, String password);

    /** 按主键查询 */
    User getById(Long id);

    /** 更新昵称 */
    void updateNickname(Long id, String nickname);

    /** 删除用户 */
    void deleteById(Long id);

    /**
     * 查询最近注册用户
     *
     * @param limit 返回条数
     */
    List<User> listLatest(int limit);
}
