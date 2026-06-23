import request from '@/utils/request'

export function pageAuditLogs(params) {
  return request.get('/audit/logs', { params })
}

export function pageLoginRecords(params) {
  return request.get('/audit/login-records', { params })
}
