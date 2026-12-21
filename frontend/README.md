# 便民钟点工服务匹配管理系统 前端

Vue 3 + Vite + Element Plus，覆盖**居民端、钟点工端、管理端**三个角色，共 11 个页面（含 1 个隐藏路由）。

## 快速启动

```bash
cd frontend
npm install
npm run dev          # 默认 http://localhost:5173
npm run build        # 产物在 dist/
```

## 演示账号（口令均为 123456）

| 角色 | 手机号 | 昵称 | 可访问菜单 |
|---|---|---|---|
| 居民 | 13800000001 | 演示居民01 | 服务与钟点工、发布需求、我的需求、我的订单、我的地址 |
| 钟点工 | 13800000002 | 演示钟点工01 | 服务与钟点工、资质与技能、接单大厅、我的接单 |
| 管理员 | 13800000000 | 演示管理员 | 服务与钟点工、资质审核 |

登录页提供三个"一键填入"按钮，点一下再登录即可。

## 与后端对接

`.env` 中 `VITE_USE_MOCK=false`，默认直接调真后端（`http://localhost:8080`，`vite.config.js` 已把 `/api` 代理过去，接口前缀 `/api/v1`）。

需要脱离后端演示时，把 `.env` 改成 `VITE_USE_MOCK=true` 并重启 dev server，`src/mock/index.js` 会用 `localStorage` 内的数据模拟全部接口。

> 页面顶部的"模拟数据"标签是写死的提示文案，不代表当前是否走 Mock；真正生效的是 `.env` 里的开关。

**腾讯地图（可选）**：`.env` 中 `VITE_TENCENT_MAP_KEY` 填上到 https://lbs.qq.com 免费申请的 Web 端（JS API）Key 后，「资质与技能 → 接单范围」会用腾讯地图展示接单中心（点击地图选点 + 蓝色圆圈显示服务半径，并自动逆地址解析出中文地址）；不填 Key 时自动降级为广州 11 区下拉选择，功能不受影响。改完 `.env` 需重启 `npm run dev`。

## 目录结构

```
frontend/
├─ .env                    # VITE_USE_MOCK 开关、VITE_TENCENT_MAP_KEY（腾讯地图 Key）
├─ src/components/TencentMapPicker.vue  # 腾讯地图选点组件（无 Key 自动降级为选区域）
├─ vite.config.js          # 别名 @ 与 /api 代理
└─ src/
   ├─ main.js / App.vue / style.css
   ├─ api/index.js         # 全部接口函数，与后端 29 个接口一一对应
   ├─ utils/request.js     # axios 封装：Bearer 令牌、统一响应体、错误码提示、40100 自动登出
   ├─ mock/index.js        # 可选模拟后端（离线演示用）
   ├─ stores/user.js       # Pinia：登录态、角色、昵称
   ├─ router/index.js      # 11 个页面 + 角色守卫（越权自动回首页）
   └─ views/
      ├─ Login.vue / Layout.vue / Home.vue
      ├─ resident/  Address · Demand · DemandList · Candidates · Order
      ├─ worker/    Profile · Hall · Order
      └─ admin/     Audit
```

## 页面清单

| 页面 | 路由 | 角色 | 依赖接口 |
|---|---|---|---|
| 登录 / 注册 | /login | 全部 | `POST /auth/login`、`POST /auth/register` |
| 服务与钟点工 | /app/home | 全部 | `GET /skills`、`GET /workers` |
| 发布需求 | /app/demand | 居民 | `GET /addresses`、`POST /demands` |
| 我的需求 | /app/demand/list | 居民 | `GET /demands` |
| 候选推荐 | /app/candidates/:demandId | 居民（隐藏） | `GET /demands/{id}/candidates`、`POST /orders` |
| 我的订单 | /app/order | 居民 | `GET /orders`、`POST /payments/mock`、`PUT /orders/{id}/cancel`、`PUT /orders/{id}/finish`、`POST /reviews` |
| 我的地址 | /app/address | 居民 | `GET/POST/PUT/DELETE /addresses` |
| 资质与技能 | /app/worker/profile | 钟点工 | `GET /worker/detail`、`PUT /worker/profile|health-cert|skills|schedules|radius` |
| 接单大厅 | /app/worker/hall | 钟点工 | `GET /worker/demands`、`POST /worker/orders/accept` |
| 我的接单 | /app/worker/order | 钟点工 | `GET /orders`、`PUT /worker/orders/{id}/status` |
| 资质审核 | /app/admin/audit | 管理员 | `GET /admin/workers/audits`、`PUT /admin/workers/{id}/audit` |

## 已实现的业务口径（与后端一致）

- 技能必须覆盖需求单全部项目才进入候选；距离用 Haversine 计算并按各自接单半径过滤；时段需落在可服务时段内且不与已接订单冲突；资质未通过或健康证过期直接排除。
- 排序权重 40/25/20/15 配置在后端 `application.yml` 的 `hk.match.*`，界面写明"评价 40% / 完成率 25% / 响应 20% / 价格 15%"。
- 一条需求只能成单一次（重复下单提示"该需求已被接单或已关闭"）；一单一评（二次评价提示"该订单已评价"）。
- 时段重叠、驳回不填原因、取消已支付订单等都会被后端拦下并返回中文提示，前端统一 toast。
- 支付页面统一标注"模拟"，不出现真实资金字样。

## 说明

开题报告的技术栈是"管理端 Vue 3 + Vite + Element Plus，居民端/钟点工端 uni-app（小程序 + H5）"。本次交付先用 **Vue + Element Plus 完成三端 Web 版**，便于一台电脑完成答辩演示；`api/index.js` 与 `utils/request.js` 可直接复用，后续按需把 resident/worker 两组页面迁到 uni-app，接口路径无需改动。
