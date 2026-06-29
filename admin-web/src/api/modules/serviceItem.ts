import request from '../request'

export function getServiceItemList(params: any) {
  return request.get('/admin/service-items', { params })
}
export function createServiceItem(data: any) {
  return request.post('/admin/service-items', data)
}
export function updateServiceItem(id: number, data: any) {
  return request.put(`/admin/service-items/${id}`, data)
}
export function deleteServiceItem(id: number) {
  return request.delete(`/admin/service-items/${id}`)
}
export function updateServiceItemStatus(id: number, status: number) {
  return request.put(`/admin/service-items/${id}/status`, { status })
}