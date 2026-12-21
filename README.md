# 便民钟点工服务匹配管理系统

面向社区居民与钟点工的家政服务撮合平台。居民发布保洁、做饭、看护等需求，系统按服务项目、时间、距离综合排序推荐候选钟点工；钟点工接单后上门完成服务，居民确认并评价。

> 广州华商学院 计算机科学与技术专业毕业设计项目

## 功能概览

| 角色 | 主要功能 |
|---|---|
| 居民 | 注册登录、维护服务地址、发布需求、查看候选钟点工、下单、模拟支付、取消/确认完成、评价 |
| 钟点工 | 注册、维护资料与健康证、维护技能与可服务时段、设置接单半径、抢单大厅接单、开始/完成服务 |
| 管理员 | 钟点工资质审核（通过/驳回），查看待审列表 |

系统按 **14 张表 / 30 个接口 / 11 个页面** 的规模实现，聚焦「注册 → 发布需求 → 选人下单 → 模拟支付 → 接单上门 → 完成 → 评价」这一条可演示的完整闭环。

## 技术栈

**后端**

- Spring Boot 3.2.5 + Java 17
- MyBatis-Plus 3.5.7（Lambda 条件构造器，无手写 CRUD SQL）
- MySQL 8.0（InnoDB / utf8mb4，14 张表）
- Spring Security + JWT（jjwt 0.12.5）无状态鉴权 + `@PreAuthorize` 方法级权限
- Knife4j（OpenAPI 3）在线接口文档
- Lombok、Bean Validation
- Redis：Spring Cache 缓存技能字典（`@Cacheable`，30 分钟过期）+ Redisson 分布式锁（抢单、下单防并发）+ Redis Stream 消息队列（周榜异步更新）+ Redis ZSet 周榜（每周一 00:00 结算清零）

**前端**

- Vue 3 + Vite
- Element Plus、Pinia、ECharts
- axios 统一封装，`code` 非 0 统一提示，`40100` 跳登录
- 保留 Mock 层（`src/mock/index.js`）用于离线演示，默认关闭

## 目录结构

```
.
├── backend/                       后端工程（Maven）
│   ├── src/main/java/com/hkms/
│   │   ├── controller/            接口层（11 个 Controller，30 个接口）
│   │   ├── service/ + impl/       业务层
│   │   ├── mapper/                数据访问层（MyBatis-Plus BaseMapper）
│   │   ├── entity/                数据库实体（11 个）
│   │   ├── dto/ vo/               入参 / 出参对象
│   │   ├── common/                统一返回、错误码、业务文案、用户上下文
│   │   ├── config/                安全、MyBatis-Plus、Jackson、Knife4j、Redis/Redisson 配置
│   │   ├── mq/                    Redis Stream 消息队列（周榜更新消息生产者 / 消费者）
│   │   ├── task/                  定时任务（周榜每周一 00:00 结算清零）
│   │   └── utils/                 JWT、密码加密、分布式锁工具
│   ├── sql/                       增量迁移脚本
│   └── pom.xml
├── frontend/                      前端工程（Vue 3 + Vite）
│   └── src/{api,mock,router,stores,views}
├── schema.sql                     建库建表 + 字典/演示账号初始化（14 张表）
├── docs/                          文档目录
│   ├── 接口文档.md                 接口清单、通用约定与错误码
│   ├── 接口文档-Apifox.json        OpenAPI 3 契约，可直接导入 Apifox
│   ├── 项目精简版设计说明.md        范围裁剪、简历写法与答辩要点
│   ├── 前端使用说明.html           前端操作演示
│   ├── images/                    页面截图
│   └── *.docx                     需求规格说明书、数据库设计说明书
```

## 已实现接口（30 个）

后端启动后 `context-path=/api/v1`，下表路径省略前缀；在线文档 `http://localhost:8080/api/v1/doc.html`。

**认证与用户（3）**

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/auth/register` | 手机号注册，按 roleCode 区分居民/钟点工 |
| POST | `/auth/login` | 手机号 + 密码登录，签发 JWT |
| GET | `/users/me` | 当前登录用户信息 |

**公共字典（3）**

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/skills` | 服务项目列表（可按类目筛选，Redis 缓存） |
| GET | `/workers` | 平台钟点工卡片列表（分页） |
| GET | `/workers/ranking` | 钟点工口碑周榜（Redis ZSet，只算本周，前 N 名，公开） |

