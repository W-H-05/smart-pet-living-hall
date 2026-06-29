import request from '../request'

export function getFosterBedList(params: any) {
  return request.get('/admin/foster-beds', { params })
}
export function createFosterBed(data: any) {
  return request.post('/admin/foster-beds', data)
}
export function updateFosterBed(id: number, data: any) {
  return request.put(`/admin/foster-beds/${id}`, data)
}
export function deleteFosterBed(id: number) {
  return request.delete(`/admin/foster-beds/${id}`)
}
export function updateFosterBedStatus(id: number, status: string) {
  return request.put(`/admin/foster-beds/${id}/status`, { status })
}