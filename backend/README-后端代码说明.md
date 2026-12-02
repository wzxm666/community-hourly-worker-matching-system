# 后端代码说明（实体类 / 输入类 / 输出类）

## 目录结构

```
backend/
├─ pom.xml                                  Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL + Redis + Security + JWT + Knife4j
└─ src/main/java/com/hkms/
   ├─ entity/   21 个实体类，与 schema.sql 的 21 张表一一对应
   ├─ dto/      34 个输入类（XxxDto / XxxQuery / XxxItem）
   ├─ vo/       27 个输出类（XxxVo）
   └─ common/   Result、PageResult、ErrorCode、BizException
```

包名 `com.hkms`，如需改名只需全文替换 `com.hkms`。

## 实体类（entity）

| 表 | 类 | 备注 |
|---|---|---|
| sys_user | SysUser | `deleted` 加 `@TableLogic`（逻辑删除） |
| sys_role | SysRole | |
| sys_user_role | SysUserRole | |
| sys_permission | SysPermission | |
| sys_role_permission | SysRolePermission | |
| sys_param | SysParam | |
| skill | Skill | |
| worker_profile | WorkerProfile | |
| worker_skill | WorkerSkill | |
| worker_schedule | WorkerSchedule | |
| resident_address | ResidentAddress | `deleted` 加 `@TableLogic` |
| demand | Demand | |
| demand_skill | DemandSkill | |
| match_record | MatchRecord | |
| service_order | ServiceOrder | |
| payment_record | PaymentRecord | |
| settlement_record | SettlementRecord | |
| review | Review | |
| complaint | Complaint | |
| notice | Notice | |
| ops_log | OpsLog | |

约定：

- 主键统一 `@TableId(value = "id", type = IdType.AUTO)`，类型 `Long`。
- 金额 `DECIMAL` → `BigDecimal`；`DATETIME` → `LocalDateTime`；`DATE` → `LocalDate`；`TIME` → `LocalTime`。
- `created_at` 加 `@TableField(fill = FieldFill.INSERT)`，`updated_at` 加 `FieldFill.INSERT_UPDATE`，需要配一个 `MyMetaObjectHandler` 自动填充（这一步属于你要写的业务代码）。
- `bigint unsigned` 在 Java 侧仍用 `Long`（数值范围足够，不做无符号映射）。

## 输入类（dto）

命名规则：写操作用 `XxxDto` / `XxxSaveDto`，列表查询用 `XxxQueryDto`（继承 `PageQuery`，含 `pageNum`、`pageSize`），批量子项用 `XxxItem`。

校验全部用 `jakarta.validation`，字段注释即需求文档里的校验规则：

- 登录 `LoginDto`、注册 `RegisterDto`、资料 `UpdateProfileDto`
- 地址 `AddressSaveDto`
- 需求 `DemandCreateDto`（skillIds 1-5 项、addressId 必填、起止时间必填）、`DemandQueryDto`
- 订单 `OrderCreateDto`、`OrderQueryDto`、`OrderCancelDto`、`OrderDispatchDto`、`OrderRefundDto`
- 支付 `PaymentDto`（channel 1-3）
- 评价 `ReviewCreateDto`（score 1-5）、`ReviewReplyDto`
- 投诉 `ComplaintCreateDto`（描述 10-500 字、图片≤3 张）、`ComplaintHandleDto`、`ComplaintQueryDto`
- 钟点工档案 `WorkerProfileSaveDto`（身份证 18 位校验）、`HealthCertSaveDto`、`WorkerSkillSaveDto`、`WorkerScheduleSaveDto`（HH:mm 格式）、`WorkerRadiusDto`
- 大厅 `HallQueryDto`
- 管理端 `WorkerAuditDto`、`UserStatusDto`、`UserQueryDto`、`AuditQueryDto`、`NoticeSaveDto`、`RolePermissionDto`、`OpsLogQueryDto`、`StatsQueryDto`

## 输出类（vo）

- 认证与资料：`LoginVo`、`UserVo`、`UploadVo`
- 基础数据：`SkillVo`、`AddressVo`、`WorkerCardVo`
- 需求与匹配：`DemandVo`、`CandidateVo`、`CandidateListVo`、`HallDemandVo`
- 交易：`OrderVo`、`PaymentVo`、`IncomeItemVo`、`IncomeSummaryVo`
- 评价与投诉：`ReviewVo`、`WorkerReviewVo`、`ComplaintVo`
- 钟点工：`WorkerProfileVo`、`WorkerSkillVo`、`WorkerScheduleVo`
- 管理端：`StatsOverviewVo`、`TrendPointVo`、`DistributionVo`、`AuditItemVo`、`RoleVo`、`PermissionVo`、`OpsLogVo`

