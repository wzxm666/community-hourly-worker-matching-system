/**
 * 本地模拟后端（VITE_USE_MOCK 未设为 false 时生效）
 * 数据结构与 schema.sql / 接口文档保持一致，数据持久化在 localStorage
 */
const LS_KEY = 'hk_mock_db'

const SKILLS = [
  { id: 1, code: 'CLEAN_BASIC', name: '日常保洁', category: '保洁', basePrice: 35, unit: '元/小时', description: '地面、台面、卫生间日常清洁' },
  { id: 2, code: 'CLEAN_DEEP', name: '深度保洁', category: '保洁', basePrice: 50, unit: '元/小时', description: '厨房油污、卫生死角深度清理' },
  { id: 3, code: 'CLEAN_GLASS', name: '玻璃门窗清洁', category: '保洁', basePrice: 45, unit: '元/小时', description: '内外窗玻璃与窗框清洁' },
  { id: 4, code: 'WASH_HOME', name: '家电清洗', category: '清洗', basePrice: 60, unit: '元/小时', description: '空调、洗衣机、油烟机拆洗' },
  { id: 5, code: 'WASH_CLOTHES', name: '衣物洗涤整理', category: '清洗', basePrice: 30, unit: '元/小时', description: '洗衣、晾晒、折叠收纳' },
  { id: 6, code: 'COOK_MEAL', name: '做饭与餐具清洁', category: '烹饪', basePrice: 40, unit: '元/小时', description: '家常菜制作与厨房整理' },
  { id: 7, code: 'CARE_ELDER', name: '老人陪护照料', category: '照料', basePrice: 45, unit: '元/小时', description: '陪聊、陪同就医、起居照料' },
  { id: 8, code: 'CARE_CHILD', name: '儿童看护', category: '照料', basePrice: 35, unit: '元/小时', description: '看护、辅导作业、接送' },
  { id: 9, code: 'CARE_PET', name: '宠物照护', category: '其他', basePrice: 30, unit: '元/小时', description: '喂食、遛狗、临时寄养' },
  { id: 10, code: 'MOVE_HELP', name: '搬家协助', category: '其他', basePrice: 50, unit: '元/小时', description: '物品打包、搬运协助' }
]

const PARAMS = { 'weight.review': 40, 'weight.finish': 25, 'weight.response': 20, 'weight.price': 15, 'recommend.topN': 10, 'order.platform.fee.rate': 10, 'demand.expire.minutes': 120 }

const PERMISSIONS = [
  { id: 1, code: 'user:list', name: '用户管理' },
  { id: 2, code: 'worker:audit', name: '资质审核' },
  { id: 3, code: 'demand:list', name: '需求管理' },
  { id: 4, code: 'order:dispatch', name: '订单调度' },
  { id: 5, code: 'complaint:handle', name: '投诉处理' },
  { id: 6, code: 'notice:publish', name: '公告发布' },
  { id: 7, code: 'stats:view', name: '统计看板' },
  { id: 8, code: 'rbac:manage', name: '权限管理' }
]

const pad = (n, len = 4) => String(n).padStart(len, '0')
const nowStr = () => {
  const d = new Date()
  const p = (x) => String(x).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}
const dateStr = (d = new Date()) => {
  const p = (x) => String(x).padStart(2, '0')
  return `${d.getFullYear()}${p(d.getMonth() + 1)}${p(d.getDate())}`
}
const toTs = (s) => new Date(String(s).replace(/-/g, '/')).getTime()

function haversine(lng1, lat1, lng2, lat2) {
  const R = 6371000
  const rad = (x) => (x * Math.PI) / 180
  const dLat = rad(lat2 - lat1)
  const dLng = rad(lng2 - lng1)
  const a = Math.sin(dLat / 2) ** 2 + Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(dLng / 2) ** 2
  return Math.round(2 * R * Math.asin(Math.sqrt(a)))
}

