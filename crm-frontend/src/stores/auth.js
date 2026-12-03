import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi } from '@/api/auth'

const TOKEN_KEY = 'crm_token'
const USER_KEY = 'crm_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: readUser()
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    displayName: (state) => state.user?.realName || '未登录',
    roleName: (state) => state.user?.roleName || '',
    roleCode: (state) => state.user?.roleCode || '',
    permissions: (state) => state.user?.permissions || [],
    initial: (state) => (state.user?.realName || '客').slice(0, 1)
  },
  actions: {
    hasPerm(perm) {
      if (!perm) return true
      const required = Array.isArray(perm) ? perm : [perm]
      return required.some((p) => this.permissions.includes(p))
    },
    async login(credentials) {
      const data = await loginApi(credentials)
      this.token = data.token
      this.user = data.user
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data.user))
      return data
    },
    async logout() {
      try {
        if (this.token) await logoutApi()
      } catch {
        /* 忽略网络异常，本地会话照常清理 */
      }
      this.clear()
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
