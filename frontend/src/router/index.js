import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  {
    path: '/app',
    component: () => import('@/views/Layout.vue'),
    redirect: '/app/home',
    children: [
      { path: 'home', component: () => import('@/views/Home.vue'), meta: { title: '服务与钟点工', icon: 'Grid' } },

      // 居民端
      { path: 'demand', component: () => import('@/views/resident/Demand.vue'), meta: { title: '发布需求', icon: 'EditPen', roles: ['RESIDENT'] } },
      { path: 'demand/list', component: () => import('@/views/resident/DemandList.vue'), meta: { title: '我的需求', icon: 'Tickets', roles: ['RESIDENT'] } },
      { path: 'candidates/:demandId', component: () => import('@/views/resident/Candidates.vue'), meta: { title: '候选推荐', roles: ['RESIDENT'], hidden: true } },
      { path: 'order', component: () => import('@/views/resident/Order.vue'), meta: { title: '我的订单', icon: 'List', roles: ['RESIDENT'] } },
      { path: 'address', component: () => import('@/views/resident/Address.vue'), meta: { title: '我的地址', icon: 'Location', roles: ['RESIDENT'] } },

      // 钟点工端
      { path: 'worker/profile', component: () => import('@/views/worker/Profile.vue'), meta: { title: '资质与技能', icon: 'UserFilled', roles: ['WORKER'] } },
      { path: 'worker/hall', component: () => import('@/views/worker/Hall.vue'), meta: { title: '接单大厅', icon: 'Bell', roles: ['WORKER'] } },
      { path: 'worker/order', component: () => import('@/views/worker/Order.vue'), meta: { title: '我的接单', icon: 'List', roles: ['WORKER'] } },

      // 管理端
      { path: 'admin/audit', component: () => import('@/views/admin/Audit.vue'), meta: { title: '资质审核', icon: 'Verified', roles: ['ADMIN'] } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.path === '/login') return true
  if (!store.isLogin) return '/login'
  const roles = to.meta?.roles
  if (roles && !roles.includes(store.roleCode)) {
    return '/app/home'
  }
  return true
})

export default router