function seed() {
  return {
    users: [
      { userId: 1, phone: '13800000001', password: '123456', nickname: '演示居民01', avatar: '', gender: 2, status: 1, roleCode: 'RESIDENT', createdAt: '2026-11-01 09:00:00' },
      { userId: 2, phone: '13800000002', password: '123456', nickname: '王阿姨', avatar: '', gender: 2, status: 1, roleCode: 'WORKER', createdAt: '2026-11-02 10:20:00' },
      { userId: 3, phone: '13800000000', password: '123456', nickname: '演示管理员', avatar: '', gender: 0, status: 1, roleCode: 'ADMIN', createdAt: '2026-11-01 08:00:00' },
      { userId: 4, phone: '13800000003', password: '123456', nickname: '李叔', avatar: '', gender: 1, status: 1, roleCode: 'WORKER', createdAt: '2026-11-05 14:10:00' },
      { userId: 5, phone: '13800000004', password: '123456', nickname: '陈女士', avatar: '', gender: 2, status: 1, roleCode: 'RESIDENT', createdAt: '2026-11-06 16:30:00' }
    ],
    roles: [
      { id: 1, code: 'RESIDENT', name: '居民用户' },
      { id: 2, code: 'WORKER', name: '钟点工' },
      { id: 3, code: 'ADMIN', name: '平台管理员' }
    ],
    permissions: PERMISSIONS,
    rolePerms: { 1: [], 2: [], 3: [1, 2, 3, 4, 5, 6, 7, 8] },
    skills: SKILLS,
    workers: [
      {
        workerId: 1, userId: 2, nickname: '王阿姨', realName: '王秀兰', idCardNo: '4401831990****2231',
        healthCertNo: 'JK2026000123', healthCertUrl: '', healthCertExpire: '2027-06-30',
        auditStatus: 1, auditRemark: '', auditTime: '2026-11-03 10:00:00', gender: 2, birthYear: 1990, workYears: 6,
        intro: '熟悉日常保洁与家电清洗，做事细致，可自带工具。',
        serviceLng: 113.264385, serviceLat: 23.129112, serviceAddress: '广州市增城区荔城街',
        serviceRadius: 5000, ratingAvg: 4.9, ratingCount: 12, orderCount: 18, acceptRate: 96.5, avgResponseSec: 45,
        skills: [{ skillId: 1, level: 3 }, { skillId: 4, level: 2 }, { skillId: 3, level: 2 }],
        schedules: [{ weekday: 1, start: '08:00', end: '18:00' }, { weekday: 2, start: '08:00', end: '18:00' }, { weekday: 6, start: '08:00', end: '20:00' }, { weekday: 7, start: '08:00', end: '20:00' }]
      },
      {
        workerId: 2, userId: 4, nickname: '李叔', realName: '李国强', idCardNo: '4401831985****1135',
        healthCertNo: 'JK2026000456', healthCertUrl: '', healthCertExpire: '2026-12-15',
        auditStatus: 0, auditRemark: '', auditTime: '', gender: 1, birthYear: 1985, workYears: 9,
        intro: '擅长做饭、老人陪护与搬家协助。',
        serviceLng: 113.271, serviceLat: 23.135, serviceAddress: '广州市增城区荔湖街',
        serviceRadius: 8000, ratingAvg: 4.7, ratingCount: 8, orderCount: 11, acceptRate: 90, avgResponseSec: 120,
        skills: [{ skillId: 6, level: 3 }, { skillId: 7, level: 2 }, { skillId: 10, level: 1 }],
        schedules: [{ weekday: 3, start: '09:00', end: '17:00' }, { weekday: 5, start: '09:00', end: '21:00' }, { weekday: 6, start: '09:00', end: '21:00' }]
      }
    ],
    addresses: [
      { id: 1, userId: 1, contactName: '莫先生', contactPhone: '13800000001', region: '增城区荔城街', detail: '荔城花园 3 栋 502', lng: 113.266, lat: 23.1305, isDefault: 1 },
      { id: 2, userId: 5, contactName: '陈女士', contactPhone: '13800000004', region: '增城区荔湖街', detail: '碧桂园 12 座 1801', lng: 113.272, lat: 23.136, isDefault: 1 }
    ],
    demands: [
      { id: 11, demandNo: 'XQ202611260001', residentId: 1, addressId: 1, title: '周末深度保洁', description: '两室一厅，需自带工具', skillIds: [1, 4], serviceStart: '2026-12-05 09:00:00', serviceEnd: '2026-12-05 12:00:00', durationHours: 3, budget: 180, status: 0, createdAt: '2026-11-26 20:10:00' },
      { id: 12, demandNo: 'XQ202611270001', residentId: 1, addressId: 1, title: '做三菜一汤', description: '家常口味，食材已备好', skillIds: [6], serviceStart: '2026-12-06 11:00:00', serviceEnd: '2026-12-06 13:00:00', durationHours: 2, budget: 120, status: 0, createdAt: '2026-11-27 09:30:00' }
    ],
    matches: [],
    orders: [
      { id: 1, orderNo: 'DD202611200001', demandId: 0, residentId: 1, workerId: 1, skillId: 1, serviceStart: '2026-11-20 09:00:00', serviceEnd: '2026-11-20 12:00:00', amount: 135, platformFee: 13.5, workerIncome: 121.5, payStatus: 1, orderStatus: 4, payNo: 'PAY202611200001', channel: 1, settleStatus: 0, createdAt: '2026-11-19 21:00:00', finishTime: '2026-11-20 12:10:00' }
    ],
    reviews: [
      { id: 1, orderId: 1, residentId: 1, workerId: 1, score: 5, content: '准时、细致，玻璃擦得很干净。', tags: '准时,细致', isAnonymous: 0, replyContent: '谢谢认可，下次需要随时找我~', replyTime: '2026-11-20 18:00:00', createdAt: '2026-11-20 17:40:00' }
    ],
    complaints: [],
    notices: [
      { id: 1, title: '平台上线公告', content: '本平台支付、实名与健康证均为模拟流程，不涉及真实资金与官方核验。', type: 1, status: 1, publishTime: '2026-11-01 09:00:00' }
    ],
    logs: [
      { id: 1, userId: 3, roleCode: 'ADMIN', module: 'worker_audit', action: 'APPROVE', targetId: 1, detail: '审核钟点工王秀兰通过', ip: '127.0.0.1', createdAt: '2026-11-03 10:00:00' }
    ],
    seq: { user: 5, worker: 2, address: 2, demand: 12, order: 1, review: 1, complaint: 0, notice: 1, log: 1 }
  }
}

function load() {
  try {
    const raw = localStorage.getItem(LS_KEY)
    if (raw) return JSON.parse(raw)
  } catch (e) {
    /* ignore */
  }
  const db = seed()
  save(db)
  return db
}
function save(db) {
  localStorage.setItem(LS_KEY, JSON.stringify(db))
}
let db = load()

const ok = (data = null, message = '操作成功') => ({ code: 0, message, data, timestamp: Date.now() })
const fail = (code, message) => ({ code, message, data: null, timestamp: Date.now() })

