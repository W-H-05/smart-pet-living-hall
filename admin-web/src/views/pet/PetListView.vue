<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">宠物档案管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增宠物</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="名称/品种" clearable @clear="search" />
        </el-form-item>
        <el-form-item label="物种">
          <el-select v-model="query.species" placeholder="全部" clearable style="width: 120px">
            <el-option label="狗" value="DOG" />
            <el-option label="猫" value="CAT" />
          </el-select>
        </el-form-item>
        <el-form-item label="会员ID">
          <el-input v-model="query.memberId" placeholder="会员ID" clearable style="width: 120px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="search">搜索</el-button>
          <el-button :icon="RefreshRight" @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 表格 -->
    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" min-width="120" />
      <el-table-column label="物种" width="80">
        <template #default="{ row }">{{ row.species === 'DOG' ? '狗' : row.species === 'CAT' ? '猫' : '其他' }}</template>
      </el-table-column>
      <el-table-column prop="breed" label="品种" width="120" />
      <el-table-column label="性别" width="70">
        <template #default="{ row }">{{ row.gender === 1 ? '公' : row.gender === 2 ? '母' : '-' }}</template>
      </el-table-column>
      <el-table-column prop="weight" label="体重(kg)" width="90" />
      <el-table-column label="绝育" width="70">
        <template #default="{ row }">
          <el-tag :type="row.isSterilized === 1 ? 'success' : 'info'" size="small">
            {{ row.isSterilized === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="memberName" label="所属会员" min-width="120" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
          <el-button type="danger" link :icon="Delete" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @change="fetchData"
      />
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑宠物' : '新增宠物'"
      width="600px"
      top="5vh"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="default">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入宠物名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物种" prop="species">
              <el-select v-model="form.species" placeholder="请选择物种" style="width: 100%">
                <el-option label="狗" value="DOG" />
                <el-option label="猫" value="CAT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品种" prop="breed">
              <el-input v-model="form.breed" placeholder="请输入品种" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="form.gender" placeholder="请选择" style="width: 100%">
                <el-option label="公" :value="1" />
                <el-option label="母" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出生日期">
              <el-date-picker v-model="form.birthday" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)">
              <el-input-number v-model="form.weight" :min="0" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属会员" prop="memberId">
              <el-input-number v-model="form.memberId" :min="1" style="width: 100%" placeholder="会员ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否绝育">
              <el-switch v-model="form.isSterilized" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="头像URL">
          <el-input v-model="form.photo" placeholder="请输入头像URL" />
        </el-form-item>
        <el-form-item label="病史">
          <el-input v-model="form.medicalHistory" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-form-item label="过敏史">
          <el-input v-model="form.allergies" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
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
import { getPetList, createPet, updatePet, deletePet } from '@/api/modules/pet'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ keyword: '', species: '', memberId: '', page: 1, size: 10 })
const form = reactive({
  name: '', species: '', breed: '', gender: null as number | null,
  birthday: '', weight: null as number | null, memberId: null as number | null,
  isSterilized: 0, photo: '', medicalHistory: '', allergies: '', remark: ''
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  species: [{ required: true, message: '请选择物种', trigger: 'change' }],
  memberId: [{ required: true, message: '请输入会员ID', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getPetList(query)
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
  query.species = ''
  query.memberId = ''
  search()
}

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  if (row) {
    Object.assign(form, {
      name: row.name, species: row.species, breed: row.breed || '',
      gender: row.gender, birthday: row.birthday || '', weight: row.weight,
      memberId: row.memberId, isSterilized: row.isSterilized || 0,
      photo: row.photo || '',
      medicalHistory: row.medicalHistory || '', allergies: row.allergies || '', remark: row.remark || ''
    })
  } else {
    Object.assign(form, {
      name: '', species: '', breed: '', gender: null, birthday: '', weight: null,
      memberId: null, isSterilized: 0, photo: '',
      medicalHistory: '', allergies: '', remark: ''
    })
    formRef.value?.resetFields()
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (editingId.value) {
      await updatePet(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createPet(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该宠物档案吗？', '提示', { type: 'warning' })
  await deletePet(id)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.pagination-wrapper {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>