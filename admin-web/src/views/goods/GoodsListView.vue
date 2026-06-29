<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">宠物商品管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增商品</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="商品名称" clearable @clear="search" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 100px" @change="search">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="推荐">
          <el-select v-model="query.isRecommend" placeholder="全部" clearable style="width: 100px" @change="search">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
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
      <el-table-column label="图片/品牌" width="140">
        <template #default="{ row }">
          <div class="img-brand-cell">
            <el-image
              v-if="row.mainImage"
              :src="row.mainImage"
              :preview-src-list="[row.mainImage]"
              fit="cover"
              style="width: 40px; height: 40px; border-radius: 4px"
            />
            <span v-else class="no-image">无图</span>
            <span class="brand-text">{{ row.brand || '-' }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" min-width="160" />
      <el-table-column prop="categoryName" label="分类" width="100" />
      <el-table-column label="价格" width="90">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="80" />
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column label="推荐" width="70">
        <template #default="{ row }">
          <el-tag v-if="row.isRecommend === 1" type="success" size="small">推荐</el-tag>
          <el-tag v-else type="info" size="small">否</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="70">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑商品' : '新增商品'" width="650px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" size="default">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类名称" prop="categoryName">
              <el-input v-model="form.categoryName" placeholder="如：猫粮" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="form.brand" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="售价" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片">
          <div class="image-form-row">
            <el-input v-model="form.mainImage" placeholder="请输入图片URL" clearable style="flex: 1" />
            <el-image
              v-if="form.mainImage"
              :src="form.mainImage"
              :preview-src-list="[form.mainImage]"
              fit="cover"
              style="width: 80px; height: 80px; border-radius: 4px; margin-left: 10px"
            />
            <div v-else class="image-placeholder">无预览</div>
          </div>
        </el-form-item>
        <el-form-item label="推荐">
          <el-switch v-model="form.isRecommend" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="商品描述">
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
import { getGoodsList, createGoods, updateGoods, deleteGoods, updateGoodsStatus } from '@/api/modules/goods'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({
  keyword: '',
  status: null as number | null,
  isRecommend: null as number | null,
  page: 1,
  size: 10
})

const form = reactive({
  name: '',
  categoryId: null as number | null,
  categoryName: '',
  brand: '',
  price: null as number | null,
  originalPrice: null as number | null,
  stock: null as number | null,
  description: '',
  mainImage: '',
  detailImages: '',
  specifications: '',
  isRecommend: 0,
  sortOrder: 0
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getGoodsList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  fetchData()
}

function reset() {
  query.keyword = ''
  query.status = null
  query.isRecommend = null
  search()
}

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  Object.assign(form, row ? {
    name: row.name,
    categoryId: row.categoryId,
    categoryName: row.categoryName,
    brand: row.brand,
    price: row.price,
    originalPrice: row.originalPrice,
    stock: row.stock,
    description: row.description || '',
    mainImage: row.mainImage || '',
    detailImages: row.detailImages || '',
    specifications: row.specifications || '',
    isRecommend: row.isRecommend || 0,
    sortOrder: row.sortOrder || 0
  } : {
    name: '',
    categoryId: null,
    categoryName: '',
    brand: '',
    price: null,
    originalPrice: null,
    stock: null,
    description: '',
    mainImage: '',
    detailImages: '',
    specifications: '',
    isRecommend: 0,
    sortOrder: 0
  })
  if (!row) formRef.value?.resetFields()
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    editingId.value ? await updateGoods(editingId.value, form) : await createGoods(form)
    ElMessage.success(editingId.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' })
  await deleteGoods(id)
  ElMessage.success('删除成功')
  fetchData()
}

async function toggleStatus(row: any) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateGoodsStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
.no-image { color: #909399; font-size: 12px; }
.img-brand-cell { display: flex; align-items: center; gap: 8px; }
.brand-text { color: #606266; font-size: 12px; }
.image-form-row { display: flex; align-items: center; width: 100%; }
.image-placeholder {
  width: 80px; height: 80px; margin-left: 10px;
  display: flex; align-items: center; justify-content: center;
  background: #f5f7fa; color: #909399; font-size: 12px;
  border: 1px dashed #dcdfe6; border-radius: 4px;
}
</style>
