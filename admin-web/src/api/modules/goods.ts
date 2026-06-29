import request from '../request'

export function getGoodsList(params: any) {
  return request.get('/admin/goods', { params })
}

export function createGoods(data: any) {
  return request.post('/admin/goods', data)
}

export function updateGoods(id: number, data: any) {
  return request.put(`/admin/goods/${id}`, data)
}

export function deleteGoods(id: number) {
  return request.delete(`/admin/goods/${id}`)
}

export function updateGoodsStatus(id: number, status: number) {
  return request.put(`/admin/goods/${id}/status?status=${status}`)
}
