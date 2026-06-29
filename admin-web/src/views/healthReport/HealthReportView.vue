<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">健康报告管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增报告</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="宠物ID">
          <el-input v-model="query.petId" placeholder="宠物ID" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item label="报告类型">
          <el-select v-model="query.reportType" placeholder="全部" clearable style="width: 120px">
            <el-option label="体检" value="CHECKUP" />
            <el-option label="疫苗" value="VACCINE" />
            <el-option label="养护方案" value="CARE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="标题" clearable @clear="search" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
          <el-button :icon="RefreshRight" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="140" show-overflow-tooltip />
      <el-table-column prop="petName" label="宠物" width="100" />
      <el-table-column prop="memberName" label="会员" width="100" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag size="small">{{ typeLabel(row.reportType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="checkDate" label="报告日期" width="120" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <div class="op-btns">
            <el-button type="primary" link :icon="View" size="small" @click="viewReport(row)">查看</el-button>
            <el-button type="success" link :icon="Edit" size="small" @click="openDialog(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" size="small" @click="handleDelete(row.id)">删除</el-button>
          </div>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑报告' : '新增报告'" width="600px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="default">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物ID" prop="petId">
              <el-input-number v-model="form.petId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员ID" prop="memberId">
              <el-input-number v-model="form.memberId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报告类型" prop="reportType">
              <el-select v-model="form.reportType" style="width: 100%">
                <el-option label="体检" value="CHECKUP" />
                <el-option label="疫苗" value="VACCINE" />
                <el-option label="养护方案" value="CARE" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报告日期" prop="checkDate">
              <el-date-picker v-model="form.checkDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="诊断">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="建议">
          <el-input v-model="form.suggestion" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情 -->
    <el-dialog v-model="viewDialogVisible" title="报告详情" width="600px" top="5vh">
      <el-descriptions :column="2" border v-if="viewData">
        <el-descriptions-item label="宠物">{{ viewData.petName }}</el-descriptions-item>
        <el-descriptions-item label="会员">{{ viewData.memberName }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ typeLabel(viewData.reportType) }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ viewData.checkDate }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ viewData.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">{{ viewData.content }}</el-descriptions-item>
        <el-descriptions-item label="诊断" :span="2">{{ viewData.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="建议" :span="2">{{ viewData.suggestion }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight, Edit, Delete, View } from '@element-plus/icons-vue'
import { getHealthReportList, createHealthReport, updateHealthReport, deleteHealthReport } from '@/api/modules/healthReport'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const viewData = ref<any>(null)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ petId: '', reportType: '', keyword: '', page: 1, size: 10 })
const form = reactive({ petId: null as number | null, memberId: null as number | null, reportType: '', title: '', checkDate: '', content: '', diagnosis: '', suggestion: '' })
const rules = { petId: [{ required: true, message: '请输入宠物ID', trigger: 'blur' }], memberId: [{ required: true, message: '请输入会员ID', trigger: 'blur' }], reportType: [{ required: true, message: '请选择报告类型', trigger: 'change' }], title: [{ required: true, message: '请输入标题', trigger: 'blur' }], checkDate: [{ required: true, message: '请选择报告日期', trigger: 'change' }] }

const typeMap: Record<string, string> = { CHECKUP: '体检', VACCINE: '疫苗', CARE: '养护方案', OTHER: '其他' }
function typeLabel(v: string) { return typeMap[v] || v }

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getHealthReportList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function search() { query.page = 1; fetchData() }
function reset() { query.petId = ''; query.reportType = ''; query.keyword = ''; search() }

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  Object.assign(form, row ? { petId: row.petId, memberId: row.memberId, reportType: row.reportType, title: row.title, checkDate: row.checkDate || '', content: row.content || '', diagnosis: row.diagnosis || '', suggestion: row.suggestion || '' } : { petId: null, memberId: null, reportType: '', title: '', checkDate: '', content: '', diagnosis: '', suggestion: '' })
  if (!row) formRef.value?.resetFields()
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    editingId.value ? await updateHealthReport(editingId.value, form) : await createHealthReport(form)
    ElMessage.success(editingId.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该报告吗？', '提示', { type: 'warning' })
  await deleteHealthReport(id)
  ElMessage.success('删除成功')
  fetchData()
}

function viewReport(row: any) {
  viewData.value = row
  viewDialogVisible.value = true
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
.op-btns { display: flex; flex-wrap: nowrap; align-items: center; gap: 2px; }
</style>