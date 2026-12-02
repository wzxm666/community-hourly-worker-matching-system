import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('hk_token') || '',
    userId: Number(localStorage.getItem('hk_user_id') || 0),
    roleCode: localStorage.getItem('hk_role') || '',
    nickname: localStorage.getItem('hk_nickname') || ''
  }),
  getters: {
    isLogin: (s) => !!s.token,
    isAdmin: (s) => s.roleCode === 'ADMIN',
    isResident: (s) => s.roleCode === 'RESIDENT',
    isWorker: (s) => s.roleCode === 'WORKER',
    roleName: (s) => ({ ADMIN: '平台管理员', RESIDENT: '居民用户', WORKER: '钟点工' }[s.roleCode] || '未登录')
  },
  actions: {
    setLogin(data) {
      this.token = data.token
      this.userId = data.userId
      this.roleCode = data.roleCode
      this.nickname = data.nickname
      localStorage.setItem('hk_token', data.token)
      localStorage.setItem('hk_user_id', data.userId)
      localStorage.setItem('hk_role', data.roleCode)
      localStorage.setItem('hk_nickname', data.nickname)
    },
    logout() {
      this.token = ''
      this.userId = 0
      this.roleCode = ''
      this.nickname = ''
      localStorage.removeItem('hk_token')
      localStorage.removeItem('hk_user_id')
      localStorage.removeItem('hk_role')
      localStorage.removeItem('hk_nickname')
    }
  }
})
