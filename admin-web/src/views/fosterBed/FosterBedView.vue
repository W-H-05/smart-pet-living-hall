<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">寄养床位管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增床位</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px" @change="search">
            <el-option label="空闲" value="IDLE" />
            <el-option label="占用" value="OCCUPIED" />
            <el-option label="维护" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="编号/名称" clearable @clear="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
          <el-button :icon="RefreshRight" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 卡片网格 -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="bed in tableData" :key="bed.id" style="margin-bottom: 16px">
        <el-card shadow="hover" class="bed-card" :class="bedClass(bed.status)">
          <div class="bed-number">{{ bed.bedNo }}</div>
          <div class="bed-name">{{ bed.name }}</div>
          <div class="bed-type">{{ bed.type }}</div>
          <el-tag :type="statusTag(bed.status)" size="small" effect="dark" class="bed-tag">
            {{ statusLabel(bed.status) }}
          </el-tag>
          <div class="bed-actions">
            <el-button size="small" :icon="Edit" @click="openDialog(bed)">编辑</el-button>
            <el-dropdown trigger="click" @command="(cmd: string) => handleStatusChange(bed.id, cmd)">
              <el-button size="small" :icon="SwitchButton">状态</el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="IDLE" v-if="bed.status !== 'IDLE'">空闲</el-dropdown-item>
                  <el-dropdown-item command="OCCUPIED" v-if="bed.status !== 'OCCUPIED'">占用</el-dropdown-item>
                  <el-dropdown-item command="MAINTENANCE" v-if="bed.status !== 'MAINTENANCE'">维护</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(bed.id)" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="query.page" v-model:page-size="query.size"
        :total="total" :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next" @change="fetchData"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑床位' : '新增床位'" width="480px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="default">
        <el-form-item label="床位编号" prop="bedNo">
          <el-input v-model="form.bedNo" />
        </el-form-item>
        <el-form-item label="床位名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="床位类型">
          <el-input v-model="form.type" placeholder="如：标准间、豪华间" />
        </el-form-item>
        <el-form-item label="每日价格">
          <el-input-number v-model="form.pricePerDay" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.sizeDesc" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight, Edit, Delete, SwitchButton } from '@element-plus/icons-vue'
import { getFosterBedList, createFosterBed, updateFosterBed, deleteFosterBed, updateFosterBedStatus } from '@/api/modules/fosterBed'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ keyword: '', status: '', page: 1, size: 12 })
const form = reactive({ bedNo: '', name: '', type: '', pricePerDay: null as number | null, sizeDesc: '' })
const rules = { bedNo: [{ required: true, message: '请输入编号', trigger: 'blur' }], name: [{ required: true, message: '请输入名称', trigger: 'blur' }] }

const statusMap: Record<string, string> = { IDLE: '空闲', OCCUPIED: '占用', MAINTENANCE: '维护' }
const statusTagMap: Record<string, string> = { IDLE: 'success', OCCUPIED: 'warning', MAINTENANCE: 'danger' }
function statusLabel(v: string) { return statusMap[v] || v }
function statusTag(v: string) { return statusTagMap[v] || 'info' }
function bedClass(v: string) { return `bed-${v.toLowerCase()}` }

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getFosterBedList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function search() { query.page = 1; fetchData() }
function reset() { query.keyword = ''; query.status = ''; search() }

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  Object.assign(form, row ? { bedNo: row.bedNo, name: row.name, type: row.type || '', pricePerDay: row.pricePerDay, sizeDesc: row.sizeDesc || '' } : { bedNo: '', name: '', type: '', pricePerDay: null, sizeDesc: '' })
  if (!row) formRef.value?.resetFields()
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    editingId.value ? await updateFosterBed(editingId.value, form) : await createFosterBed(form)
    ElMessage.success(editingId.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该床位吗？', '提示', { type: 'warning' })
  await deleteFosterBed(id)
  ElMessage.success('删除成功')
  fetchData()
}

async function handleStatusChange(id: number, status: string) {
  await updateFosterBedStatus(id, status)
  ElMessage.success('状态更新成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.bed-card {
  border-radius: 12px;
  text-align: center;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0;
    height: 4px;
  }

  &.bed-idle::before { background: #67c23a; }
  &.bed-occupied::before { background: #e6a23c; }
  &.bed-maintenance::before { background: #f56c6c; }

  &:hover { transform: translateY(-3px); }

  .bed-number { font-size: 24px; font-weight: 700; color: #303133; margin-bottom: 4px; font-family: monospace; }
  .bed-name { font-size: 14px; color: #606266; margin-bottom: 4px; }
  .bed-type { font-size: 12px; color: #909399; margin-bottom: 8px; }
  .bed-tag { margin-bottom: 12px; }
  .bed-actions { display: flex; gap: 6px; justify-content: center; flex-wrap: wrap; }
}

.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>