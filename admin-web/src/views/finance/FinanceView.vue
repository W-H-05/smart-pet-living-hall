<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">财务统计</h2>
    </div>

    <!-- 概览卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header><span class="card-title">月度收入趋势</span></template>
          <div ref="trendChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header><span class="card-title">收入构成</span></template>
          <div ref="pieChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getFinanceOverview, getMonthlyTrend, getCategoryRevenue } from '@/api/modules/finance'

const trendChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

const statCards = reactive([
  { label: '总收入', value: '¥0.00' },
  { label: '本月收入', value: '¥0.00' },
  { label: '今日收入', value: '¥0.00' },
  { label: '总订单数', value: '0' },
  { label: '会员数', value: '0' },
  { label: '人均消费', value: '¥0.00' },
  { label: '服务收入', value: '¥0.00' },
  { label: '寄养收入', value: '¥0.00' },
])

function formatAmount(val: any) {
  const n = Number(val)
  if (isNaN(n)) return '¥0.00'
  return '¥' + n.toFixed(2)
}

async function loadData() {
  try {
    const [overviewRes, trendRes, categoryRes] = await Promise.all([
      getFinanceOverview(),
      getMonthlyTrend(),
      getCategoryRevenue()
    ])
    const ov = overviewRes.data
    statCards[0].value = formatAmount(ov.totalRevenue)
    statCards[1].value = formatAmount(ov.monthRevenue)
    statCards[2].value = formatAmount(ov.todayRevenue)
    statCards[3].value = String(ov.totalOrders || 0)
    statCards[4].value = String(ov.memberCount || 0)
    statCards[5].value = formatAmount(ov.avgConsumption)
    statCards[6].value = formatAmount(ov.serviceRevenue)
    statCards[7].value = formatAmount(ov.fosterRevenue)

    await nextTick()
    renderTrendChart(trendRes.data)
    renderPieChart(categoryRes.data)
  } catch (e) {
    console.error('加载财务数据失败', e)
  }
}

function renderTrendChart(data: any) {
  if (!trendChartRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendChartRef.value)
  }
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: data.months || [],
      axisLabel: { rotate: 30 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: '¥{value}' }
    },
    series: [{
      name: '收入',
      type: 'bar',
      data: (data.values || []).map((v: any) => Number(v)),
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#667eea' },
          { offset: 1, color: '#a8b3f5' }
        ])
      }
    }]
  })
}

function renderPieChart(data: any) {
  if (!pieChartRef.value) return
  if (!pieChart) {
    pieChart = echarts.init(pieChartRef.value)
  }
  const categories = data.categories || []
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: ¥{c}' },
    series: [{
      type: 'pie',
      radius: ['50%', '75%'],
      center: ['50%', '50%'],
      itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n¥{c}' },
      data: categories.map((c: any) => ({ name: c.name, value: Number(c.value) }))
    }]
  })
}

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped lang="scss">
.stat-row {
  margin-bottom: 0;
}

.stat-card {
  text-align: center;
  cursor: default;

  .stat-label {
    font-size: 13px;
    color: #999;
    margin-bottom: 8px;
  }

  .stat-value {
    font-size: 22px;
    font-weight: 700;
    color: #333;
  }
}

.card-title {
  font-size: 15px;
  font-weight: 600;
}
</style>