package com.demo.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.demo.user.common.BusinessException;
import com.demo.user.entity.User;
import com.demo.user.mapper.UserMapper;
import com.demo.user.redis.TokenService;
import com.demo.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 用户业务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private static final long TOKEN_EXPIRE_SECONDS = 30 * 60;

    private final UserMapper userMapper;
    private final TokenService tokenService;

    public UserServiceImpl(UserMapper userMapper, TokenService tokenService) {
        this.userMapper = userMapper;
        this.tokenService = tokenService;
    }

    @Override
    public long countUsers() {
        return userMapper.selectCount(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(User user) {
        if (user == null || !StringUtils.hasText(user.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new BusinessException("密码不能为空");
        }

        Long exists = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
        );
        if (exists != null && exists > 0) {
            throw new BusinessException("用户名已存在");
        }

        user.setId(null);
        if (user.getCreateTime() == null) {
            user.setCreateTime(LocalDateTime.now());
        }
        userMapper.insert(user);
    }

    /**
     * 先落库再抛出业务异常，用于验证声明式事务回滚是否生效
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerRollbackDemo(User user) {
        if (user == null || !StringUtils.hasText(user.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            throw new BusinessException("密码不能为空");
        }

        user.setId(null);
        if (user.getCreateTime() == null) {
            user.setCreateTime(LocalDateTime.now());
        }
        userMapper.insert(user);
        throw new BusinessException("模拟业务异常，事务已回滚");
    }

    @Override
    public String login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException("用户名或密码不能为空");
        }

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (user == null || !password.equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        tokenService.save(token, username, TOKEN_EXPIRE_SECONDS);
        return token;
    }

    @Override
    public User getById(Long id) {
        if (id == null) {
            throw new BusinessException("用户 id 不能为空");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    @Override
    public void updateNickname(Long id, String nickname) {
        if (id == null) {
            throw new BusinessException("用户 id 不能为空");
        }
        if (!StringUtils.hasText(nickname)) {
            throw new BusinessException("昵称不能为空");
        }
        if (userMapper.selectById(id) == null) {
            throw new BusinessException("用户不存在");
        }

        User toUpdate = new User();
        toUpdate.setId(id);
        toUpdate.setNickname(nickname);
        if (userMapper.updateById(toUpdate) == 0) {
            throw new BusinessException("修改失败");
        }
    }

    @Override
    public void deleteById(Long id) {
        if (id == null) {
            throw new BusinessException("用户 id 不能为空");
        }
        if (userMapper.deleteById(id) == 0) {
            throw new BusinessException("用户不存在或已删除");
        }
    }

    @Override
    public List<User> listLatest(int limit) {
        if (limit <= 0) {
            limit = 10;
        }
        return userMapper.selectLatest(0L, limit);
    }
}
