import request from '../request'

// 服务订单
export function getServiceOrderList(params: any) {
  return request.get('/admin/service-orders', { params })
}
export function getServiceOrderDetail(id: number) {
  return request.get(`/admin/service-orders/${id}`)
}
export function updateServiceOrderStatus(id: number, status: string) {
  return request.put(`/admin/service-orders/${id}/status`, { status })
}
export function cancelServiceOrder(id: number, reason: string) {
  return request.put(`/admin/service-orders/${id}/cancel`, { cancelReason: reason })
}

// 寄养订单
export function getFosterOrderList(params: any) {
  return request.get('/admin/foster-orders', { params })
}
export function getFosterOrderDetail(id: number) {
  return request.get(`/admin/foster-orders/${id}`)
}
export function checkInFosterOrder(id: number) {
  return request.put(`/admin/foster-orders/${id}/checkin`)
}
export function checkOutFosterOrder(id: number) {
  return request.put(`/admin/foster-orders/${id}/checkout`)
}
export function cancelFosterOrder(id: number, reason: string) {
  return request.put(`/admin/foster-orders/${id}/cancel`, { cancelReason: reason })
}

// 商品订单
export function getGoodsOrderList(params: any) {
  return request.get('/admin/goods-orders', { params })
}
export function getGoodsOrderDetail(id: number) {
  return request.get(`/admin/goods-orders/${id}`)
}
export function shipGoodsOrder(id: number) {
  return request.put(`/admin/goods-orders/${id}/ship`)
}
export function cancelGoodsOrder(id: number, reason: string) {
  return request.put(`/admin/goods-orders/${id}/cancel`, { cancelReason: reason })
}
