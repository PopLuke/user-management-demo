# 用户管理系统 Demo

基于 Spring Boot 3 的用户管理后端示例，覆盖常见企业开发能力：MVC 分层、MyBatis-Plus CRUD、声明式事务、AOP 日志、登录鉴权、Redis、Redisson 分布式锁、RocketMQ 消息收发。

## 技术栈

| 技术 | 版本 / 说明 |
|------|-------------|
| Java | 17 |
| Spring Boot | 3.2.x |
| MyBatis-Plus | 3.5.x |
| MySQL | 8.x |
| Redis | 用于登录 Token 与 Hash 缓存 |
| Redisson | 分布式锁 |
| RocketMQ | 5.x（Docker 部署） |
| Lombok | 简化样板代码 |
| Maven | 构建工具 |

## 功能概览

- 用户注册 / 登录 / 查询 / 改昵称 / 删除
- Token 鉴权（Redis 存储，30 分钟过期）
- 请求访问日志（路径、方法、耗时、是否成功）
- 统一响应与全局异常处理
- Redis Hash 缓存示例
- Redisson 抢券场景下的分布式锁
- RocketMQ 生产与消费

## 工程结构

```
src/main/java/com/demo/user
├── aspect          # AOP 日志
├── common          # 统一响应、异常
├── config          # Web / MyBatis 配置
├── controller      # 接口层
├── entity          # 实体
├── interceptor     # 登录拦截器
├── mapper          # 数据访问
├── mq              # RocketMQ 生产/消费
├── redis           # Token 与 Hash
└── service         # 业务层
```

## 环境依赖

启动前请准备：

1. **MySQL 8**：创建库表
2. **Redis**：默认 `localhost:6379`
3. **RocketMQ**：推荐 Docker Compose
4. **JDK 17**、**Maven 3.8+**

### 1. 初始化数据库

```bash
mysql -uroot -p < src/main/resources/sql/schema.sql
```

### 2. 启动 RocketMQ

```bash
docker compose up -d
docker compose ps
```

确认 `rocketmq-namesrv`、`rocketmq-broker` 均为 Up。

停止：

```bash
docker compose down
```

### 3. 修改配置（如需要）

默认配置见 `src/main/resources/application.yml`。

支持通过环境变量覆盖：

```bash
export MYSQL_PASSWORD=your_password
export REDIS_HOST=localhost
export ROCKETMQ_NAME_SERVER=127.0.0.1:9876
```

### 4. 启动应用

```bash
mvn spring-boot:run
```

服务默认端口：`8080`。

## 鉴权说明

除以下接口外，请求需在 Header 携带登录 Token：

- `POST /user/register`
- `POST /user/login`

```http
Authorization: <token>
```

登录成功后从响应 `data.token` 获取。

## 接口文档

完整接口说明见：[docs/API.md](docs/API.md)

## 联调脚本

依赖服务与应用启动后，可执行：

```bash
bash scripts/test-all-apis.sh
```

## 说明

- 本 Demo 密码为明文存储，仅供演示；生产环境应对密码做哈希处理。
- SQL 日志默认输出到控制台，上线前建议关闭 `mybatis-plus.configuration.log-impl`。
