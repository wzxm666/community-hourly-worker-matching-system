import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { mockRequest } from '@/mock'

// 默认开启本地模拟数据（后端未启动也能完整跑通界面）
// 后端就绪后，在 .env 中设置 VITE_USE_MOCK=false 即走真实接口
const USE_MOCK = import.meta.env.VITE_USE_MOCK !== 'false'

const service = axios.create({ baseURL: '/api/v1', timeout: 15000 })

service.interceptors.request.use((config) => {
  const store = useUserStore()
  if (store.token) config.headers.Authorization = `Bearer ${store.token}`
  return config
})

const ERR_TEXT = {
  40001: '参数校验失败',
  40010: '用户不存在或已禁用',
  40020: '需求状态不允许该操作',
  40021: '服务时段冲突',
  40030: '资质未通过审核',
  40040: '订单状态不允许该操作',
  40050: '模拟支付失败',
  40100: '登录已失效，请重新登录',
  40300: '无权访问该功能',
  50000: '服务端异常'
}

/**
 * 统一请求入口：返回后端 data 字段；业务码非 0 时抛错并提示
 */
export default async function request({ url, method = 'get', params, data }) {
  let body
  try {
    if (USE_MOCK) {
      body = await mockRequest({ url, method, params, data })
    } else {
      const res = await service.request({ url, method, params, data })
      body = res.data
    }
  } catch (e) {
    ElMessage.error(e?.message || '网络异常，请稍后重试')
    throw e
  }

  if (!body || body.code !== 0) {
    const code = body?.code
    const msg = body?.message || ERR_TEXT[code] || '操作失败'
    if (code === 40100) {
      useUserStore().logout()
    }
    ElMessage.error(msg)
    throw Object.assign(new Error(msg), { code })
  }
  return body.data
}

export { service }
