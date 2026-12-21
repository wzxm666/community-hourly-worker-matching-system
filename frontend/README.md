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

**美团式地址定位（后端调腾讯地图）**：「资质与技能 → 接单范围」提供两种选地址方式——① 点「定位当前位置」：优先用浏览器定位拿到经纬度，再由后端逆地址解析成中文地址，拿不到定位权限时自动退化为按网络 IP 粗略定位（省市区级）；② 在地址框输入小区/街道/大厦关键词，后端调腾讯地图地点联想接口返回候选列表，点一条即可回填地址和经纬度。也可以直接手输完整地址保存，后端会调地理编码接口换成经纬度存库（解析失败时按广州 11 区区中心兜底）。订单匹配时统一按经纬度计算距离。Key 配在后端 `application.yml` 的 `hk.tencent-map.key`（也可用环境变量 `TENCENT_MAP_KEY` 覆盖），前端不显示地图、不需要配置 Key。腾讯 WebService 接口有每日调用额度，返回 121 时联想/定位会降级提示，等额度恢复或更换 Key 即可，不影响手动保存。

## 目录结构

```
frontend/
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
