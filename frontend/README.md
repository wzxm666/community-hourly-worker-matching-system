# 便民钟点工服务匹配管理系统 前端

Vue 3 + Vite + Element Plus，按《需求规格说明书》第 5 章功能与第 8 章接口文档实现，覆盖**管理端、居民端、钟点工端**三个角色的 Web 界面。

## 快速启动

```bash
cd frontend
npm install
npm run dev          # 默认 http://localhost:5173
npm run build        # 产物在 dist/
```

首次启动已内置 86 个依赖，若换机器重新安装即可。

## 演示账号（口令均为 123456）

| 角色 | 手机号 | 昵称 | 可访问菜单 |
|---|---|---|---|
| 居民 | 13800000001 | 演示居民01 | 服务项目、我的地址、发布需求、我的需求、我的订单、投诉建议 |
| 钟点工 | 13800000002 | 王阿姨 | 服务项目、资质与技能、接单大厅、我的接单、收入结算、我的评价 |
| 管理员 | 13800000000 | 演示管理员 | 服务项目、用户管理、资质审核、订单管理、投诉处理、公告管理、运营看板、角色权限、操作日志 |

登录页提供三个“一键填入”按钮，点一下再登录即可。

## 与后端对接

项目默认走**本地模拟后端**（`src/mock/index.js`），不启动 Spring Boot 也能完整走通“发需求 → 候选推荐 → 下单 → 模拟支付 → 履约 → 评价 → 结算”全流程，数据存 `localStorage`。

对接真实后端只需两步：

1. 修改 `.env`：`VITE_USE_MOCK=false`
2. 确认后端跑在 `http://localhost:8080`（`vite.config.js` 已把 `/api` 代理过去）；接口路径与 `接口文档.md` 完全一致，前缀 `/api/v1`。

想恢复初始演示数据：浏览器控制台执行 `localStorage.removeItem('hk_mock_db')` 后刷新。

## 目录结构

```
frontend/
├─ .env                    # VITE_USE_MOCK 开关
├─ vite.config.js          # 别名 @ 与 /api 代理
└─ src/
   ├─ main.js / App.vue / style.css
   ├─ api/index.js         # 全部接口函数（A/R/W/M 四组，与接口文档一一对应）
   ├─ utils/request.js     # axios 封装：Bearer 令牌、统一响应体、错误码提示、401 自动登出
   ├─ mock/index.js        # 模拟后端：21 张表口径的内存数据 + 推荐规则实现
   ├─ stores/user.js       # Pinia：登录态、角色、昵称
   ├─ router/index.js      # 路由与角色守卫（越权自动回首页）
   ├─ views/
   │  ├─ Login.vue / Layout.vue / Home.vue
   │  ├─ resident/  Address · Demand · DemandList · Candidates · Order · Complaint
   │  ├─ worker/    Profile · Hall · Order · Income · Review
   │  └─ admin/     User · Audit · Order · ComplaintManage · Notice · Stats · Role · Log
   └─ README 同目录的《接口文档.md》《需求规格说明书》为唯一口径
```

## 界面与需求文档的对应

| 需求编号 | 界面 |
|---|---|
| FR-01 / FR-03 | Home.vue 服务项目卡片、公告时间线 |
| FR-07 | resident/Address.vue 地址增删改、默认地址、经纬度 |
| FR-08 | resident/Demand.vue 发布需求（多选技能、时段、预算） |
| FR-09 | resident/Candidates.vue 候选推荐（排名、距离、四项得分、加权总分、刷新重算、无候选原因） |
| FR-10 / FR-11 / FR-12 | resident/Order.vue 下单、模拟支付（三渠道）、取消、确认完成 |
| FR-13 | resident/Order.vue 评价弹窗（星级、标签、匿名） |
| FR-14 | resident/Complaint.vue 投诉提交与进度查看 |
| FR-16 / FR-17 / FR-18 / FR-19 / FR-20 | worker/Profile.vue 五个页签：资料、健康证、技能、时段、半径 |
| FR-21 / FR-22 | worker/Hall.vue 接单大厅、worker/Order.vue 开始服务与提交完成 |
| FR-23 / FR-24 | worker/Income.vue 收入结算、worker/Review.vue 评价回复 |
| FR-25 — FR-33 | admin/ 下八个页面，含资质审核驳回必填原因、投诉处理状态流转、统计看板 ECharts |

## 已实现的业务校验（前后端一致的口径）

- 技能必须覆盖需求单全部项目才进入候选；半径用 Haversine 计算；时段需落在可服务时段内且不与已接订单冲突；资质未通过或健康证过期直接排除。
- 排序权重 40/25/20/15 存于参数（`sys_param`），界面写明“评价 40% / 完成率 25% / 响应 20% / 价格 15%”。
- 一条需求只能成单一次（重复下单提示“该需求已被接单或已关闭”）；一单一评（二次评价提示“该订单已评价”）。
- 时段重叠、驳回不填原因、退款金额超额、投诉置为已处理不填结果，均会被拦下并给出中文提示。
- 支付、退款、结算页面统一标注“模拟”，不出现真实资金字样。

## 说明

开题报告的技术栈是“管理端 Vue 3 + Vite + Element Plus，居民端/钟点工端 uni-app（小程序 + H5）”。本次交付先用 **Vue + Element Plus 完成三端 Web 版**，便于一台电脑完成答辩演示；`api/index.js` 与 `utils/request.js` 可直接复用，后续按需把 resident/worker 两组页面迁到 uni-app，接口路径无需改动。

## 自测情况

- `npm run build` 通过（含 ECharts 的统计页单独分包）。
- 模拟后端用 Node 跑过 30 项接口断言：登录鉴权、地址、发需求、候选排序、下单幂等、模拟支付、履约状态流转、时段重叠拦截、评价与重复评价拦截、资质审核与驳回校验、调度、退款、统计、权限绑定、日志，全部通过。
