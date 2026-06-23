import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' },
      },
    ],
  },
  {
    path: '/system',
    component: Layout,
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', perm: 'sys:user:list' },
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', perm: 'sys:role:list' },
      },
      {
        path: 'menu',
        name: 'Menu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', perm: 'sys:perm:list' },
      },
      {
        path: 'oauth2',
        name: 'OAuth2',
        component: () => import('@/views/system/oauth2/index.vue'),
        meta: { title: 'OAuth2 管理', perm: 'sys:oauth2:list' },
      },
    ],
  },
  {
    path: '/audit',
    component: Layout,
    redirect: '/audit/log',
    meta: { title: '审计管理', icon: 'Document' },
    children: [
      {
        path: 'log',
        name: 'AuditLog',
        component: () => import('@/views/audit/log/index.vue'),
        meta: { title: '审计日志', perm: 'sys:audit:list' },
      },
      {
        path: 'login',
        name: 'LoginRecord',
        component: () => import('@/views/audit/login/index.vue'),
        meta: { title: '登录记录', perm: 'sys:audit:login-record' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.noAuth) {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  next()
})

export default router