**居民端（11）**

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/addresses` | 我的服务地址 |
| POST | `/addresses` | 新增地址（默认地址互斥） |
| PUT | `/addresses/{id}` | 修改地址（校验归属） |
| DELETE | `/addresses/{id}` | 删除地址（逻辑删除） |
| POST | `/demands` | 发布需求（校验技能、时段、时间合法性） |
| GET | `/demands` | 我的需求列表（可按状态筛选） |
| GET | `/demands/{id}/candidates` | 候选钟点工（硬过滤 + 加权排序取 topN） |
| POST | `/orders` | 下单（Redisson 分布式锁 + 条件更新，一单一需求） |
| GET | `/orders` | 我的订单 |
| PUT | `/orders/{id}/cancel` | 取消订单（区分已支付/未支付） |
| PUT | `/orders/{id}/finish` | 确认完成 |

**支付与评价（2）**

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/payments/mock` | 模拟支付，写流水 + 订单转「待服务」 |
| POST | `/reviews` | 提交评价，增量刷新钟点工平均星级 |

**钟点工端（9）**

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/worker/detail` | 我的资质档案详情 |
| PUT | `/worker/profile` | 保存基本资料（改后重新进审核） |
| PUT | `/worker/health-cert` | 保存健康证信息 |
| PUT | `/worker/skills` | 保存技能（最多 5 项） |
| PUT | `/worker/schedules` | 保存可服务时段（校验时段合法） |
| PUT | `/worker/radius` | 设置接单半径 |
| GET | `/worker/demands` | 抢单大厅（可接需求列表） |
| POST | `/worker/orders/accept` | 抢单（Redisson 分布式锁 + 条件更新 + 唯一索引防重复接单） |
| PUT | `/worker/orders/{id}/status` | 开始服务 / 完成服务 |

**管理端（2）**

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/admin/workers/audits` | 待审核钟点工列表（身份证号脱敏） |
| PUT | `/admin/workers/{id}/audit` | 审核通过 / 驳回（驳回须填意见） |

> 未实现：用户管理、订单调度、退款、投诉处理、公告、统计看板、角色权限、操作日志等管理端扩展接口。前端 `api/index.js` 里预留了调用，后端未提供，会返回 `50000 服务端异常`。

## 核心机制

1. **候选推荐**：六条硬过滤（资质通过、健康证未过期、技能全覆盖、距离 ≤ 半径、排班覆盖时段、无撞单）→ 四维打分（评价 40%、完成率 25%、响应速度 20%、价格优势 15%）→ 取 top 10。距离用 Haversine 公式在内存中计算，权重配置在 `application.yml` 的 `hk.match.*`。
2. **金额规则**：订单金额 = 主技能单价 × 时长；平台抽成 10%，钟点工实收 90%。
3. **并发控制（两层）**：第一层用 Redisson 分布式锁（锁名 `hk:lock:demand:accept:{demandId}` / `hk:lock:demand:order:{demandId}`，抢不到锁 2 秒后报"当前操作人数较多"），同一需求同一时刻只放一个请求进来；第二层数据库兜底：下单、抢单、支付、状态流转全部走「带条件的 UPDATE + 判断影响行数」，配合 `service_order.demand_id` 唯一索引，保证同一需求不会生成两条订单。锁加在 Controller 层，等 Service 的 `@Transactional` 提交后才释放。
4. **权限**：JWT 过滤器解析令牌写入 `SecurityContext`，角色映射为 `ROLE_XXX`；接口用 `@PreAuthorize("hasRole('RESIDENT'/'WORKER'/'ADMIN')")` 控制，userId 一律取自 `UserContext`，不接受前端传入。
5. **缓存**：技能字典 `GET /skills` 用 Spring Cache + Redis 缓存（`@Cacheable(cacheNames="skills")`，key 为 `all` 或分类名，30 分钟过期）；服务项目是只读字典，避免每次首页都查库。
6. **消息队列 + 周榜**：Redis Stream `hk:mq:worker-rank` 作为消息队列，订单完成 / 提交评价后（事务提交后）由生产者发一条 `{workerId, event}` 消息；消费者 `@Scheduled` 每 1.5 秒轮询消费组 `rank-group`，按 workerId 从数据库重算分数写入 ZSet `hk:rank:worker:week` 并 XACK。**周榜只统计本周（周一 00:00 ~ 下周一 00:00）**：本周得分 = 本周评价平均分 × 20 + 本周完成订单数；`task/LeaderboardWeekTask` 每周一 00:00 把上周榜存档到 `hk:rank:worker:last` 再清零重建；ZSet 用 `hk:rank:worker:week:tag` 记录所属周一日期，不是本周会自动重建。`GET /workers/ranking` 用 ZREVRANGE 取前 N 名。

