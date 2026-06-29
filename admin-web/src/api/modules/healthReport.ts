import request from '../request'

export function getHealthReportList(params: any) {
  return request.get('/admin/health-reports', { params })
}
export function getHealthReportById(id: number) {
  return request.get(`/admin/health-reports/${id}`)
}
export function createHealthReport(data: any) {
  return request.post('/admin/health-reports', data)
}
export function updateHealthReport(id: number, data: any) {
  return request.put(`/admin/health-reports/${id}`, data)
}
export function deleteHealthReport(id: number) {
  return request.delete(`/admin/health-reports/${id}`)
}