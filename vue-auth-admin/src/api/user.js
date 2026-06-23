import request from '@/utils/request'

export function pageUsers(params) {
  return request.get('/user/page', { params })
}

export function getUser(id) {
  return request.get(`/user/${id}`)
}

export function createUser(data) {
  return request.post('/user', data)
}

export function updateUser(data) {
  return request.put('/user', data)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function updateUserStatus(userId, status) {
  return request.put('/user/status', null, { params: { userId, status } })
}

export function resetPassword(userId, newPassword) {
  return request.put('/user/reset-password', null, { params: { userId, newPassword } })
}

export function getUserRoles(userId) {
  return request.get(`/user/${userId}/roles`)
}

export function assignRoles(data) {
  return request.put('/user/roles', data)
}
