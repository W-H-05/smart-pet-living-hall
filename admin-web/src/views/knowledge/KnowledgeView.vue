<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">知识库管理</h2>
      <div class="header-actions">
        <el-button type="primary" :icon="Refresh" :loading="vectorizing" @click="handleFullVectorize">
          全量向量化
        </el-button>
        <el-button :icon="Upload" @click="uploadVisible = true">上传知识文件</el-button>
      </div>
    </div>

    <!-- 状态提示 -->
    <el-alert
      v-if="lastVectorizeTime"
      :title="`上次向量化时间：${lastVectorizeTime}`"
      type="success"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    />

    <!-- 向量化进度提示 -->
    <el-alert
      v-if="vectorizing"
      :title="progressMessage"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    >
      <el-progress
        :percentage="progressPercent"
        :status="progressPercent >= 100 ? 'success' : ''"
        style="margin-top: 8px"
      />
    </el-alert>

    <!-- 知识文件列表 -->
    <el-card class="knowledge-card">
      <template #header>
        <div class="card-header-row">
          <span class="card-title-text">知识文件列表</span>
          <span class="card-hint">支持 .txt / .md 格式文件</span>
        </div>
      </template>

      <div class="knowledge-list" v-loading="fileLoading">
        <div v-if="knowledgeFiles.length === 0" class="empty-state">
          <el-icon :size="48" color="#dcdfe6"><FolderOpened /></el-icon>
          <p>暂无知识文件，请上传文件后点击"全量向量化"</p>
        </div>
        <div v-for="(file, idx) in knowledgeFiles" :key="idx" class="knowledge-item">
          <div class="file-info">
            <el-icon :size="20" color="#409eff"><Document /></el-icon>
            <span class="file-name">{{ file.name }}</span>
            <span class="file-size">{{ file.size }}</span>
          </div>
          <div class="file-actions">
            <el-tag v-if="file.vectorized" type="success" size="small" effect="plain">已向量化</el-tag>
            <el-tag v-else type="info" size="small" effect="plain">未向量化</el-tag>
            <el-button type="primary" link size="small" :icon="View" @click="previewFile(file)">预览</el-button>
            <el-button type="danger" link size="small" :icon="Delete" @click="deleteFile(idx)">删除</el-button>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 向量化统计 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card class="stat-mini-card">
          <div class="stat-mini">
            <div class="stat-mini-icon" style="background: #ecf5ff">
              <el-icon :size="24" color="#409eff"><Document /></el-icon>
            </div>
            <div>
              <div class="stat-mini-num">{{ knowledgeFiles.length }}</div>
              <div class="stat-mini-label">知识文件</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-mini-card">
          <div class="stat-mini">
            <div class="stat-mini-icon" style="background: #f0f9eb">
              <el-icon :size="24" color="#67c23a"><CircleCheck /></el-icon>
            </div>
            <div>
              <div class="stat-mini-num">{{ vectorizedCount }}</div>
              <div class="stat-mini-label">已向量化</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-mini-card">
          <div class="stat-mini">
            <div class="stat-mini-icon" style="background: #fdf6ec">
              <el-icon :size="24" color="#e6a23c"><Clock /></el-icon>
            </div>
            <div>
              <div class="stat-mini-num">{{ totalChunks }}</div>
              <div class="stat-mini-label">向量片段</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 文件上传弹窗 -->
    <el-dialog v-model="uploadVisible" title="上传知识文件" width="480px" destroy-on-close>
      <el-upload
        ref="uploadRef"
        drag
        :http-request="handleUpload"
        :limit="10"
        accept=".txt,.md"
        :auto-upload="false"
        multiple
      >
        <el-icon :size="48" color="#c0c4cc"><UploadFilled /></el-icon>
        <div class="upload-text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="upload-tip">支持 .txt、.md 格式，单个文件不超过 10MB</div>
        </template>
      </el-upload>
      <template #footer>
        <el-button @click="uploadVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">开始上传</el-button>
      </template>
    </el-dialog>

    <!-- 文件预览弹窗 -->
    <el-dialog v-model="previewVisible" title="文件预览" width="700px" top="5vh">
      <div class="preview-content">
        <pre>{{ previewContent }}</pre>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Upload, Document, View, Delete, FolderOpened, CircleCheck, Clock, UploadFilled } from '@element-plus/icons-vue'
import { fullVectorize, getVectorizeStatus, listKnowledgeFiles, uploadFile } from '@/api/modules/knowledge'
import type { UploadInstance } from 'element-plus'

const vectorizing = ref(false)
const uploading = ref(false)
const uploadVisible = ref(false)
const previewVisible = ref(false)
const previewContent = ref('')
const lastVectorizeTime = ref('')
const uploadRef = ref<UploadInstance>()
const fileLoading = ref(false)

// 进度追踪
const progressMessage = ref('')
const progressPercent = ref(0)
let pollTimer: ReturnType<typeof setInterval> | null = null

interface KnowledgeFile {
  name: string
  size: string
  category?: string
  lastModified?: string
  vectorized?: boolean
}

const knowledgeFiles = ref<KnowledgeFile[]>([])

const vectorizedCount = ref(0)
const totalChunks = ref(0)

