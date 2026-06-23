import request from '@/utils/request'

export function listRoles(params) {
  return request.get('/role/list', { params })
}

export function pageRoles(params) {
  return request.get('/role/page', { params })
}

export function getRoleTree() {
  return request.get('/role/tree')
}

export function createRole(data) {
  return request.post('/role', data)
}

export function updateRole(data) {
  return request.put('/role', data)
}

export function deleteRole(id) {
  return request.delete(`/role/${id}`)
}

export function getRolePermissions(roleId) {
  return request.get(`/role/${roleId}/permissions`)
}

export function assignPermissions(data) {
  return request.put('/role/permissions', data)
}

export function getRoleExclusions(roleId) {
  return request.get(`/role/${roleId}/exclusions`)
}

export function setRoleExclusion(roleIdA, roleIdB) {
  return request.post('/role/exclusion', null, { params: { roleIdA, roleIdB } })
}

export function removeRoleExclusion(roleIdA, roleIdB) {
  return request.delete('/role/exclusion', { params: { roleIdA, roleIdB } })
}
