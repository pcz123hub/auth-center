import { defineStore } from 'pinia'
import { getCurrentUser, getMenus, getPermissions } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null,
    menus: [],
    permissions: [],
  }),
  getters: {
    hasPerm: (state) => (perm) => state.permissions.includes(perm),
    hasRole: (state) => (role) => state.userInfo?.roles?.includes(role),
  },
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    removeToken() {
      this.token = ''
      localStorage.removeItem('token')
    },
    async fetchUserInfo() {
      const userRes = await getCurrentUser()
      this.userInfo = userRes.data
      const menuRes = await getMenus()
      this.menus = menuRes.data || []
      const permRes = await getPermissions()
      this.permissions = permRes.data || []
    },
    async logout() {
      this.removeToken()
      this.userInfo = null
      this.menus = []
      this.permissions = []
    },
  },
})
