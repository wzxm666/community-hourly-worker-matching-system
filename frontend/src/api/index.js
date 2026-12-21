import request from '@/utils/request'

// ---------- 认证与账号（A 组） ----------
export const authApi = {
  register: (data) => request({ url: '/auth/register', method: 'post', data }),
  login: (data) => request({ url: '/auth/login', method: 'post', data }),
  me: () => request({ url: '/users/me' }),
  updateMe: (data) => request({ url: '/users/me', method: 'put', data })
}

// ---------- 公共字典 ----------
export const skillApi = {
  list: (params) => request({ url: '/skills', params }),
  workers: (params) => request({ url: '/workers', params })
}

// ---------- 地址 ----------
export const addressApi = {
  list: () => request({ url: '/addresses' }),
  create: (data) => request({ url: '/addresses', method: 'post', data }),
  update: (id, data) => request({ url: `/addresses/${id}`, method: 'put', data }),
  remove: (id) => request({ url: `/addresses/${id}`, method: 'delete' })
}

// ---------- 需求与推荐 ----------
export const demandApi = {
  create: (data) => request({ url: '/demands', method: 'post', data }),
  list: (params) => request({ url: '/demands', params }),
  candidates: (id, refresh) => request({ url: `/demands/${id}/candidates`, params: { refresh } })
}

// ---------- 订单与支付 ----------
export const orderApi = {
  create: (data) => request({ url: '/orders', method: 'post', data }),
  list: (params) => request({ url: '/orders', params }),
  cancel: (id, data) => request({ url: `/orders/${id}/cancel`, method: 'put', data }),
  finish: (id) => request({ url: `/orders/${id}/finish`, method: 'put' }),
  pay: (data) => request({ url: '/payments/mock', method: 'post', data })
}

// ---------- 评价与投诉 ----------
export const reviewApi = {
  create: (data) => request({ url: '/reviews', method: 'post', data })
}
export const complaintApi = {
  create: (data) => request({ url: '/complaints', method: 'post', data })
}

// ---------- 钟点工端（W 组） ----------
export const workerApi = {
  detail: () => request({ url: '/worker/detail' }),
  saveProfile: (data) => request({ url: '/worker/profile', method: 'put', data }),
  saveHealthCert: (data) => request({ url: '/worker/health-cert', method: 'put', data }),
  saveSkills: (items) => request({ url: '/worker/skills', method: 'put', data: { items } }),
  saveSchedules: (items) => request({ url: '/worker/schedules', method: 'put', data: { items } }),
  saveRadius: (data) => request({ url: '/worker/radius', method: 'put', data }),
  suggestAddress: (keyword) => request({ url: '/worker/radius/suggest', params: { keyword } }),
  locateAddress: (lng, lat) => request({ url: '/worker/radius/location', params: { lng, lat } }),
  locateByIp: () => request({ url: '/worker/radius/ip-location' }),
  hall: (params) => request({ url: '/worker/demands', params }),
  accept: (demandId) => request({ url: '/worker/orders/accept', method: 'post', data: { demandId } }),
  changeStatus: (id, data) => request({ url: `/worker/orders/${id}/status`, method: 'put', data }),
  incomes: (params) => request({ url: '/worker/incomes', params }),
  reviews: (params) => request({ url: '/worker/reviews', params }),
  reply: (id, replyContent) => request({ url: `/worker/reviews/${id}/reply`, method: 'put', data: { replyContent } })
}

// ---------- 管理端（M 组） ----------
export const adminApi = {
  users: (params) => request({ url: '/admin/users', params }),
  setUserStatus: (id, status) => request({ url: `/admin/users/${id}/status`, method: 'put', data: { status } }),
  audits: (params) => request({ url: '/admin/workers/audits', params }),
  audit: (id, data) => request({ url: `/admin/workers/${id}/audit`, method: 'put', data }),
  orders: (params) => request({ url: '/admin/orders', params }),
  dispatch: (id, data) => request({ url: `/admin/orders/${id}/dispatch`, method: 'put', data }),
  refund: (id, data) => request({ url: `/admin/orders/${id}/refund`, method: 'post', data }),
  complaints: (params) => request({ url: '/admin/complaints', params }),
  handleComplaint: (id, data) => request({ url: `/admin/complaints/${id}/handle`, method: 'put', data }),
  notices: () => request({ url: '/admin/notices' }),
  publishNotice: (data) => request({ url: '/admin/notices', method: 'post', data }),
  stats: (params) => request({ url: '/admin/stats/overview', params }),
  roles: () => request({ url: '/admin/roles' }),
  bindPerms: (id, permissionIds) => request({ url: `/admin/roles/${id}/permissions`, method: 'put', data: { permissionIds } }),
  logs: (params) => request({ url: '/admin/logs', params })
}
