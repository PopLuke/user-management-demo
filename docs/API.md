# 接口文档

Base URL：`http://localhost:8080`

## 统一响应

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

| 字段 | 说明 |
|------|------|
| code | `0` 成功，非 `0` 失败 |
| message | 提示信息 |
| data | 业务数据，无数据时可为 `null` |

## 鉴权

除「用户注册」「用户登录」外，其余接口均需登录。

请求头：

```http
Authorization: <token>
```

未登录或 Token 无效时：

```json
{
  "code": -1,
  "message": "未登录，请先登录",
  "data": null
}
```

---

## 1. 用户模块

### 1.1 注册

- **URL**：`POST /user/register`
- **鉴权**：否

**请求体**

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "注册成功",
  "data": null
}
```

**失败示例**：用户名已存在 → `message: 用户名已存在`

---

### 1.2 登录

- **URL**：`POST /user/login`
- **鉴权**：否

**请求体**

```json
{
  "username": "zhangsan",
  "password": "123456"
}
```

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "token": "a1b2c3..."
  }
}
```

Token 写入 Redis，有效期 **30 分钟**。

---

### 1.3 服务探活

- **URL**：`GET /user/ping`
- **鉴权**：是

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "status": "ok",
    "userCount": 1
  }
}
```

---

### 1.4 最近用户列表

- **URL**：`GET /user/list?limit=10`
- **鉴权**：是

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| limit | int | 10 | 返回条数 |

按 `create_time` 倒序返回。

---

### 1.5 按 ID 查询

- **URL**：`GET /user/{id}`
- **鉴权**：是

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "password": "123456",
    "nickname": "张三",
    "createTime": "2026-07-14T16:01:02"
  }
}
```

---

### 1.6 修改昵称

- **URL**：`PUT /user`
- **鉴权**：是

**请求体**

```json
{
  "id": 1,
  "nickname": "新昵称"
}
```

---

### 1.7 删除用户

- **URL**：`DELETE /user/{id}`
- **鉴权**：是

---

### 1.8 事务回滚校验

- **URL**：`POST /user/tx-demo`
- **鉴权**：是
- **说明**：先插入再抛出业务异常，用于验证 `@Transactional` 回滚；库中不会留下该用户。

**请求体**同注册。

---

## 2. Redis 模块

### 2.1 写入并读取用户 Hash

- **URL**：`POST /redis/hash/test`
- **鉴权**：是

**请求体**

```json
{
  "userId": "1",
  "username": "zhangsan",
  "nickname": "张三"
}
```

Redis Key：`user:{id}`，字段：`username`、`nickname`。

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "username": "zhangsan",
    "nickname": "张三"
  }
}
```

---

### 2.2 查询用户 Hash

- **URL**：`GET /redis/hash/{userId}`
- **鉴权**：是

---

## 3. 优惠券 / 分布式锁

### 3.1 模拟抢券

- **URL**：`POST /coupon/test`
- **鉴权**：是
- **说明**：使用 Redisson 获取分布式锁，模拟约 3 秒业务处理后释放锁。

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": "抢优惠券成功"
}
```

---

## 4. 消息模块

### 4.1 发送消息

- **URL**：`POST /message/send`
- **鉴权**：是
- **说明**：向 Topic `demo-topic` 发送 `Hello RocketMQ`，消费者接收后打印日志。

**成功响应**

```json
{
  "code": 0,
  "message": "success",
  "data": "消息已发送"
}
```

---

## 调用示例

```bash
# 注册
curl -X POST http://localhost:8080/user/register \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456","nickname":"张三"}'

# 登录
TOKEN=$(curl -s -X POST http://localhost:8080/user/login \
  -H "Content-Type: application/json" \
  -d '{"username":"zhangsan","password":"123456"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['token'])")

# 带 Token 查询
curl http://localhost:8080/user/list?limit=5 \
  -H "Authorization: $TOKEN"
```
