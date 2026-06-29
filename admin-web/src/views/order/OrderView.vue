<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">订单管理</h2>
    </div>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange" type="border-card" class="order-tabs">
      <el-tab-pane label="服务订单" name="service" />
      <el-tab-pane label="寄养订单" name="foster" />
      <el-tab-pane label="商品订单" name="goods" />
    </el-tabs>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="订单号" clearable @clear="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable @change="search" style="width: 130px">
            <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
          <el-button :icon="RefreshRight" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="orderNo" label="订单号" width="180">
        <template #default="{ row }">
          <span class="order-no-link" @click="handleViewDetail(row)">{{ row.orderNo }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="memberName" label="会员" width="100" />
      <el-table-column prop="petName" label="宠物" width="100" />
      <el-table-column label="金额" width="100">
        <template #default="{ row }">¥{{ row.actualAmount || row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="支付方式" width="100">
        <template #default="{ row }">{{ payMethodLabel(row.paymentMethod) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="activeTab === 'service'" prop="serviceName" label="服务项目" min-width="120" />
      <el-table-column v-if="activeTab === 'foster'" prop="bedNo" label="床位" min-width="100" />
      <el-table-column v-if="activeTab === 'goods'" prop="deliveryName" label="收货人" min-width="100" />
      <el-table-column label="创建时间" width="170">
        <template #default="{ row }">{{ row.createTime }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <template v-if="activeTab === 'service'">
            <el-button v-if="row.status === 'PAID'" type="primary" link @click="confirmService(row.id)">确认服务</el-button>
            <el-button v-if="row.status === 'CONFIRMED'" type="success" link @click="completeService(row.id)">完成</el-button>
            <el-button v-if="['PAID', 'CONFIRMED'].includes(row.status)" type="danger" link @click="cancelService(row.id)">取消</el-button>
          </template>
          <template v-if="activeTab === 'foster'">
            <el-button v-if="row.status === 'PAID'" type="primary" link @click="checkIn(row.id)">入住</el-button>
            <el-button v-if="row.status === 'CHECKED_IN'" type="success" link @click="checkOut(row.id)">退房</el-button>
            <el-button v-if="['PAID', 'CHECKED_IN'].includes(row.status)" type="danger" link @click="cancelFoster(row.id)">取消</el-button>
          </template>
          <template v-if="activeTab === 'goods'">
            <el-button v-if="row.status === 'PAID'" type="primary" link @click="ship(row.id)">发货</el-button>
            <el-button v-if="['PAID', 'DELIVERED'].includes(row.status)" type="danger" link @click="cancelGoods(row.id)">取消</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next" @change="fetchData"
      />
    </div>

    <el-drawer v-model="detailVisible" title="订单详情" size="520px" v-loading="detailLoading">
      <el-descriptions v-if="detailData" :column="1" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">{{ orderTypeLabel }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="statusTag(detailData.status)" size="small">{{ statusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="会员姓名">{{ detailData.memberName || '-' }}</el-descriptions-item>
        <template v-if="activeTab !== 'goods'">
          <el-descriptions-item label="宠物名称">{{ detailData.petName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ detailData.contactName || detailData.contacts || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ detailData.contactPhone || detailData.contactTel || '-' }}</el-descriptions-item>
          <el-descriptions-item label="预约时间">{{ detailData.appointmentTime || detailData.startTime || '-' }}</el-descriptions-item>
        </template>
        <template v-if="activeTab === 'goods'">
          <el-descriptions-item label="收货人">{{ detailData.deliveryName || detailData.receiver || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detailData.deliveryPhone || detailData.receiverPhone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ detailData.deliveryAddress || detailData.address || '-' }}</el-descriptions-item>
        </template>
        <el-descriptions-item label="金额">¥{{ detailData.actualAmount || detailData.totalAmount || 0 }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ payMethodLabel(detailData.paymentMethod) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailData.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detailData.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="activeTab === 'goods' && detailData && detailData.items && detailData.items.length" class="detail-section">
        <div class="detail-section-title">商品明细</div>
        <el-table :data="detailData.items" border size="small">
          <el-table-column prop="goodsName" label="商品名称" min-width="140" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.unitPrice }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, RefreshRight } from '@element-plus/icons-vue'
import {
  getServiceOrderList, updateServiceOrderStatus, cancelServiceOrder, getServiceOrderDetail,
  getFosterOrderList, checkInFosterOrder, checkOutFosterOrder, cancelFosterOrder,
  getGoodsOrderList, shipGoodsOrder, cancelGoodsOrder, getGoodsOrderDetail
} from '@/api/modules/order'

const activeTab = ref('service')
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const query = reactive({ keyword: '', status: '', page: 1, size: 10 })

const detailVisible = ref(false)
const detailLoading = ref(false)
const detailData = ref<any>(null)

const orderTypeLabel = computed(() => {
  const map: Record<string, string> = { service: '服务订单', foster: '寄养订单', goods: '商品订单' }
  return map[activeTab.value] || ''
})

