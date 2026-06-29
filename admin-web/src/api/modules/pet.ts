import request from '../request'

export function getPetList(params: any) {
  return request.get('/admin/pets', { params })
}
export function getPetById(id: number) {
  return request.get(`/admin/pets/${id}`)
}
export function createPet(data: any) {
  return request.post('/admin/pets', data)
}
export function updatePet(id: number, data: any) {
  return request.put(`/admin/pets/${id}`, data)
}
export function deletePet(id: number) {
  return request.delete(`/admin/pets/${id}`)
}