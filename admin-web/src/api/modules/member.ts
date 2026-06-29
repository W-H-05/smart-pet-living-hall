import request from '../request'

export function getMemberList(params: any) {
  return request.get('/admin/members', { params })
}
export function getMemberById(id: number) {
  return request.get(`/admin/members/${id}`)
}
export function createMember(data: any) {
  return request.post('/admin/members', data)
}
export function updateMember(id: number, data: any) {
  return request.put(`/admin/members/${id}`, data)
}
export function deleteMember(id: number) {
  return request.delete(`/admin/members/${id}`)
}