function userOf(token) {
  const m = /mock-token-u(\d+)/.exec(token || '')
  return m ? db.users.find((u) => u.userId === Number(m[1])) : null
}
function workerOfUser(userId) {
  return db.workers.find((w) => w.userId === userId) || null
}
function skillName(ids) {
  return (ids || []).map((id) => db.skills.find((s) => s.id === id)?.name).filter(Boolean)
}
function nextSeq(key) {
  db.seq[key] = (db.seq[key] || 0) + 1
  return db.seq[key]
}
function addLog(module, action, detail, targetId = 0) {
  db.logs.unshift({ id: nextSeq('log'), userId: 3, roleCode: 'ADMIN', module, action, targetId, detail, ip: '127.0.0.1', createdAt: nowStr() })
}
function pageOf(list, params = {}) {
  const pageNum = Number(params.pageNum || 1)
  const pageSize = Math.min(Number(params.pageSize || 10), 100)
  const total = list.length
  return { list: list.slice((pageNum - 1) * pageSize, pageNum * pageSize), total, pageNum, pageSize, pages: Math.ceil(total / pageSize) || 1 }
}

const STATUS_TEXT = { 1: '待支付', 2: '待服务', 3: '服务中', 4: '已完成', 5: '已取消', 6: '退款中' }

/** 硬过滤 + 综合权重排序（与需求文档第 6 章一致） */
function recommend(demand, refresh) {
  const addr = db.addresses.find((a) => a.id === demand.addressId) || { lng: 113.26, lat: 23.13 }
  const start = toTs(demand.serviceStart)
  const end = toTs(demand.serviceEnd)
  const weekday = ((new Date(start).getDay() + 6) % 7) + 1
  const hhmm = (ts) => new Date(ts).toTimeString().slice(0, 8)

  const pool = db.workers.filter((w) => {
    if (w.auditStatus !== 1) return false
    if (!w.healthCertExpire || toTs(w.healthCertExpire + ' 23:59:59') < start) return false
    const hasAll = (demand.skillIds || []).every((sid) => w.skills.some((s) => s.skillId === sid))
    if (!hasAll) return false
    const dist = haversine(addr.lng, addr.lat, w.serviceLng, w.serviceLat)
    if (dist > w.serviceRadius) return false
    const sch = w.schedules.find((s) => s.weekday === weekday)
    if (!sch) return false
    if (hhmm(start) < sch.start + ':00' || hhmm(end) > sch.end + ':00') return false
    const busy = db.orders.some((o) => o.workerId === w.workerId && [2, 3].includes(o.orderStatus) && toTs(o.serviceStart) < end && toTs(o.serviceEnd) > start)
    return !busy
  })

  const budget = Number(demand.budget || 0)
  const primary = db.skills.find((s) => s.id === demand.skillIds[0]) || { basePrice: 50 }
  const rows = pool.map((w) => {
    const dist = haversine(addr.lng, addr.lat, w.serviceLng, w.serviceLat)
    const sReview = Math.round((w.ratingAvg / 5) * 100 * 100) / 100
    const sFinish = Math.round(Number(w.acceptRate) * 100) / 100
    const sResp = Math.max(0, Math.min(100, 100 - Math.max(0, w.avgResponseSec - 60) / 6))
    const quote = Number(primary.basePrice) * Number(demand.durationHours)
    let sPrice = 88
    if (budget > 0) {
      const diff = Math.abs(quote - budget) / budget
      sPrice = Math.max(40, Math.round((100 - diff * 100) * 100) / 100)
    }
    const total = Math.round((sReview * 40 / 100 + sFinish * 25 / 100 + sResp * 20 / 100 + sPrice * 15 / 100) * 100) / 100
    return { demandId: demand.id, workerId: w.workerId, nickname: w.nickname, avatar: w.avatar, distance: dist, scoreReview: sReview, scoreFinish: sFinish, scoreResponse: Math.round(sResp * 100) / 100, scorePrice: sPrice, totalScore: total }
  })
  rows.sort((a, b) => b.totalScore - a.totalScore)
  const topN = Number(PARAMS['recommend.topN'] || 10)
  const list = rows.slice(0, topN).map((r, i) => ({ ...r, rankNo: i + 1 }))
  if (refresh || !db.matches.some((m) => m.demandId === demand.id)) {
    db.matches = db.matches.filter((m) => m.demandId !== demand.id).concat(list.map((r) => ({ ...r })))
    save(db)
  }
  return {
    list,
    filterReason: list.length ? '' : '当前无满足“技能全覆盖 + 服务半径 + 可服务时段 + 资质有效”的钟点工'
  }
}

function findOrderRoute(url) {
  let m = /^\/orders\/(\d+)\/cancel$/.exec(url)
  if (m) return { kind: 'cancel', id: Number(m[1]) }
  m = /^\/orders\/(\d+)\/finish$/.exec(url)
  if (m) return { kind: 'finish', id: Number(m[1]) }
  return null
}

