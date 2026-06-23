import request from '@/utils/request'

export function listClients() {
  return request.get('/oauth2/client/list')
}

export function createClient(data) {
  return request.post('/oauth2/client', data)
}

export function updateClient(data) {
  return request.put('/oauth2/client', data)
}

export function deleteClient(id) {
  return request.delete(`/oauth2/client/${id}`)
}
