# 便民钟点工服务匹配管理系统

面向社区居民与钟点工的家政服务撮合平台。居民发布保洁、做饭、看护等需求，系统按服务项目、时间、距离综合排序推荐候选钟点工；钟点工接单后完成服务，居民确认并评价。

> 广州华商学院 计算机科学与技术专业毕业设计项目

## 功能概览

| 角色 | 主要功能 |
|---|---|
| 居民 | 注册登录、维护服务地址、发布需求、查看候选钟点工、下单、模拟支付、评价 |
| 钟点工 | 注册与资质提交、维护资料与服务范围、抢单大厅、接单、更新订单状态、查看收益 |
| 管理员 | 钟点工资质审核 |

系统按 **11 张表 / 21 个接口 / 11 个页面** 的规模实现，聚焦"注册 → 发布需求 → 选人下单 → 接单完成 → 评价"这一条核心闭环。

## 技术栈

**后端**

- Spring Boot 3.2.5 + Java 17
- MyBatis-Plus 3.5.7（条件构造器，无手写 CRUD SQL）
- MySQL 8.0 + Redis
- Spring Security + JWT（jjwt 0.12.5）实现无状态鉴权
- Knife4j（OpenAPI 3）在线接口文档
- Lombok、Bean Validation

**前端**

- Vue 3 + Vite
- Element Plus、Pinia、ECharts
- axios 统一请求封装，40100 自动跳登录
- 内置 Mock 层，可脱离后端独立演示

## 目录结构

```
.
├── backend/                 后端工程（Maven）
│   ├── src/main/java/com/hkms/
│   │   ├── controller/      接口层
│   │   ├── service/         业务层
│   │   ├── mapper/          数据访问层
│   │   ├── entity/          数据库实体
│   │   ├── dto/ vo/          入参 / 出参对象
│   │   ├── common/          统一返回、异常、用户上下文
│   │   ├── config/          安全、MyBatis-Plus、Knife4j 等配置
│   │   └── utils/           JWT、密码加密工具
│   ├── sql/                 增量迁移脚本
│   └── pom.xml
├── frontend/                前端工程（Vue 3 + Vite）
│   └── src/{api,mock,router,stores,views}
├── schema.sql               建库建表与初始化数据
├── 接口文档.md               21 个接口的参数与返回说明
├── 项目精简版设计说明.md      范围裁剪、简历写法与答辩要点
├── 前端使用说明.html          前端操作演示
└── *.docx                   需求规格说明书、数据库设计说明书
```

## 已实现接口

| 编号 | 接口 | 说明 |
|---|---|---|
| A01 | `POST /auth/register` | 手机号注册，职责分离生成默认昵称 |
| A02 | `POST /auth/login` | 手机号 + 密码登录，签发 JWT |
| A03 | `GET /users/me` | 当前登录用户信息 |
| R01 | `GET /skills` | 服务项目列表（可按类目筛选） |
| R02 | `GET /workers` | 平台钟点工卡片列表（分页） |
| R03 | `GET /addresses` | 我的服务地址列表 |
| R04 | `POST /addresses` | 新增服务地址（默认地址互斥） |

其余 R05–R12、W01–W05、M01–M02 按计划依次实现，详见 `接口文档.md`。

## 快速开始

**1. 准备数据库**

```bash
mysql -u root -p < schema.sql
```

默认库名 `housekeeping_match`，初始化包含 3 个演示账号（口令均为 `123456`）：

| 手机号 | 角色 |
|---|---|
| 13800000001 | 居民 |
| 13800000002 | 钟点工（已过审） |
| 13800000000 | 管理员 |

**2. 启动后端**

用 IDEA 打开 `backend`，确认 JDK 17、工作目录为 `backend`，运行 `com.hkms.HousekeepingApplication`。接口地址 `http://localhost:8080/api/v1`，在线文档 `http://localhost:8080/api/v1/doc.html`。

**3. 启动前端**

```bash
cd frontend
npm install
npm run dev
```

默认 `VITE_USE_MOCK=true`，前端走本地 Mock，无需后端即可演示；真联调时改为 `false`，并确保后端已启动。

## 鉴权设计

- 登录成功后服务端签发 JWT，`subject` 存用户 ID，`role` 存角色编码。
- 过滤器解析令牌后写入 `SecurityContext` 与 ThreadLocal 用户上下文，业务层通过 `UserContext.userId()` 获取当前用户，**不接受前端传入的 userId**。
- 统一返回体 `{code, message, data}`，HTTP 恒 200，未登录返回 `40100`，无权限返回 `40300`。

## 文档

- `接口文档.md` —— 每个接口的参数、返回与错误码
- `项目精简版设计说明.md` —— 范围裁剪理由、简历写法、答辩问答
- `便民钟点工服务匹配管理系统_需求规格说明书.docx` —— 后端开发需求说明
- `便民钟点工服务匹配管理系统_数据库设计说明书.docx` —— 表结构与外键说明

## 作者

莫德江 · 广州华商学院 2023 级计算机科学与技术