/** 主分发 */
export async function mockRequest({ url, method = 'get', params = {}, data = {} }) {
  await new Promise((r) => setTimeout(r, 260))
  const m = method.toLowerCase()
  const p = String(url || '').replace(/^\/api\/v1/, '')
  const token = localStorage.getItem('hk_token') || ''
  const cu = userOf(token)

  // ---------- 认证 ----------
  if (p === '/auth/register' && m === 'post') {
    if (!data.phone || !data.password) return fail(40001, '手机号与密码不能为空')
    if (db.users.some((u) => u.phone === data.phone)) return fail(40001, '该手机号已注册')
    const uid = nextSeq('user')
    db.users.push({ userId: uid, phone: data.phone, password: data.password, nickname: data.nickname || '新用户', avatar: '', gender: 0, status: 1, roleCode: data.roleCode || 'RESIDENT', createdAt: nowStr() })
    save(db)
    return ok({ userId: uid, roleCode: data.roleCode || 'RESIDENT', nickname: data.nickname || '新用户' })
  }
  if (p === '/auth/login' && m === 'post') {
    const u = db.users.find((x) => x.phone === data.phone)
    if (!u) return fail(40010, '账号不存在')
    if (u.status !== 1) return fail(40010, '账号已被禁用，请联系管理员')
    if (u.password !== data.password) return fail(40001, '密码不正确')
    return ok({ token: `mock-token-u${u.userId}`, userId: u.userId, roleCode: u.roleCode, nickname: u.nickname })
  }
  if (p === '/users/me' && m === 'get') {
    if (!cu) return fail(40100, '未登录')
    return ok({ userId: cu.userId, phone: cu.phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2'), nickname: cu.nickname, avatar: cu.avatar, gender: cu.gender, roles: [cu.roleCode] })
  }
  if (p === '/users/me' && m === 'put') {
    if (!cu) return fail(40100, '未登录')
    Object.assign(cu, { nickname: data.nickname ?? cu.nickname, avatar: data.avatar ?? cu.avatar, gender: data.gender ?? cu.gender })
    save(db)
    return ok({ ...cu })
  }
  if (p === '/files' && m === 'post') return ok({ fileUrl: 'https://mock.local/demo.png', fileName: 'demo.png' })

  // ---------- 服务项目 ----------
  if (p === '/skills' && m === 'get') {
    let list = db.skills.slice()
    if (params.category) list = list.filter((s) => s.category === params.category)
    return ok({ list })
  }
  if (p === '/workers' && m === 'get') {
    let list = db.workers.filter((w) => w.auditStatus === 1).map((w) => ({
      workerId: w.workerId, nickname: w.nickname, avatar: w.avatar, workYears: w.workYears,
      ratingAvg: w.ratingAvg, ratingCount: w.ratingCount, serviceRadius: w.serviceRadius,
      address: w.serviceAddress,
      skillTags: w.skills.map((s) => db.skills.find((k) => k.id === s.skillId)?.name).filter(Boolean)
    }))
    if (params.skillCode) {
      const sid = db.skills.find((s) => s.code === params.skillCode)?.id
      list = list.filter((w) => db.workers.find((x) => x.workerId === w.workerId).skills.some((s) => s.skillId === sid))
    }
    return ok(pageOf(list, params))
  }

  // ---------- 地址 ----------
  if (p === '/addresses' && m === 'get') {
    if (!cu) return fail(40100, '未登录')
    return ok({ list: db.addresses.filter((a) => a.userId === cu.userId) })
  }
  if (p === '/addresses' && m === 'post') {
    if (!data.lng || !data.lat) return fail(40001, '请在地图上选择服务地点')
    const id = nextSeq('address')
    if (data.isDefault === 1) db.addresses.filter((a) => a.userId === cu.userId).forEach((a) => (a.isDefault = 0))
    db.addresses.push({ id, userId: cu.userId, ...data, isDefault: data.isDefault ? 1 : 0 })
    save(db)
    return ok({ addressId: id })
  }
  if (/^\/addresses\/\d+$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[2])
    const a = db.addresses.find((x) => x.id === id)
    if (!a) return fail(40001, '地址不存在')
    Object.assign(a, data)
    save(db)
    return ok({ addressId: id })
  }
  if (/^\/addresses\/\d+$/.test(p) && m === 'delete') {
    const id = Number(p.split('/')[2])
    db.addresses = db.addresses.filter((x) => x.id !== id)
    save(db)
    return ok(true)
  }

  // ---------- 需求 ----------
  if (p === '/demands' && m === 'post') {
    if (!cu) return fail(40100, '未登录')
    if (!data.skillIds?.length) return fail(40001, '请至少选择一个服务项目')
    if (toTs(data.serviceStart) <= Date.now()) return fail(40001, '开始时间需晚于当前时间')
    if (toTs(data.serviceEnd) <= toTs(data.serviceStart)) return fail(40001, '结束时间需晚于开始时间')
    const addr = db.addresses.find((a) => a.id === data.addressId)
    if (!addr) return fail(40001, '请选择服务地址')
    const id = nextSeq('demand')
    const hours = Math.max(1, Math.round((toTs(data.serviceEnd) - toTs(data.serviceStart)) / 3600000 * 10) / 10)
    const demand = {
      id, demandNo: `XQ${dateStr()}${pad(db.seq.demand)}`, residentId: cu.userId, addressId: addr.id,
      title: data.title, description: data.description || '', skillIds: data.skillIds,
      serviceStart: data.serviceStart, serviceEnd: data.serviceEnd, durationHours: hours,
      budget: data.budget || null, status: 0, createdAt: nowStr()
    }
    db.demands.unshift(demand)
    save(db)
    return ok({ demandNo: demand.demandNo, demandId: id, status: 0, durationHours: hours })
  }
  if (p === '/demands' && m === 'get') {
    let list = db.demands.filter((d) => d.residentId === cu?.userId)
    if (params.status !== undefined && params.status !== '') list = list.filter((d) => d.status === Number(params.status))
    const rows = list.map((d) => ({
      ...d, skillNames: skillName(d.skillIds),
      addressText: (() => { const a = db.addresses.find((x) => x.id === d.addressId); return a ? `${a.region} ${a.detail}` : '' })()
    }))
    return ok(pageOf(rows, params))
  }
  if (/^\/demands\/\d+\/candidates$/.test(p) && m === 'get') {
    const id = Number(p.split('/')[2])
    const demand = db.demands.find((d) => d.id === id)
    if (!demand) return fail(40001, '需求不存在')
    const r = recommend(demand, params.refresh === true || params.refresh === 'true')
    return ok({ list: r.list, filterReason: r.filterReason })
  }

  // ---------- 订单 ----------
  if (p === '/orders' && m === 'post') {
    const demand = db.demands.find((d) => d.id === data.demandId)
    if (!demand) return fail(40001, '需求不存在')
    if (demand.status !== 0) return fail(40020, '该需求已被接单或已关闭')
    const worker = db.workers.find((w) => w.workerId === data.workerId)
    if (!worker) return fail(40001, '钟点工不存在')
    const sid = demand.skillIds[0]
    const price = db.skills.find((s) => s.id === sid)?.basePrice || 50
    const amount = Math.round(price * Number(demand.durationHours) * 100) / 100
    const feeRate = Number(PARAMS['order.platform.fee.rate']) / 100
    const id = nextSeq('order')
    const order = {
      id, orderNo: `DD${dateStr()}${pad(id)}`, demandId: demand.id, residentId: demand.residentId, workerId: worker.workerId,
      skillId: sid, serviceStart: demand.serviceStart, serviceEnd: demand.serviceEnd,
      amount, platformFee: Math.round(amount * feeRate * 100) / 100, workerIncome: Math.round(amount * (1 - feeRate) * 100) / 100,
      payStatus: 0, orderStatus: 1, settleStatus: 0, createdAt: nowStr(), remark: data.remark || ''
    }
    db.orders.unshift(order)
    demand.status = 1
    const mt = db.matches.find((x) => x.demandId === demand.id && x.workerId === worker.workerId)
    if (mt) mt.isSelected = 1
    save(db)
    return ok({ orderNo: order.orderNo, orderId: id, amount: order.amount, platformFee: order.platformFee, workerIncome: order.workerIncome, orderStatus: 1 })
  }
  if (p === '/orders' && m === 'get') {
    let list = db.orders.slice()
    if (cu?.roleCode === 'RESIDENT') list = list.filter((o) => o.residentId === cu.userId)
    if (cu?.roleCode === 'WORKER') list = list.filter((o) => o.workerId === workerOfUser(cu.userId)?.workerId)
    if (params.orderStatus) list = list.filter((o) => o.orderStatus === Number(params.orderStatus))
    const rows = list.map((o) => ({
      ...o,
      workerNickname: db.workers.find((w) => w.workerId === o.workerId)?.nickname || '已注销',
      residentNickname: db.users.find((u) => u.userId === o.residentId)?.nickname || '',
      statusText: STATUS_TEXT[o.orderStatus] || '',
      skillName: db.skills.find((s) => s.id === o.skillId)?.name || ''
    }))
    return ok(pageOf(rows, params))
  }
  const or = findOrderRoute(p)
  if (or?.kind === 'cancel' && m === 'put') {
    const o = db.orders.find((x) => x.id === or.id)
    if (!o) return fail(40001, '订单不存在')
    if (![1, 2].includes(o.orderStatus)) return fail(40040, '当前状态不允许取消')
    o.orderStatus = o.payStatus === 1 ? 6 : 5
    o.cancelBy = 1
    o.cancelReason = data.cancelReason || ''
    save(db)
    return ok({ orderStatus: o.orderStatus, cancelBy: 1 })
  }
  if (or?.kind === 'finish' && m === 'put') {
    const o = db.orders.find((x) => x.id === or.id)
    if (!o) return fail(40001, '订单不存在')
    if (o.orderStatus !== 3 && o.orderStatus !== 2) return fail(40040, '订单尚未开始服务')
    o.orderStatus = 4
    o.finishTime = nowStr()
    o.settleStatus = 0
    const demand = db.demands.find((d) => d.id === o.demandId)
    if (demand) demand.status = 3
    const w = db.workers.find((x) => x.workerId === o.workerId)
    if (w) w.orderCount = (w.orderCount || 0) + 1
    save(db)
    return ok({ orderStatus: 4, finishTime: o.finishTime })
  }
  if (p === '/payments/mock' && m === 'post') {
    const o = db.orders.find((x) => x.id === data.orderId)
    if (!o) return fail(40001, '订单不存在')
    if (o.orderStatus !== 1) return fail(40040, '订单状态不允许支付')
    o.payStatus = 1
    o.orderStatus = 2
    o.payNo = `PAY${dateStr()}${pad(o.id)}`
    o.channel = data.channel || 1
    save(db)
    return ok({ payNo: o.payNo, payStatus: 1, mockTradeNo: `MOCK${Date.now()}`, orderStatus: 2, remark: '模拟支付' })
  }
  if (p === '/reviews' && m === 'post') {
    const o = db.orders.find((x) => x.id === data.orderId)
    if (!o) return fail(40001, '订单不存在')
    if (o.orderStatus !== 4) return fail(40040, '仅已完成订单可评价')
    if (db.reviews.some((r) => r.orderId === o.id)) return fail(40040, '该订单已评价，一单一评')
    if (!data.score) return fail(40001, '请选择星级')
    const id = nextSeq('review')
    db.reviews.unshift({ id, orderId: o.id, residentId: o.residentId, workerId: o.workerId, score: data.score, content: data.content || '', tags: (data.tags || []).join(',') || '', isAnonymous: data.isAnonymous ? 1 : 0, replyContent: '', replyTime: '', createdAt: nowStr() })
    const w = db.workers.find((x) => x.workerId === o.workerId)
    if (w) {
      const cnt = (w.ratingCount || 0) + 1
      w.ratingAvg = Math.round(((w.ratingAvg * w.ratingCount + data.score) / cnt) * 100) / 100
      w.ratingCount = cnt
    }
    save(db)
    return ok({ reviewId: id, ratingAvg: w?.ratingAvg, ratingCount: w?.ratingCount })
  }
  if (p === '/complaints' && m === 'post') {
    if (db.complaints.some((c) => c.orderId === data.orderId)) return fail(40001, '该订单已有投诉工单')
    const id = nextSeq('complaint')
    const o = db.orders.find((x) => x.id === data.orderId)
    db.complaints.unshift({ id, complaintNo: `TS${dateStr()}${pad(id)}`, orderId: data.orderId, residentId: o?.residentId, workerId: o?.workerId, type: data.type, content: data.content, images: (data.images || []).join(','), status: 0, result: '', handleTime: '', createdAt: nowStr() })
    save(db)
    return ok({ complaintNo: db.complaints[0].complaintNo, status: 0 })
  }

  // ---------- 钟点工 ----------
  if (p === '/worker/profile' && m === 'put') {
    const w = workerOfUser(cu?.userId)
    if (!w) return fail(40001, '无钟点工档案')
    Object.assign(w, { realName: data.realName, idCardNo: data.idCardNo, birthYear: data.birthYear, gender: data.gender, intro: data.intro, auditStatus: 0, auditRemark: '' })
    save(db)
    return ok({ auditStatus: 0 })
  }
  if (p === '/worker/health-cert' && m === 'put') {
    const w = workerOfUser(cu?.userId)
    if (!w) return fail(40001, '无钟点工档案')
    Object.assign(w, { healthCertNo: data.healthCertNo, healthCertUrl: data.healthCertUrl, healthCertExpire: data.healthCertExpire, auditStatus: 0 })
    save(db)
    const days = Math.ceil((toTs(data.healthCertExpire + ' 23:59:59') - Date.now()) / 86400000)
    return ok({ auditStatus: 0, daysToExpire: days })
  }
  if (p === '/worker/skills' && m === 'put') {
    const w = workerOfUser(cu?.userId)
    const items = data.items || []
    const dup = items.some((it, i) => items.findIndex((x) => x.skillId === it.skillId) !== i)
    if (dup) return fail(40001, '同一服务项目不可重复添加')
    w.skills = items.map((it) => ({ skillId: it.skillId, level: it.skillLevel }))
    save(db)
    return ok({ list: w.skills })
  }
  if (p === '/worker/schedules' && m === 'put') {
    const w = workerOfUser(cu?.userId)
    const items = data.items || []
    const toMin = (s) => {
      const a = String(s).split(':')
      return Number(a[0]) * 60 + Number(a[1])
    }
    for (let i = 0; i < items.length; i++) {
      if (toMin(items[i].end) <= toMin(items[i].start)) return fail(40001, '结束时间需晚于开始时间')
      for (let j = i + 1; j < items.length; j++) {
        if (items[i].weekday !== items[j].weekday) continue
        if (Math.max(toMin(items[i].start), toMin(items[j].start)) < Math.min(toMin(items[i].end), toMin(items[j].end))) {
          return fail(40021, '同一星期内时段不能重叠')
        }
      }
    }
    w.schedules = items.map((it) => ({ weekday: it.weekday, start: it.start, end: it.end }))
    save(db)
    return ok({ list: w.schedules })
  }
  if (p === '/worker/radius' && m === 'put') {
    const w = workerOfUser(cu?.userId)
    Object.assign(w, { serviceLng: data.serviceLng, serviceLat: data.serviceLat, serviceRadius: data.serviceRadius })
    save(db)
    return ok({ serviceRadius: data.serviceRadius })
  }
  if (p === '/worker/demands' && m === 'get') {
    const w = workerOfUser(cu?.userId)
    if (!w) return fail(40030, '请先完善资质')
    const rows = db.demands.filter((d) => d.status === 0).map((d) => {
      const addr = db.addresses.find((a) => a.id === d.addressId)
      const dist = addr ? haversine(addr.lng, addr.lat, w.serviceLng, w.serviceLat) : 0
      return { ...d, skillNames: skillName(d.skillIds), distance: dist }
    }).filter((d) => d.distance <= w.serviceRadius)
    return ok(pageOf(rows, params))
  }
  if (p === '/worker/orders/accept' && m === 'post') {
    const w = workerOfUser(cu?.userId)
    const demand = db.demands.find((d) => d.id === data.demandId)
    if (!demand) return fail(40001, '需求不存在')
    if (demand.status !== 0) return fail(40020, '该需求已被他人接单')
    const price = db.skills.find((s) => s.id === demand.skillIds[0])?.basePrice || 50
    const amount = Math.round(price * Number(demand.durationHours) * 100) / 100
    const feeRate = Number(PARAMS['order.platform.fee.rate']) / 100
    const id = nextSeq('order')
    const order = { id, orderNo: `DD${dateStr()}${pad(id)}`, demandId: demand.id, residentId: demand.residentId, workerId: w.workerId, skillId: demand.skillIds[0], serviceStart: demand.serviceStart, serviceEnd: demand.serviceEnd, amount, platformFee: Math.round(amount * feeRate * 100) / 100, workerIncome: Math.round(amount * (1 - feeRate) * 100) / 100, payStatus: 0, orderStatus: 1, settleStatus: 0, createdAt: nowStr() }
    db.orders.unshift(order)
    demand.status = 1
    save(db)
    return ok({ orderNo: order.orderNo, orderStatus: 1 })
  }
  if (/^\/worker\/orders\/\d+\/status$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const o = db.orders.find((x) => x.id === id)
    if (!o) return fail(40001, '订单不存在')
    if (data.action === 'START') {
      if (o.orderStatus !== 2) return fail(40040, '订单未支付，无法开始服务')
      o.orderStatus = 3
    } else if (data.action === 'FINISH') {
      if (o.orderStatus !== 3) return fail(40040, '请先开始服务')
      o.orderStatus = 4
      o.finishTime = nowStr()
      o.settleStatus = 0
      const demand = db.demands.find((d) => d.id === o.demandId)
      if (demand) demand.status = 3
    }
    save(db)
    return ok({ orderStatus: o.orderStatus, finishTime: o.finishTime || '' })
  }
  if (p === '/worker/incomes' && m === 'get') {
    const w = workerOfUser(cu?.userId)
    const list = db.orders.filter((o) => o.workerId === w?.workerId && o.orderStatus === 4)
    const incomeTotal = list.reduce((s, o) => s + Number(o.workerIncome), 0)
    const feeTotal = list.reduce((s, o) => s + Number(o.platformFee), 0)
    return ok({ orderAmountTotal: list.reduce((s, o) => s + Number(o.amount), 0), platformFeeTotal: feeTotal, incomeTotal, list })
  }
  if (/^\/worker\/reviews\/\d+\/reply$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const r = db.reviews.find((x) => x.id === id)
    if (!r) return fail(40001, '评价不存在')
    if (r.replyContent) return fail(40040, '每条评价仅可回复一次')
    r.replyContent = data.replyContent
    r.replyTime = nowStr()
    save(db)
    return ok({ replyTime: r.replyTime })
  }
  if (p === '/worker/detail' && m === 'get') {
    return ok(workerOfUser(cu?.userId) || null)
  }
  if (p === '/worker/reviews' && m === 'get') {
    const w = workerOfUser(cu?.userId)
    const list = db.reviews.filter((r) => r.workerId === w?.workerId).map((r) => ({ ...r, residentNickname: db.users.find((u) => u.userId === r.residentId)?.nickname || '匿名' }))
    return ok(pageOf(list, params))
  }

  // ---------- 管理端 ----------
  if (p === '/admin/users' && m === 'get') {
    let list = db.users.slice()
    if (params.keyword) list = list.filter((u) => u.phone.includes(params.keyword) || u.nickname.includes(params.keyword))
    if (params.status !== undefined && params.status !== '') list = list.filter((u) => u.status === Number(params.status))
    const rows = list.map((u) => ({ ...u, roleName: db.roles.find((r) => r.code === u.roleCode)?.name, orderCount: db.orders.filter((o) => o.residentId === u.userId).length }))
    return ok(pageOf(rows, params))
  }
  if (/^\/admin\/users\/\d+\/status$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const u = db.users.find((x) => x.userId === id)
    if (!u) return fail(40010, '用户不存在')
    u.status = data.status
    addLog('user_manage', data.status === 1 ? 'ENABLE' : 'DISABLE', `用户 ${u.nickname} 状态置为 ${data.status}`, id)
    save(db)
    return ok({ userId: id, status: u.status })
  }
  if (p === '/admin/workers/audits' && m === 'get') {
    let list = db.workers.slice()
    if (params.auditStatus !== undefined && params.auditStatus !== '') list = list.filter((w) => w.auditStatus === Number(params.auditStatus))
    const rows = list.map((w) => ({ ...w, daysToExpire: w.healthCertExpire ? Math.ceil((toTs(w.healthCertExpire + ' 23:59:59') - Date.now()) / 86400000) : null }))
    return ok(pageOf(rows, params))
  }
  if (/^\/admin\/workers\/\d+\/audit$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const w = db.workers.find((x) => x.workerId === id)
    if (!w) return fail(40001, '钟点工不存在')
    if (Number(data.auditStatus) === 2 && !data.auditRemark) return fail(40001, '驳回必须填写原因')
    w.auditStatus = Number(data.auditStatus)
    w.auditRemark = data.auditRemark || ''
    w.auditTime = nowStr()
    addLog('worker_audit', Number(data.auditStatus) === 1 ? 'APPROVE' : 'REJECT', `审核 ${w.realName}：${data.auditRemark || '通过'}`, id)
    save(db)
    return ok({ auditStatus: w.auditStatus, auditTime: w.auditTime, auditAdminId: 3, opsLogId: db.logs[0].id })
  }
  if (p === '/admin/orders' && m === 'get') {
    let list = db.orders.slice()
    if (params.orderStatus) list = list.filter((o) => o.orderStatus === Number(params.orderStatus))
    const rows = list.map((o) => ({ ...o, workerNickname: db.workers.find((w) => w.workerId === o.workerId)?.nickname, residentNickname: db.users.find((u) => u.userId === o.residentId)?.nickname, statusText: STATUS_TEXT[o.orderStatus], orderNo_: o.orderNo }))
    return ok(pageOf(rows, params))
  }
  if (/^\/admin\/orders\/\d+\/dispatch$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const o = db.orders.find((x) => x.id === id)
    if (!o) return fail(40001, '订单不存在')
    o.workerId = Number(data.workerId)
    addLog('order_dispatch', 'DISPATCH', `订单 ${o.orderNo} 调度给 ${db.workers.find((w) => w.workerId === o.workerId)?.nickname}`, id)
    save(db)
    return ok({ orderStatus: o.orderStatus, workerNickname: db.workers.find((w) => w.workerId === o.workerId)?.nickname })
  }
  if (/^\/admin\/orders\/\d+\/refund$/.test(p) && m === 'post') {
    const id = Number(p.split('/')[3])
    const o = db.orders.find((x) => x.id === id)
    if (!o) return fail(40001, '订单不存在')
    if (Number(data.amount) > Number(o.amount)) return fail(40001, '退款金额不能超过订单金额')
    o.payStatus = 2
    o.orderStatus = 5
    o.refundRemark = data.reason
    addLog('payment_refund', 'REFUND', `订单 ${o.orderNo} 退款 ${data.amount} 元`, id)
    save(db)
    return ok({ payNo: `PAY${dateStr()}${pad(id)}`, payStatus: 2, orderStatus: 5 })
  }
  if (p === '/admin/complaints' && m === 'get') {
    let list = db.complaints.slice()
    if (params.status !== undefined && params.status !== '') list = list.filter((c) => c.status === Number(params.status))
    const rows = list.map((c) => ({ ...c, orderNo: db.orders.find((o) => o.id === c.orderId)?.orderNo, workerNickname: db.workers.find((w) => w.workerId === c.workerId)?.nickname }))
    return ok(pageOf(rows, params))
  }
  if (/^\/admin\/complaints\/\d+\/handle$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    const c = db.complaints.find((x) => x.id === id)
    if (!c) return fail(40001, '工单不存在')
    if ([2, 3].includes(Number(data.status)) && !data.result) return fail(40001, '置为已处理/已关闭必须填写处理结果')
    c.status = Number(data.status)
    c.result = data.result || c.result
    c.handleTime = nowStr()
    addLog('complaint_handle', 'HANDLE', `工单 ${c.complaintNo} 状态改为 ${c.status}`, id)
    save(db)
    return ok({ status: c.status, handleTime: c.handleTime, handlerName: '演示管理员' })
  }
  if (p === '/admin/notices' && (m === 'post' || m === 'get')) {
    if (m === 'get') return ok({ list: db.notices })
    const id = nextSeq('notice')
    db.notices.unshift({ id, title: data.title, content: data.content, type: Number(data.type), status: 1, publishTime: data.publishTime || nowStr() })
    addLog('notice_publish', 'PUBLISH', `发布公告：${data.title}`, id)
    save(db)
    return ok({ noticeId: id, status: 1 })
  }
  if (p === '/admin/stats/overview' && m === 'get') {
    const done = db.orders.filter((o) => o.orderStatus === 4)
    const gmv = done.reduce((s, o) => s + Number(o.amount), 0)
    const good = db.reviews.filter((r) => r.score >= 4).length
    const distribution = db.skills.map((s) => ({ name: s.name, value: db.demands.filter((d) => d.skillIds.includes(s.id)).length }))
    const trend = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date(Date.now() - i * 86400000)
      const key = `${d.getMonth() + 1}/${d.getDate()}`
      trend.push({ day: key, demand: db.demands.filter((x) => (x.createdAt || '').slice(0, 10) === `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`).length, order: db.orders.filter((o) => (o.createdAt || '').slice(0, 10) === `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`).length })
    }
    return ok({
      demandCount: db.demands.length, orderCount: db.orders.length, gmv,
      goodRate: db.reviews.length ? Math.round((good / db.reviews.length) * 100) : 100,
      complaintRate: db.orders.length ? Math.round((db.complaints.length / db.orders.length) * 100) : 0,
      workerCount: db.workers.filter((w) => w.auditStatus === 1).length,
      skillDistribution: distribution, trend
    })
  }
  if (p === '/admin/roles' && m === 'get') {
    return ok({ roles: db.roles.map((r) => ({ ...r, permissionIds: db.rolePerms[r.id] || [] })), permissionTree: db.permissions })
  }
  if (/^\/admin\/roles\/\d+\/permissions$/.test(p) && m === 'put') {
    const id = Number(p.split('/')[3])
    db.rolePerms[id] = data.permissionIds || []
    save(db)
    return ok({ roleId: id, permissionIds: db.rolePerms[id] })
  }
  if (p === '/admin/logs' && m === 'get') {
    let list = db.logs.slice()
    if (params.module) list = list.filter((l) => l.module.includes(params.module))
    return ok(pageOf(list, params))
  }

  return fail(40400, `模拟接口未实现：${method.toUpperCase()} ${p}`)
}

/** 重置模拟数据（设置页/控制台可用：localStorage.removeItem('hk_mock_db') 后刷新） */
export function resetMock() {
  localStorage.removeItem(LS_KEY)
  db = load()
}
