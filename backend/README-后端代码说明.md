# 后端代码说明（实体类 / 输入类 / 输出类）

## 目录结构

```
backend/
├─ pom.xml                                  Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL + Security + JWT + Redis + Redisson + Knife4j
└─ src/main/java/com/hkms/
   ├─ controller/   11 个 Controller，共 30 个接口
   ├─ service/      11 个业务接口 + impl 11 个实现类
   ├─ mapper/       11 个 BaseMapper（无手写 CRUD SQL）
   ├─ entity/       11 个实体类，对应 schema.sql 中的业务表
   ├─ dto/          21 个输入类（XxxDto / XxxQueryDto）
   ├─ vo/           22 个输出类（XxxVo）
   ├─ common/       Result、PageResult、ErrorCode、BizMessages、BizException、UserContext、GlobalExceptionHandler
   ├─ config/       Security、JWT 过滤器、MyBatis-Plus、Jackson、Knife4j、Redis、Redisson、WebMvc、业务参数绑定
   ├─ mq/           RankMessageProducer、RankMessageConsumer（Redis Stream 消息队列）
   └─ utils/        JwtUtil、PasswordUtil、DistributedLock
```

包名 `com.hkms`，如需改名只需全文替换 `com.hkms`。

## 实体类（entity，11 个）

| 表 | 类 | 备注 |
|---|---|---|
| sys_user | SysUser | `deleted` 加 `@TableLogic`（逻辑删除） |
| skill | Skill | 服务项目字典 |
| worker_profile | WorkerProfile | 一人一档，`user_id` 唯一 |
| worker_skill | WorkerSkill | |
| worker_schedule | WorkerSchedule | |
| resident_address | ResidentAddress | `deleted` 加 `@TableLogic` |
| demand | Demand | |
| demand_skill | DemandSkill | |
| service_order | ServiceOrder | |
| payment_record | PaymentRecord | |
| review | Review | |

> `sys_role`、`complaint`、`notice` 三张表只在 `schema.sql` 里建好，当前没有实体与业务代码（角色编码直接存在 `sys_user.role_code`，投诉与公告属管理端扩展功能）。

约定：

- 主键统一 `@TableId(value = "id", type = IdType.AUTO)`，类型 `Long`。
- 金额 `DECIMAL` → `BigDecimal`；`DATETIME` → `LocalDateTime`；`DATE` → `LocalDate`；`TIME` → `LocalTime`。
- `created_at` 由 `MyMetaObjectHandler` 自动填充，`updated_at` 由数据库 `ON UPDATE CURRENT_TIMESTAMP` 维护。
- `bigint unsigned` 在 Java 侧仍用 `Long`（数值范围足够，不做无符号映射）。

## 输入类（dto，21 个）

命名规则：写操作用 `XxxDto` / `XxxSaveDto`，列表查询用 `XxxQueryDto`（继承 `PageQuery`，含 `pageNum`、`pageSize`）。

- 认证：`LoginDto`、`RegisterDto`
- 地址：`AddressSaveDto`
- 需求：`DemandCreateDto`（skillIds 1~5 项、addressId 必填、起止时间必填）、`DemandQueryDto`
- 订单：`OrderCreateDto`、`OrderQueryDto`、`OrderCancelDto`、`OrderActionDto`、`OrderAcceptDto`
- 支付：`PaymentDto`（channel 1~3）
- 评价：`ReviewCreateDto`（score 1~5）
- 钟点工：`WorkerProfileSaveDto`（身份证 18 位校验）、`WorkerHealthCertDto`、`WorkerSkillSaveDto`、`WorkerScheduleSaveDto`（HH:mm 格式）、`WorkerRadiusDto`、`HallQueryDto`
- 管理端：`WorkerAuditDto`、`AuditQueryDto`
- 公共：`PageQuery`

校验用 `jakarta.validation`，注解里的提示文案属于「参数格式层」，与业务规则层的 `BizMessages` 分开。

## 输出类（vo，22 个）

- 认证与资料：`LoginVo`、`UserVo`
- 基础数据：`SkillVo`、`AddressVo`、`WorkerCardVo`
- 需求与候选：`DemandVo`、`DemandCreateVo`、`CandidateVo`、`CandidateListVo`、`HallDemandVo`
- 交易：`OrderVo`、`OrderCreateVo`、`OrderCancelVo`、`OrderFinishVo`、`PaymentVo`
- 评价：`ReviewVo`、`ReviewCreateVo`
- 钟点工：`WorkerProfileVo`、`WorkerSkillVo`、`WorkerScheduleVo`、`WorkerRankVo`（排行榜条目）
- 管理端：`AuditItemVo`

约定：

- 时间统一 `LocalDateTime` / `LocalDate`，全局 Jackson 配置成 `yyyy-MM-dd HH:mm:ss`、`yyyy-MM-dd`。
- 脱敏字段（身份证号）在 VO 里已是脱敏后的值，由 Service 组装时处理（如 `AdminServiceImpl.maskIdCard`）。
- VO 字段与前端严格对齐，例如列表返回 `demandId` / `orderId`，前端不要再写 `row.id`。
- 实体→VO 的纯字段拷贝用 `BeanUtils.copyProperties`，只有字段名或口径不同的地方才手写 setter。

## 统一返回与异常

```java
Result<T>        // code=0 成功，data 为业务数据；失败为非 0 错误码 + message
PageResult<T>    // list / total / pageNum / pageSize / pages
ErrorCode        // 40001 参数、40020 需求状态、40021 时段冲突、40030 资质、40040 订单状态、40100 未登录、40300 无权限、50000 服务端异常
BizMessages      // 所有业务异常的中文文案集中在此（"码管码、话管话"）
```

