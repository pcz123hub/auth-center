import request from '@/utils/request'

export function getPermissionTree() {
  return request.get('/permission/tree')
}

export function getPermission(id) {
  return request.get(`/permission/${id}`)
}

export function createPermission(data) {
  return request.post('/permission', data)
}

export function updatePermission(data) {
  return request.put('/permission', data)
}

export function deletePermission(id) {
  return request.delete(`/permission/${id}`)
}