约定：

- 时间统一用 `LocalDateTime` / `LocalDate`，序列化格式由全局 Jackson 配置成 `yyyy-MM-dd HH:mm:ss`。
- 脱敏字段（手机号、身份证、健康证号）在 VO 里已是“脱敏后的值”，由 Service 组装时处理。
- 逗号分隔的字符串字段（`review.tags`、`complaint.images`）在 VO 里是 `List<String>`，由 Service 转换。

## 统一返回

```java
Result<T>        // code=0 成功，data 为业务数据；失败为非 0 错误码 + message
PageResult<T>    // list / total / pageNum / pageSize / pages
ErrorCode        // 40001 参数、40020 需求状态、40040 订单状态、40100 未登录、40300 无权限……
```

与前端 `src/utils/request.js` 的约定一致：HTTP 状态一律 200，业务成败看 `body.code`，`40100` 触发前端登出并返回 `body.data`。

## 配置文件与配置类

`src/main/resources/`

| 文件 | 作用 |
|---|---|
| `application.yml` | 公共配置：8080 端口、`context-path: /api/v1`、Jackson 时间格式、MyBatis-Plus、Knife4j、`hk.*` 业务参数、日志级别 |
| `application-dev.yml` | 开发环境：MySQL 连接（库 `housekeeping_match`，root/123456）、Redis 本机、JWT 密钥与有效期 |
| `application-prod.yml` | 生产环境：连接池加大、SQL 日志关闭、Knife4j 关闭 |
| `logback-spring.xml` | 控制台 + `logs/hkms.log` 按天滚动（50MB/文件，留 30 天）+ `logs/error.log` 单独留 60 天 |

`src/main/java/com/hkms/`

| 类 | 作用 |
|---|---|
| `HousekeepingApplication` | 启动类，开了 `@EnableScheduling`（需求超时、健康证提醒等定时任务要用） |
| `config/MybatisPlusConfig` | 分页插件（上限 100 条/页）、乐观锁、`@MapperScan("com.hkms.mapper")` |
| `config/MyMetaObjectHandler` | 自动填充 `createdAt` / `updatedAt` |
| `config/JacksonConfig` | `LocalDateTime` → `yyyy-MM-dd HH:mm:ss`，`LocalDate` → `yyyy-MM-dd`，`LocalTime` → `HH:mm` |
| `config/RedisConfig` | `RedisTemplate<String,Object>`，key 为 String、value 为 JSON |
| `config/Knife4jConfig` | 文档按居民端/钟点工端/管理端/公共分四组，带 Bearer 认证按钮 |
| `config/WebMvcConfig` | 允许 5173 跨域、`/upload/**` 映射到本地上传目录 |
| `config/HkProperties` | `hk.*` 参数绑定（权重 40/25/20/15、topN 10、抽成 0.10、需求超时 120 分钟、健康证提醒 30 天、默认半径 3000） |
| `config/SecurityConfig` | **骨架**：无状态 + BCrypt，目前全部放行；接入 JWT 后把 `anyRequest().permitAll()` 改成 `.authenticated()` 并挂上过滤器 |

启动顺序：MySQL 建好库（已跑过 schema.sql）→ 确认 Redis 在跑 → `mvn spring-boot:run` → 打开 `http://localhost:8080/api/v1/doc.html`。

## 还没写（按你的分工，属于后端实现部分）

1. `com.hkms.mapper`：21 个 `BaseMapper` 接口 + 少量自定义 SQL（候选匹配、看板统计）。
2. `com.hkms.service` / `service.impl`：业务逻辑、事务边界。
3. `com.hkms.controller`：按《接口文档.md》46 个接口落 RESTful 路径。
4. `config`：`MybatisPlusConfig`（分页插件、乐观锁）、`MyMetaObjectHandler`、`SecurityConfig`、`JacksonConfig`、`Knife4jConfig`、`RedisConfig`。
5. `security`：`JwtUtil`、`JwtAuthenticationFilter`、`GlobalExceptionHandler`。
6. `resources/application.yml`：数据源、Redis、MyBatis-Plus、JWT 密钥、参数与需求文档保持一致。

需要我继续补哪一层，直接说模块名即可。
