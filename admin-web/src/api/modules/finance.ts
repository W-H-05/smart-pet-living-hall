import request from '../request'

export function getFinanceOverview() {
  return request.get('/admin/finance/overview')
}

export function getMonthlyTrend() {
  return request.get('/admin/finance/monthly-trend')
}

export function getCategoryRevenue() {
  return request.get('/admin/finance/category-revenue')
}