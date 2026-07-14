package com.demo.user.controller;

import com.demo.user.common.Result;
import com.demo.user.entity.User;
import com.demo.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户管理接口
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 服务探活，返回当前用户数量
     */
    @GetMapping("/ping")
    public Result<Map<String, Object>> ping() {
        long count = userService.countUsers();
        return Result.success(Map.of(
                "status", "ok",
                "userCount", count
        ));
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        userService.register(user);
        return Result.success("注册成功", null);
    }

    /**
     * 事务回滚校验接口：写入后主动抛错，数据不应落库
     */
    @PostMapping("/tx-demo")
    public Result<Void> txDemo(@RequestBody User user) {
        userService.registerRollbackDemo(user);
        return Result.success();
    }

    /**
     * 用户登录，返回访问令牌
     */
    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody User user) {
        String token = userService.login(user.getUsername(), user.getPassword());
        return Result.success(Map.of("token", token));
    }

    /**
     * 查询最近注册用户
     */
    @GetMapping("/list")
    public Result<List<User>> listLatest(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(userService.listLatest(limit));
    }

    /**
     * 按 ID 查询用户
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 修改用户昵称
     */
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        userService.updateNickname(user.getId(), user.getNickname());
        return Result.success("修改成功", null);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteById(id);
        return Result.success("删除成功", null);
    }
}
