<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">会员管理</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog()">新增会员</el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="姓名/手机号" clearable @clear="search" />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="query.level" placeholder="全部" clearable style="width: 120px">
            <el-option label="普通" value="NORMAL" />
            <el-option label="银卡" value="SILVER" />
            <el-option label="金卡" value="GOLD" />
            <el-option label="钻石" value="DIAMOND" />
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
      <el-table-column prop="nickname" label="姓名" min-width="100" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="性别" width="70">
        <template #default="{ row }">{{ row.gender === 1 ? '男' : row.gender === 2 ? '女' : '-' }}</template>
      </el-table-column>
      <el-table-column label="等级" width="80">
        <template #default="{ row }">
          <el-tag :type="levelTag(row.level)" size="small">{{ levelLabel(row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="totalConsumption" label="累计消费" width="110">
        <template #default="{ row }">¥{{ row.totalConsumption || 0 }}</template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link :icon="Edit" @click="openDialog(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑会员' : '新增会员'" width="560px" top="5vh" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" size="default">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="nickname">
              <el-input v-model="form.nickname" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender" style="width: 100%">
                <el-option label="男" :value="1" />
                <el-option label="女" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="会员等级">
              <el-select v-model="form.level" style="width: 100%">
                <el-option label="普通" value="NORMAL" />
                <el-option label="银卡" value="SILVER" />
                <el-option label="金卡" value="GOLD" />
                <el-option label="钻石" value="DIAMOND" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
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
import { getMemberList, createMember, updateMember, deleteMember } from '@/api/modules/member'
import type { FormInstance } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const query = reactive({ keyword: '', level: '', page: 1, size: 10 })
const form = reactive({ nickname: '', phone: '', gender: null as number | null, level: 'NORMAL', remark: '' })
const rules = {
  nickname: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const levelMap: Record<string, string> = { NORMAL: '普通', SILVER: '银卡', GOLD: '金卡', DIAMOND: '钻石' }
const levelTagMap: Record<string, string> = { NORMAL: 'info', SILVER: 'warning', GOLD: '', DIAMOND: 'danger' }
function levelLabel(v: string) { return levelMap[v] || v }
function levelTag(v: string) { return levelTagMap[v] || 'info' }

async function fetchData() {
  loading.value = true
  try {
    const res: any = await getMemberList(query)
    tableData.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally { loading.value = false }
}

function search() { query.page = 1; fetchData() }
function reset() { query.keyword = ''; query.level = ''; search() }

function openDialog(row?: any) {
  editingId.value = row ? row.id : null
  if (row) {
    Object.assign(form, { nickname: row.nickname, phone: row.phone, gender: row.gender, level: row.level, remark: row.remark || '' })
  } else {
    Object.assign(form, { nickname: '', phone: '', gender: null, level: 'NORMAL', remark: '' })
    formRef.value?.resetFields()
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    editingId.value ? await updateMember(editingId.value, form) : await createMember(form)
    ElMessage.success(editingId.value ? '更新成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该会员吗？', '提示', { type: 'warning' })
  await deleteMember(id)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.pagination-wrapper { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>