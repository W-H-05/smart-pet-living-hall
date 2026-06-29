<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">服务项目管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增服务</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="名称" clearable @clear="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 100px" @change="search">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
          <el-button :icon="RefreshRight" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column label="服务图片" width="90">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="row.image"
            :preview-src-list="[row.image]"
            fit="cover"
            style="width: 50px; height: 50px; border-radius: 4px"
          />
          <span v-else class="no-image">无图</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column label="分类" width="100">
        <template #default="{ row }">{{ categoryLabel(row.category) }}</template>
      </el-table-column>
      <el-table-column label="价格" width="100">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="duration" label="时长(分钟)" width="100" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
          <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="toggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button type="danger" link :icon="Delete" @click="handleDelete(row.id)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑服务' : '新增服务'" width="520px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="default">
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" style="width: 100%">
                <el-option label="洗护" value="WASH" />
                <el-option label="美容" value="BEAUTY" />
                <el-option label="诊疗" value="MEDICAL" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="时长(分钟)">
          <el-input-number v-model="form.duration" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="服务图片">
          <div class="image-form-row">
            <el-input v-model="form.image" placeholder="请输入图片URL" clearable style="flex: 1" />
            <el-image
              v-if="form.image"
              :src="form.image"
              :preview-src-list="[form.image]"
              fit="cover"
              style="width: 80px; height: 80px; border-radius: 4px; margin-left: 10px"
            />
            <div v-else class="image-placeholder">无预览</div>
          </div>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { Plus, Search, RefreshRight, Edit, Delete } from '@element-plus/icons-vue'
import { getServiceItemList, createServiceItem, updateServiceItem, deleteServiceItem, updateServiceItemStatus } from '@/api/modules/serviceItem'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ keyword: '', status: null as number | null, page: 1, size: 10 })
const form = reactive({ name: '', category: '', price: null as number | null, duration: null as number | null, description: '', image: '' })
const rules = { name: [{ required: true, message: '请输入名称', trigger: 'blur' }], category: [{ required: true, message: '请输入分类', trigger: 'blur' }], price: [{ required: true, message: '请输入价格', trigger: 'blur' }] }

function categoryLabel(cat: string) {
  const map: Record<string, string> = { WASH: '洗护', BEAUTY: '美容', MEDICAL: '诊疗' }
  return map[cat] || cat
}

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getServiceItemList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function search() { query.page = 1; fetchData() }
function reset() { query.keyword = ''; query.status = null; search() }

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  Object.assign(form, row ? { name: row.name, category: row.category, price: row.price, duration: row.duration, description: row.description || '', image: row.image || '' } : { name: '', category: '', price: null, duration: null, description: '', image: '' })
  if (!row) formRef.value?.resetFields()
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    editingId.value ? await updateServiceItem(editingId.value, form) : await createServiceItem(form)
    ElMessage.success(editingId.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该服务项目吗？', '提示', { type: 'warning' })
  await deleteServiceItem(id)
  ElMessage.success('删除成功')
  fetchData()
}

async function toggleStatus(row: any) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateServiceItemStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
.no-image { color: #909399; font-size: 12px; }
.image-form-row { display: flex; align-items: center; width: 100%; }
.image-placeholder {
  width: 80px; height: 80px; margin-left: 10px;
  display: flex; align-items: center; justify-content: center;
  background: #f5f7fa; color: #909399; font-size: 12px;
  border: 1px dashed #dcdfe6; border-radius: 4px;
}
</style>