与前端 `src/utils/request.js` 的约定一致：HTTP 状态一律 200，业务成败看 `body.code`，`40100` 触发前端登出。

## 配置文件与配置类

`src/main/resources/`

| 文件 | 作用 |
|---|---|
| `application.yml` | 8080 端口、`context-path: /api/v1`、Jackson 时间格式、MyBatis-Plus（逻辑删除、驼峰映射、SQL 日志）、Knife4j、`hk.*` 业务参数 |
| `application-dev.yml` | 开发环境：MySQL 连接（库 `housekeeping_match`）、Redis 连接（`localhost:6379`）、JWT 密钥与有效期 |
| `application-prod.yml` | 生产环境：连接池加大、SQL 日志关闭、Knife4j 关闭 |
| `logback-spring.xml` | 控制台 + `logs/hkms.log` 按天滚动 + `logs/error.log` |

`src/main/java/com/hkms/`

| 类 | 作用 |
|---|---|
| `HousekeepingApplication` | 启动类，`@EnableScheduling`、`@MapperScan` |
| `config/SecurityConfig` | 无状态 + BCrypt + `@EnableMethodSecurity`；白名单放行登录、注册、字典、文档，其余 `authenticated()`；`40100/40300` 也按 HTTP 200 返回 |
| `config/JwtAuthFilter` | 解析 `Authorization: Bearer`，写入 `SecurityContext`（`ROLE_ + roleCode`）与 `UserContext` |
| `config/MybatisPlusConfig` | 分页插件（单页上限 100 条） |
| `config/MyMetaObjectHandler` | 自动填充 `createdAt` |
| `config/JacksonConfig` | 时间格式统一；**只保留 `JacksonCustomizer`，不要再手写 `ObjectMapper` Bean**，否则会覆盖 Boot 自动配置导致时间反序列化失败 |
| `config/RedisConfig` | `@EnableCaching` 开启缓存；`RedisTemplate<String,Object>`（key 字符串、value JSON，支持 LocalDateTime）；`RedisCacheManager`（默认 30 分钟过期）。`SkillServiceImpl.getSkillList` 上用 `@Cacheable(cacheNames="skills", key=分类或 all)` 缓存服务项目字典 |
| `config/RedissonConfig` | 创建 `RedissonClient`（单机模式，读 `spring.data.redis.*`），供分布式锁使用 |
| `utils/DistributedLock` | `executeWithLock(lockKey, waitSeconds, leaseSeconds, action)`：`RLock.tryLock` 加锁，`finally` 里校验 `isHeldByCurrentThread()` 后解锁。`WorkerSelfController.accept`（锁 `hk:lock:demand:accept:{demandId}`）与 `OrderController.create`（锁 `hk:lock:demand:order:{demandId}`）调用；加在 Controller 层是为了等 Service 事务提交后再释放锁 |
| `config/Knife4jConfig` | 在线文档分组 + Bearer 认证按钮 |
| `config/WebMvcConfig` | 允许 5173 跨域、`/upload/**` 映射本地上传目录 |
| `config/HkProperties` | `hk.*` 参数绑定：权重 40/25/20/15、topN 10、抽成 0.10、需求超时 120 分钟、健康证提醒 30 天、默认半径 3000 |
| `mq/RankMessageProducer` | 周榜更新消息的生产者：`send(workerId, event)` 往 Redis Stream `hk:mq:worker-rank` 发消息，失败只打日志；`sendAfterCommit(...)` 挂在事务 `afterCommit` 上，等数据库提交后再发 |
| `mq/RankMessageConsumer` | 消费者：`@PostConstruct` 创建消费组 `rank-group`；`@Scheduled(fixedDelay = 1500)` 轮询 `XREADGROUP`，按 workerId 刷新本周榜分数后 `XACK` 确认 |
| `service/LeaderboardServiceImpl` | 钟点工**周榜**（只算本周，周一 00:00 ~ 下周一 00:00）：ZSet `hk:rank:worker:week`，得分 = 本周评价平均分 × 20 + 本周完成订单数；`refreshWorker`（单条刷新）、`settleAndReset`（结算上周存档到 `hk:rank:worker:last` 后清零重建）、`topN`（ZREVRANGE 取前 N 名 + 两段式批量查昵称头像）；`hk:rank:worker:week:tag` 记录榜单所属周一日期，查询/刷新发现不是本周自动重建 |
| `task/LeaderboardWeekTask` | 周榜定时任务：`@Scheduled(cron = "0 0 0 * * MON")` 每周一 00:00 调 `leaderboardService.settleAndReset()` 结算并清零 |
| `utils/DistributedLock` | 重写：加锁工具 `executeWithLock(lockKey, waitSeconds, leaseSeconds, action)`，用 Redisson `RLock.tryLock` 加锁，`finally` 里校验 `isHeldByCurrentThread()` 后解锁；调用点：`WorkerSelfController.accept`（`hk:lock:demand:accept:{demandId}`）、`OrderController.create`（`hk:lock:demand:order:{demandId}`） |

## 启动方式

MySQL 建库（执行 `schema.sql`）→ `mvn spring-boot:run` 或直接跑 jar → 打开 `http://localhost:8080/api/v1/doc.html`。

注意：本机 `D:\Dev-Tools\apache-maven-3.6.3` 是空壳，必须用 IDEA 自带 Maven 或命令行指定 `C:\Program Files\JetBrains\IntelliJ IDEA 2025.1.1.1\plugins\maven\lib\maven3\bin\mvn.cmd`。
