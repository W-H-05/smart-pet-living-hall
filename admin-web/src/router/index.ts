import { createRouter, createWebHashHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录', hideMenu: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '首页看板', icon: 'DataAnalysis' }
      },
      {
        path: 'pets',
        name: 'PetList',
        component: () => import('@/views/pet/PetListView.vue'),
        meta: { title: '宠物档案', icon: 'Star' }
      },
      {
        path: 'members',
        name: 'MemberList',
        component: () => import('@/views/member/MemberListView.vue'),
        meta: { title: '会员管理', icon: 'UserFilled' }
      },
      {
        path: 'foster-beds',
        name: 'FosterBedList',
        component: () => import('@/views/fosterBed/FosterBedView.vue'),
        meta: { title: '寄养床位', icon: 'HomeFilled' }
      },
      {
        path: 'service-items',
        name: 'ServiceItemList',
        component: () => import('@/views/serviceItem/ServiceItemView.vue'),
        meta: { title: '服务项目', icon: 'List' }
      },
      {
        path: 'goods',
        name: 'GoodsList',
        component: () => import('@/views/goods/GoodsListView.vue'),
        meta: { title: '宠物用品商城', icon: 'ShoppingCart' }
      },
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/order/OrderView.vue'),
        meta: { title: '订单管理', icon: 'Tickets' }
      },
      {
        path: 'health-reports',
        name: 'HealthReportList',
        component: () => import('@/views/healthReport/HealthReportView.vue'),
        meta: { title: '健康报告', icon: 'DocumentChecked' }
      },
      {
        path: 'knowledge',
        name: 'KnowledgeBase',
        component: () => import('@/views/knowledge/KnowledgeView.vue'),
        meta: { title: '知识库管理', icon: 'Reading' }
      },
      {
        path: 'finance',
        name: 'Finance',
        component: () => import('@/views/finance/FinanceView.vue'),
        meta: { title: '财务统计', icon: 'Money' }
      },
      {
        path: 'ai-chat',
        name: 'AiChat',
        component: () => import('@/views/aiChat/AIChatView.vue'),
        meta: { title: 'AI助手', icon: 'ChatDotRound' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router