## 快速开始

**1. 准备数据库**

```bash
mysql -u root -p < schema.sql
```

默认库名 `housekeeping_match`，脚本会建 14 张表并写入服务项目字典、角色字典、公告与 3 个演示账号（口令均为 `123456`）：

| 手机号 | 角色 | 说明 |
|---|---|---|
| 13800000001 | 居民 | 演示居民 |
| 13800000002 | 钟点工 | 演示钟点工（已过审，含技能与坐标） |
| 13800000000 | 管理员 | 用于资质审核 |

**2. 启动 Redis**

本机启动 Redis（默认 `localhost:6379`，与 `application-dev.yml` 的 `spring.data.redis.*` 一致）。技能字典缓存和抢单分布式锁都依赖它，未启动时 `/skills` 和抢单/下单接口会报错。

**3. 启动后端**

用 IDEA 打开 `backend`，确认 JDK 17、工作目录为 `backend`，运行 `com.hkms.HousekeepingApplication`；或直接运行打包好的 jar：

```bash
java -jar backend/target/housekeeping-match-1.0.0.jar
```

接口地址 `http://localhost:8080/api/v1`，在线文档 `http://localhost:8080/api/v1/doc.html`。

**4. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

`.env` 中 `VITE_USE_MOCK=false`（默认走真后端）。如需脱离后端独立演示，改成 `true` 并重启 dev server。

## 鉴权设计

- 登录成功后签发 JWT，payload 只放 `userId`、`username`、`roleCode` 与过期时间，不放权限列表。
- `JwtAuthFilter` 解析令牌后写入 `SecurityContext` 与 ThreadLocal 用户上下文，业务层通过 `UserContext.userId()` 获取当前用户。
- 统一返回体 `{code, message, data}`，HTTP 恒 200：未登录 `40100`，无权限 `40300`，业务错误集中在 `40020`/`40040` 等业务码。
- 角色与错误码、文案分三层管理：`ErrorCode` 管码，`BizMessages` 管中文文案，DTO 注解管参数格式校验。

## 说明

- 支付、退款、实名认证、健康证核验均为**模拟流程**，不接入真实第三方渠道与官方核验，返回数据与界面均标注"模拟"。
- 需求超时、待支付自动取消目前靠 `expire_time`/创建时间在查询时过滤，未接入定时任务。
- 候选推荐结果实时计算，不落库（原 `match_record` 表已从设计中移除）。
- 消息队列用的是 Redis 5.0 自带的 Stream（消费组 + XACK），未额外部署 RabbitMQ/RocketMQ；排行榜用 Redis ZSet 做周榜，`@Scheduled` 每周一 00:00 结算清零，跨周查询自动重建兜底，上周榜单存档在 `hk:rank:worker:last`。

## 文档

- `docs/接口文档.md` —— 接口清单、通用约定与错误码
- `docs/接口文档-Apifox.json` —— OpenAPI 3 契约，可导入 Apifox/Postman
- `docs/项目精简版设计说明.md` —— 范围裁剪、简历写法、答辩问答
- `docs/便民钟点工服务匹配管理系统_需求规格说明书.docx` —— 需求说明
- `docs/便民钟点工服务匹配管理系统_数据库设计说明书.docx` —— 表结构与外键说明
