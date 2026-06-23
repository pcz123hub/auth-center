import request from '@/utils/request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function getCurrentUser() {
  return request.get('/auth/me')
}

export function getMenus() {
  return request.get('/auth/menus')
}

export function getPermissions() {
  return request.get('/auth/permissions')
}

export function changePassword(data) {
  return request.post('/auth/change-password', data)
}