async function fetchFiles() {
  try {
    fileLoading.value = true
    const res = await listKnowledgeFiles()
    const files = (res as any).data || res || []
    knowledgeFiles.value = Array.isArray(files) ? files : []
  } catch {
    knowledgeFiles.value = []
  } finally {
    fileLoading.value = false
  }
}

onMounted(() => {
  fetchFiles()
  // 启动时检查是否有正在运行的向量化任务
  checkRunningTask()
})

onBeforeUnmount(() => {
  stopPolling()
})

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

// 检查是否有正在运行的向量化任务（页面刷新后恢复轮询）
async function checkRunningTask() {
  try {
    const res = await getVectorizeStatus()
    const result = (res as any).data || res
    if (result && result.status === 'RUNNING') {
      vectorizing.value = true
      startPolling()
    }
  } catch {
    // 忽略
  }
}

// 轮询向量化进度
function startPolling() {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getVectorizeStatus()
      const result = (res as any).data || res
      if (!result) return

      const progress = result.progress || {}
      progressMessage.value = result.message || '处理中...'
      // 计算整体进度：结合文件进度和当前文件的批次进度
      const cf = progress.currentFile || 0
      const tf = progress.totalFiles || 1
      const cb = progress.currentBatch || 0
      const tb = progress.totalBatches || 0
      // 整体进度 = 已完成文件 / 总文件 + 当前文件内的批次进度 / 总文件
      const fileProgress = tf > 0 ? (cf - 1 + (tb > 0 ? cb / tb : 0)) / tf : 0
      progressPercent.value = Math.min(100, Math.round(fileProgress * 100))

      if (result.status === 'SUCCESS') {
        progressPercent.value = 100
        progressMessage.value = result.message || '全量向量化完成'
        stopPolling()
        vectorizing.value = false
        lastVectorizeTime.value = new Date().toLocaleString()
        if (progress.totalChunks > 0) {
          totalChunks.value = progress.totalChunks
        }
        ElMessage.success(result.message || '全量向量化完成')
        await fetchFiles()
        vectorizedCount.value = knowledgeFiles.value.filter((f: any) => f.vectorized).length
      } else if (result.status === 'FAILED') {
        stopPolling()
        vectorizing.value = false
        ElMessage.error(result.message || result.error || '向量化失败')
      }
    } catch {
      // 轮询出错忽略，继续下一次
    }
  }, 2000)
}

async function handleFullVectorize() {
  if (vectorizing.value) {
    ElMessage.warning('向量化任务正在运行中，请等待完成')
    return
  }
  try {
    vectorizing.value = true
    progressPercent.value = 0
    progressMessage.value = '启动全量向量化...'
    const res = await fullVectorize()
    const result = (res as any).data || res
    if (result && result.status === 'RUNNING') {
      // 异步任务已启动，开始轮询
      ElMessage.success('全量向量化已启动，请等待完成')
      startPolling()
    } else if (result && result.success) {
      // 同步返回结果（如目录为空等）
      vectorizing.value = false
      ElMessage.success(result.message || '完成')
      await fetchFiles()
    } else {
      vectorizing.value = false
      ElMessage.error(result?.message || '启动失败')
    }
  } catch {
    vectorizing.value = false
  }
}

async function handleUpload(options: any) {
  await uploadFile(options.file, 'knowledge')
}

async function submitUpload() {
  if (!uploadRef.value) return
  try {
    uploading.value = true
    uploadRef.value.submit()
    ElMessage.success('文件上传成功，请执行全量向量化')
    uploadVisible.value = false
    await fetchFiles()
  } finally {
    uploading.value = false
  }
}

function previewFile(file: KnowledgeFile) {
  previewContent.value = `[${file.name}] 文件预览\n\n大小: ${file.size}\n分类: ${file.category || '未分类'}\n\n（完整内容预览请使用文件管理功能）`
  previewVisible.value = true
}

async function deleteFile(idx: number) {
  knowledgeFiles.value.splice(idx, 1)
  ElMessage.success('已从列表中移除（如需要请从文件系统中删除）')
}
</script>

<style scoped lang="scss">
.header-actions {
  display: flex;
  gap: 12px;
}

.card-header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title-text {
  font-size: 16px;
  font-weight: 600;
}

.card-hint {
  font-size: 12px;
  color: #909399;
}

.knowledge-list {
  min-height: 120px;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #909399;

  p {
    margin-top: 12px;
    font-size: 14px;
  }
}

.knowledge-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  .file-info {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .file-name {
    font-size: 14px;
    color: #303133;
  }

  .file-size {
    font-size: 12px;
    color: #909399;
  }

  .file-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.stat-mini-card {
  border-radius: 12px;
}

.stat-mini {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-mini-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-mini-num {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-mini-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.upload-text {
  font-size: 14px;
  color: #606266;
  margin-top: 8px;

  em {
    color: var(--primary-color);
    font-style: normal;
  }
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.preview-content {
  max-height: 400px;
  overflow-y: auto;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;

  pre {
    white-space: pre-wrap;
    word-wrap: break-word;
    font-size: 13px;
    line-height: 1.6;
    color: #303133;
    font-family: 'Consolas', 'Monaco', monospace;
  }
}
</style>