<template>
  <div class="dashboard">
    <div class="page-header">
      <h2 class="page-title">首页数据看板</h2>
      <span class="header-date">{{ today }}</span>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :xs="12" :sm="6" v-for="card in statCards" :key="card.key">
        <el-card shadow="hover" class="dashboard-card stat-card">
          <div class="stat-card-inner">
            <div class="stat-info">
              <div class="stat-number" :style="{ color: card.color }">
                <CountUp :end-val="card.value" :duration="1.5" />
              </div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
            <div class="stat-icon" :style="{ background: card.bg }">
              <el-icon :size="28" :color="card.color"><component :is="card.icon" /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card class="dashboard-card chart-card">
          <template #header>
            <span class="chart-title">今日订单概览</span>
          </template>
          <div class="order-overview">
            <div class="overview-item" v-for="item in orderOverview" :key="item.label">
              <div class="overview-label">{{ item.label }}</div>
              <el-progress
                :percentage="item.percent"
                :color="item.color"
                :stroke-width="12"
                :show-text="false"
              />
              <div class="overview-count">{{ item.count }} 单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="dashboard-card quick-card">
          <template #header>
            <span class="chart-title">快捷操作</span>
          </template>
          <div class="quick-actions">
            <div class="quick-item" v-for="item in quickActions" :key="item.path" @click="$router.push(item.path)">
              <el-icon :size="20" :color="item.color"><component :is="item.icon" /></el-icon>
              <span>{{ item.label }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import CountUp from '@/components/common/CountUp.vue'
import { getDashboardStats } from '@/api/modules/dashboard'

const today = computed(() => new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }))

const statCards = ref([
  { key: 'pets', label: '宠物档案', value: 0, color: '#409eff', bg: '#ecf5ff', icon: 'Star' },
  { key: 'members', label: '会员总数', value: 0, color: '#67c23a', bg: '#f0f9eb', icon: 'UserFilled' },
  { key: 'beds', label: '寄养床位', value: 0, color: '#e6a23c', bg: '#fdf6ec', icon: 'HomeFilled' },
  { key: 'orders', label: '全部订单', value: 0, color: '#f56c6c', bg: '#fef0f0', icon: 'Tickets' }
])

const orderOverview = ref([
  { label: '服务订单', count: 0, percent: 0, color: '#409eff' },
  { label: '寄养订单', count: 0, percent: 0, color: '#67c23a' },
  { label: '商品订单', count: 0, percent: 0, color: '#e6a23c' }
])

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    const data = res.data
    statCards.value[0].value = data.petCount || 0
    statCards.value[1].value = data.memberCount || 0
    statCards.value[2].value = data.bedCount || 0
    statCards.value[3].value = data.orderToday || 0

    const total = (data.serviceOrderCount || 0) + (data.fosterOrderCount || 0) + (data.goodsOrderCount || 0) || 1
    orderOverview.value[0].count = data.serviceOrderCount || 0
    orderOverview.value[0].percent = Math.round((data.serviceOrderCount || 0) / total * 100)
    orderOverview.value[1].count = data.fosterOrderCount || 0
    orderOverview.value[1].percent = Math.round((data.fosterOrderCount || 0) / total * 100)
    orderOverview.value[2].count = data.goodsOrderCount || 0
    orderOverview.value[2].percent = Math.round((data.goodsOrderCount || 0) / total * 100)
  } catch (e) {
    console.error('获取看板数据失败', e)
  }
})

const quickActions = ref([
  { path: '/pets', label: '新增宠物档案', icon: 'Plus', color: '#409eff' },
  { path: '/members', label: '新增会员', icon: 'Plus', color: '#67c23a' },
  { path: '/foster-beds', label: '管理床位', icon: 'HomeFilled', color: '#e6a23c' },
  { path: '/orders', label: '查看订单', icon: 'Tickets', color: '#f56c6c' },
  { path: '/health-reports', label: '健康报告', icon: 'DocumentChecked', color: '#909399' }
])
</script>

<style scoped lang="scss">
.dashboard {
  .header-date {
    font-size: 14px;
    color: #909399;
  }
}

.stat-card {
  .stat-card-inner {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .stat-info {
    flex: 1;
  }

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.order-overview {
  .overview-item {
    margin-bottom: 20px;

    &:last-child {
      margin-bottom: 0;
    }
  }

  .overview-label {
    font-size: 14px;
    color: #606266;
    margin-bottom: 8px;
  }

  .overview-count {
    font-size: 13px;
    color: #909399;
    margin-top: 4px;
    text-align: right;
  }
}

.quick-actions {
  .quick-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border-radius: 8px;
    cursor: pointer;
    transition: background 0.2s;
    font-size: 14px;
    color: #606266;

    &:hover {
      background: #f5f7fa;
    }
  }
}
</style>