const statusOptions = computed(() => {
  const map: Record<string, { label: string; value: string }[]> = {
    service: [
      { label: '待支付', value: 'PENDING' }, { label: '已支付', value: 'PAID' },
      { label: '已确认', value: 'CONFIRMED' }, { label: '服务中', value: 'IN_PROGRESS' },
      { label: '已完成', value: 'COMPLETED' }, { label: '已取消', value: 'CANCELLED' }
    ],
    foster: [
      { label: '待支付', value: 'PENDING' }, { label: '已支付', value: 'PAID' },
      { label: '已入住', value: 'CHECKED_IN' }, { label: '已退房', value: 'CHECKED_OUT' }, { label: '已取消', value: 'CANCELLED' }
    ],
    goods: [
      { label: '待支付', value: 'PENDING' }, { label: '已支付', value: 'PAID' },
      { label: '已发货', value: 'DELIVERED' }, { label: '已收货', value: 'RECEIVED' }, { label: '已取消', value: 'CANCELLED' }
    ]
  }
  return map[activeTab.value] || []
})

function statusTag(status: string) {
  const map: Record<string, string> = { PENDING: 'info', PAID: 'warning', CONFIRMED: '', IN_PROGRESS: '', COMPLETED: 'success', CANCELLED: 'danger', CHECKED_IN: '', CHECKED_OUT: 'success', DELIVERED: '', RECEIVED: 'success' }
  return map[status] || 'info'
}

function statusLabel(status: string) {
  const map: Record<string, string> = { PENDING: '待支付', PAID: '已支付', CONFIRMED: '已确认', IN_PROGRESS: '服务中', COMPLETED: '已完成', CANCELLED: '已取消', CHECKED_IN: '已入住', CHECKED_OUT: '已退房', DELIVERED: '已发货', RECEIVED: '已收货', SHIPPED: '已发货' }
  return map[status] || status
}

function payMethodLabel(method: string) {
  const map: Record<string, string> = { WECHAT: '微信支付', BALANCE: '余额支付', CASH: '现金' }
  return map[method] || method || '-'
}

async function fetchData() {
  loading.value = true
  try {
    let res: any
    if (activeTab.value === 'service') res = await getServiceOrderList(query)
    else if (activeTab.value === 'foster') res = await getFosterOrderList(query)
    else res = await getGoodsOrderList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function handleTabChange() { query.page = 1; query.status = ''; fetchData() }
function search() { query.page = 1; fetchData() }
function reset() { query.keyword = ''; query.status = ''; search() }

async function handleViewDetail(order: any) {
  detailVisible.value = true
  detailLoading.value = true
  detailData.value = null
  try {
    let res: any
    if (activeTab.value === 'goods') {
      res = await getGoodsOrderDetail(order.id)
    } else {
      res = await getServiceOrderDetail(order.id)
    }
    detailData.value = res.data || res
  } catch (e) {
    detailData.value = order
  } finally {
    detailLoading.value = false
  }
}

async function confirmService(id: number) { await updateServiceOrderStatus(id, 'CONFIRMED'); ElMessage.success('已确认'); fetchData() }
async function completeService(id: number) { await updateServiceOrderStatus(id, 'COMPLETED'); ElMessage.success('已完成'); fetchData() }
async function cancelService(id: number) {
  await ElMessageBox.prompt('请输入取消原因', '取消服务订单', { inputType: 'textarea' })
    .then(async ({ value }) => { await cancelServiceOrder(id, value); ElMessage.success('已取消'); fetchData() })
    .catch(() => {})
}
async function checkIn(id: number) { await checkInFosterOrder(id); ElMessage.success('已入住'); fetchData() }
async function checkOut(id: number) { await checkOutFosterOrder(id); ElMessage.success('已退房'); fetchData() }
async function cancelFoster(id: number) {
  await ElMessageBox.prompt('请输入取消原因', '取消寄养订单', { inputType: 'textarea' })
    .then(async ({ value }) => { await cancelFosterOrder(id, value); ElMessage.success('已取消'); fetchData() })
    .catch(() => {})
}
async function ship(id: number) { await shipGoodsOrder(id); ElMessage.success('已发货'); fetchData() }
async function cancelGoods(id: number) {
  await ElMessageBox.prompt('请输入取消原因', '取消商品订单', { inputType: 'textarea' })
    .then(async ({ value }) => { await cancelGoodsOrder(id, value); ElMessage.success('已取消'); fetchData() })
    .catch(() => {})
}

import { onMounted } from 'vue'
onMounted(fetchData)
</script>

<style scoped lang="scss">
.order-tabs { margin-bottom: 16px; }
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
.order-no-link {
  color: #409eff;
  text-decoration: underline;
  cursor: pointer;
}
.detail-section { margin-top: 20px; }
.detail-section-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #303133;
}
</style>
