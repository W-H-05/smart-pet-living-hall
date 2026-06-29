<template>
  <div class="ai-chat-container">
    <!-- 左侧对话区 -->
    <div class="chat-main">
      <div class="chat-header">
        <div class="header-left">
          <div class="header-icon">
            <el-icon :size="20"><ChatDotRound /></el-icon>
          </div>
          <div class="header-info">
            <h3>AI 管理助手</h3>
            <span>基于 qwen3.7-plus · 支持数据查询与可视化管理</span>
          </div>
        </div>
        <div class="header-actions">
          <el-tooltip content="停止生成" placement="bottom" v-if="loading">
            <el-button text type="danger" @click="stopGeneration">
              <el-icon><VideoPause /></el-icon>
            </el-button>
          </el-tooltip>
          <el-button text @click="clearChat" :disabled="messages.length === 0">
            <el-icon><Delete /></el-icon>
            清空对话
          </el-button>
        </div>
      </div>

      <div class="chat-body" ref="chatBodyRef">
        <!-- 欢迎界面 -->
        <div v-if="messages.length === 0" class="welcome-area">
          <div class="welcome-icon">
            <el-icon :size="48"><ChatDotRound /></el-icon>
          </div>
          <h2>你好，我是AI管理助手</h2>
          <p>我可以帮你查询数据、统计概览、管理后台各项功能</p>
          <div class="suggestions">
            <div
              v-for="q in suggestedQuestions"
              :key="q"
              class="suggestion-item"
              @click="sendMessage(q)"
            >
              <el-icon><Promotion /></el-icon>
              <span>{{ q }}</span>
            </div>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-else class="message-list">
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            :class="['message-item', msg.role === 'user' ? 'user-msg' : 'ai-msg']"
          >
            <div class="msg-avatar">
              <el-avatar v-if="msg.role === 'user'" :size="36" icon="UserFilled" />
              <div v-else class="ai-avatar">
                <el-icon :size="20"><ChatDotRound /></el-icon>
              </div>
            </div>
            <div class="msg-content">
              <div class="msg-name">{{ msg.role === 'user' ? '我' : 'AI助手' }}</div>
              <template v-if="msg.role === 'ai'">
                <template v-for="(seg, si) in parseContent(msg.content)" :key="si">
                  <!-- 文本段 -->
                  <div v-if="seg.type === 'text'" class="msg-text" v-html="renderMarkdown(seg.content)"></div>
                  <!-- 图表段 / 自动检测的JSON表格 -->
                  <div v-else-if="seg.type === 'chart' || seg.type === 'autoTable'" class="chart-block">
                    <!-- 统计卡片 -->
                    <div v-if="seg.chartType === 'stats'" class="stats-cards-wrap">
                      <div class="stats-cards-title">{{ seg.chartData?.title || '数据概览' }}</div>
                      <div class="stats-cards">
                        <div
                          v-for="(card, ci) in seg.chartData?.cards || []"
                          :key="ci"
                          class="stat-card"
                          :style="{ borderLeftColor: card.color || '#409EFF' }"
                        >
                          <div class="stat-card-icon" :style="{ background: (card.color || '#409EFF') + '18', color: card.color }">
                            <el-icon :size="18"><DataAnalysis /></el-icon>
                          </div>
                          <div class="stat-card-info">
                            <div class="stat-value" :style="{ color: card.color || '#409EFF' }">{{ card.value }}</div>
                            <div class="stat-label">{{ card.label }}</div>
                          </div>
                        </div>
                      </div>
                    </div>
                    <!-- 表格 -->
                    <div v-else-if="seg.chartType === 'table'" class="chart-table-wrap">
                      <div class="chart-block-title">
                        <span class="title-icon"></span>
                        {{ seg.chartData?.title || '数据列表' }}
                        <span class="title-count" v-if="seg.chartData?.rows">共 {{ seg.chartData.rows.length }} 条</span>
                      </div>
                      <div class="table-scroll">
                        <el-table
                          :data="(seg.chartData?.rows || []).map((r: any, ri: number) => ({ _ridx: ri, ...arrayToObj(seg.chartData?.columns || [], r) }))"
                          size="small"
                          border
                          stripe
                          max-height="320"
                          :style="{ minWidth: (seg.chartData?.columns || []).length * 100 + 'px' }"
                        >
                          <el-table-column
                            v-for="(col, ci) in seg.chartData?.columns || []"
                            :key="ci"
                            :prop="'col_' + ci"
                            :label="col"
                            :min-width="80"
                            show-overflow-tooltip
                          >
                            <template #default="{ row }">
                              {{ row['col_' + ci] }}
                            </template>
                          </el-table-column>
                        </el-table>
                      </div>
                    </div>
                    <!-- 饼图 -->
                    <div v-else-if="seg.chartType === 'pie'" class="chart-pie-wrap">
                      <div class="chart-block-title">
                        <span class="title-icon"></span>
                        {{ seg.chartData?.title || '分布图' }}
                      </div>
                      <div :ref="el => el && initChart(idx, si, el as any, 'pie', seg.chartData)" class="chart-canvas" style="width:100%;height:280px"></div>
                    </div>
                    <!-- 柱状图 -->
                    <div v-else-if="seg.chartType === 'bar'" class="chart-bar-wrap">
                      <div class="chart-block-title">
                        <span class="title-icon"></span>
                        {{ seg.chartData?.title || '统计图' }}
                      </div>
                      <div :ref="el => el && initChart(idx, si, el as any, 'bar', seg.chartData)" class="chart-canvas" style="width:100%;height:280px"></div>
                    </div>
                  </div>
                </template>
                <!-- 操作按钮：当回答包含操作类建议时显示 -->
                <div v-if="msg.content && hasActionableContent(idx)" class="msg-actions">
                  <el-button size="small" type="primary" plain @click="sendMessage('执行上述操作')">
                    <el-icon><Check /></el-icon> 确认执行
                  </el-button>
                  <el-button size="small" @click="sendMessage('取消操作')">
                    <el-icon><Close /></el-icon> 取消
                  </el-button>
                </div>
              </template>
              <div v-else class="msg-text" v-html="renderMarkdown(msg.content)"></div>
              <div class="msg-time">{{ msg.time }}</div>
            </div>
          </div>

          <!-- 加载中动画 -->
          <div v-if="loading && isThinking" class="message-item ai-msg">
            <div class="msg-avatar">
              <div class="ai-avatar">
                <el-icon :size="20"><ChatDotRound /></el-icon>
              </div>
            </div>
            <div class="msg-content">
              <div class="msg-name">AI助手</div>
              <div class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
          <!-- 流式输出中 -->
          <div v-else-if="loading && !isThinking && streamingMsgIdx >= 0" class="streaming-badge">
            <span class="streaming-dot"></span> AI正在回答中...
          </div>
        </div>
      </div>

      <div class="chat-footer">
        <!-- 错误提示 -->
        <div v-if="lastError" class="error-bar">
          <el-icon><WarningFilled /></el-icon>
          <span>{{ lastError }}</span>
          <el-button text size="small" type="primary" @click="retryLast">重试</el-button>
          <el-button text size="small" @click="lastError = ''">关闭</el-button>
        </div>
        <div class="input-area">
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="1"
            :autosize="{ minRows: 1, maxRows: 4 }"
            placeholder="输入你的问题，例如：查询所有宠物档案、统计今日数据..."
            @keydown.enter.exact="handleEnter"
            @keydown.enter.shift.exact="inputText += '\n'"
            :disabled="loading"
          />
          <el-button
            v-if="!loading"
            type="primary"
            :icon="Promotion"
            @click="sendMessage()"
            :disabled="!inputText.trim()"
          >
            发送
          </el-button>
          <el-button
            v-else
            type="danger"
            :icon="VideoPause"
            @click="stopGeneration"
          >
            停止
          </el-button>
        </div>
        <div class="input-hint">Enter 发送 · Shift+Enter 换行 · 点击停止按钮可中断当前回答</div>
      </div>
    </div>

    <!-- 右侧快捷面板 -->
    <div class="chat-sidebar">
      <div class="sidebar-card">
        <h4><el-icon><DataAnalysis /></el-icon> 快捷操作</h4>
        <div class="quick-actions">
          <el-button
            v-for="action in quickActions"
            :key="action.label"
            size="small"
            @click="sendMessage(action.query)"
            :disabled="loading"
          >
            {{ action.label }}
          </el-button>
        </div>
      </div>

      <div class="sidebar-card">
        <h4><el-icon><MagicStick /></el-icon> 能力示例</h4>
        <div class="capability-list">
          <div class="capability-item">
            <span class="cap-icon">📊</span>
            <div>
              <strong>数据概览</strong>
              <p>帮我统计一下后台数据概览</p>
            </div>
          </div>
          <div class="capability-item">
            <span class="cap-icon">🔍</span>
            <div>
              <strong>条件查询</strong>
              <p>查询所有金卡等级的会员</p>
            </div>
          </div>
          <div class="capability-item">
            <span class="cap-icon">✏️</span>
            <div>
              <strong>数据操作</strong>
              <p>把1号床位状态改为空闲</p>
            </div>
          </div>
          <div class="capability-item">
            <span class="cap-icon">📋</span>
            <div>
              <strong>订单追踪</strong>
              <p>查看最近待确认的服务订单</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, watch, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Promotion, Delete, DataAnalysis, VideoPause, Check, Close, WarningFilled, MagicStick } from '@element-plus/icons-vue'
import { getAdminChatStreamConfig } from '@/api/modules/aiChat'
import { marked } from 'marked'
import * as echarts from 'echarts'

interface Message {
  role: 'user' | 'ai'
  content: string
  time: string
}

const messages = ref<Message[]>(loadChatHistory())
const inputText = ref('')
const loading = ref(false)
const isThinking = ref(false)
const streamingMsgIdx = ref(-1)
const lastError = ref('')
const chatBodyRef = ref<HTMLElement>()
let abortController: AbortController | null = null

const CHAT_STORAGE_KEY = 'ai_chat_messages'

/** 从 sessionStorage 恢复对话历史 */
function loadChatHistory(): Message[] {
  try {
    const saved = sessionStorage.getItem(CHAT_STORAGE_KEY)
    return saved ? JSON.parse(saved) : []
  } catch {
    return []
  }
}

/** 保存对话历史到 sessionStorage */
function saveChatHistory() {
  try {
    sessionStorage.setItem(CHAT_STORAGE_KEY, JSON.stringify(messages.value))
  } catch { /* 忽略存储满或序列化失败 */ }
}

const suggestedQuestions = [
  '帮我统计下后台数据概览',
  '查询所有在店的宠物档案',
  '查看所有空闲的寄养床位',
  '查询所有上架的服务项目',
  '查看最近订单情况',
  '查询所有会员列表及其等级分布'
]

const quickActions = [
  { label: '数据概览', query: '帮我统计一下后台数据概览' },
  { label: '宠物列表', query: '查询所有在店的宠物档案' },
  { label: '空闲床位', query: '查看所有空闲的寄养床位' },
  { label: '服务项目', query: '查询所有上架的服务项目' },
  { label: '订单查询', query: '查看最近的订单情况' },
  { label: '会员列表', query: '查询所有会员列表及其等级分布' }
]

// ======================= Markdown 渲染 =======================

function renderMarkdown(text: string): string {
  if (!text) return ''
  try {
    return marked.parse(text) as string
  } catch {
    return text
  }
}

// ======================= 内容解析 =======================

interface ContentSegment {
  type: 'text' | 'chart' | 'autoTable'
  content: string
  chartType?: string
  chartData?: any
}

/** 从文本中提取完整JSON对象/数组（支持任意嵌套深度，括号计数法） */
function extractJsonBlocks(text: string): { json: string; start: number; end: number }[] {
  const results: { json: string; start: number; end: number }[] = []
  const openers = '{['
  const closers: Record<string, string> = { '{': '}', '[': ']' }

  for (let i = 0; i < text.length; i++) {
    if (openers.includes(text[i])) {
      const opener = text[i]
      const closer = closers[opener]
      let depth = 1
      let inString = false
      let escape = false
      const start = i

      for (i = i + 1; i < text.length && depth > 0; i++) {
        const ch = text[i]
        if (escape) {
          escape = false
          continue
        }
        if (ch === '\\') {
          escape = true
          continue
        }
        if (ch === '"') {
          inString = !inString
          continue
        }
        if (!inString) {
          if (ch === opener) depth++
          else if (ch === closer) depth--
        }
      }

      if (depth === 0) {
        const json = text.slice(start, i)
        results.push({ json, start, end: i })
      }
    }
  }
  return results
}

/** 尝试从文本中提取JSON对象/数组并转为autoTable */
function tryExtractJsonTable(text: string): ContentSegment[] {
  const results: ContentSegment[] = []
  const jsonBlocks = extractJsonBlocks(text)
  let lastIdx = 0

  for (const block of jsonBlocks) {
    const textBefore = text.slice(lastIdx, block.start).trim()
    if (textBefore) {
      results.push({ type: 'text', content: textBefore })
    }
    try {
      const parsed = JSON.parse(block.json)
      const tableData = jsonToTableData(parsed)
      if (tableData) {
        results.push({ type: 'autoTable', content: '', chartType: 'table', chartData: tableData })
      }
      // JSON解析成功但无法转为表格，跳过（不显示原始JSON）
    } catch {
      // JSON语法损坏，尝试修复后重试
      try {
        const repaired = tryRepairJson(block.json)
        const parsed = JSON.parse(repaired)
        const tableData = jsonToTableData(parsed)
        if (tableData) {
          results.push({ type: 'autoTable', content: '', chartType: 'table', chartData: tableData })
        }
      } catch {
        // 完全无法解析，静默跳过
      }
    }
    lastIdx = block.end
  }

  const textAfter = text.slice(lastIdx).trim()
  if (textAfter) {
    results.push({ type: 'text', content: textAfter })
  }

  return results.length > 0 ? results : [{ type: 'text', content: text }]
}

/** 将JSON数据转为表格数据 */
function jsonToTableData(json: any): any | null {
  if (!json || typeof json !== 'object') return null

  // 数组：[{...}, {...}] → 表格
  if (Array.isArray(json) && json.length > 0 && typeof json[0] === 'object' && !Array.isArray(json[0])) {
    const columns = Object.keys(json[0])
    const rows = json.map((item: any) => {
      const row: any[] = []
      columns.forEach(col => row.push(item[col] ?? ''))
      return row
    })
    return { title: '数据列表', columns, rows }
  }

  // 已有 columns+rows → 直接使用（校验列数匹配）
  if (json.columns && json.rows && Array.isArray(json.columns) && Array.isArray(json.rows)) {
    const colCount = json.columns.length
    // 确保每行的列数与表头一致
    json.rows = json.rows.map((row: any[]) => {
      if (Array.isArray(row) && row.length !== colCount) {
        // 列数不匹配时：截断或补齐
        const fixed = [...row]
        while (fixed.length < colCount) fixed.push('')
        return fixed.slice(0, colCount)
      }
      return row
    })
    return json
  }

  // 普通对象 → 转成字段|值表格
  if (!Array.isArray(json)) {
    const columns = ['字段', '值']
    const rows = Object.entries(json).map(([k, v]) => {
      const val = typeof v === 'object' ? JSON.stringify(v) : String(v ?? '')
      return [k, val]
    })
    return { title: '数据', columns, rows }
  }

  return null
}

/** 尝试修复模型输出的常见JSON格式错误 */
function tryRepairJson(jsonStr: string): string {
  let repaired = jsonStr

  // 1. 去除换行（JSON中换行合法，但模型可能输出多余换行断开了key-value）
  repaired = repaired.replace(/[\r\n]+/g, ' ')

  // 2. 去除首尾空白
  repaired = repaired.trim()

  // 3. 去除markdown代码块标记
  if (repaired.startsWith('```json')) repaired = repaired.substring(7)
  else if (repaired.startsWith('```')) repaired = repaired.substring(3)
  if (repaired.endsWith('```')) repaired = repaired.substring(0, repaired.length - 3)
  repaired = repaired.trim()

  // 4. "key""→"key":"（key后缺少冒号，紧跟下一个引号）
  repaired = repaired.replace(/"([a-zA-Z_]\w*)"\s*"/g, '"$1": "')

  // 5. "key"数字 → "key":数字（key后缺少冒号直接接数值）
  repaired = repaired.replace(/"([a-zA-Z_]\w*)"\s*(\d)/g, '"$1": $2')

  // 6. "key"[ → "key":[（key后缺少冒号直接接数组开始）
  repaired = repaired.replace(/"([a-zA-Z_]\w*)"\s*\[/g, '"$1": [')

  // 7. "key"{ → "key":{（key后缺少冒号直接接对象开始）
  repaired = repaired.replace(/"([a-zA-Z_]\w*)"\s*\{/g, '"$1": {')

  // 8. ]" → ], "（右方括号后缺少逗号紧跟引号开始的 key）
  repaired = repaired.replace(/\]\s+"/g, '], "')

  // 9. }" → }, "（右花括号后缺少逗号紧跟引号开始的 key）
  repaired = repaired.replace(/\}\s+"/g, '}, "')

  // 10. 数值" → 数值, "（数值后缺少逗号紧跟引号）
  repaired = repaired.replace(/(\d)\s+"/g, '$1, "')

  // 11. ],数字 → ],[数字 （数组元素之间缺少逗号）
  repaired = repaired.replace(/\](?!\s*,)\s*(\d)/g, '],$1')
  repaired = repaired.replace(/\](?!\s*,)\s*"/g, '],"')

  // 12. },数字 → },{数字 （对象之间缺少逗号）
  repaired = repaired.replace(/\}\s*\{/g, '},{')

  // 13. ][ → ],[ （数组之间缺少逗号）
  repaired = repaired.replace(/\]\s*\[/g, '],[')

  // 14. 缩进空白压缩：将多个连续空白压缩为单个（在关键修复之后做）
  // 注意：只压缩JSON结构空白，不破坏字符串值
  repaired = repaired.replace(/\s{2,}/g, ' ')

  // 15. 末尾多余的逗号（如 {"a":1,} → {"a":1}）
  repaired = repaired.replace(/,\s*\}/g, '}')
  repaired = repaired.replace(/,\s*\]/g, ']')

  // 16. 开头多余的逗号（如 {,"a":1} → {"a":1}）
  repaired = repaired.replace(/\{\s*,/g, '{')
  repaired = repaired.replace(/\[\s*,/g, '[')

  // 17. 修复单引号代替双引号（常见于模型输出）
  // 注意：只替换JSON结构中的单引号，避免替换字符串值中的单引号
  // 先尝试安全替换：将key和结构值中的单引号替换为双引号
  // 这里做保守处理：替换 'key': 模式
  repaired = repaired.replace(/'([a-zA-Z_]\w*)'/g, '"$1"')
  repaired = repaired.replace(/'([a-zA-Z_]\w*)'\s*:/g, '"$1":')

  // 18. 双逗号修复：,, → ,
  repaired = repaired.replace(/,\s*,/g, ',')

  return repaired
}

/** 解析AI回复内容，分离文本和图表数据 */
function parseContent(content: string): ContentSegment[] {
  const segments: ContentSegment[] = []
  // 匹配 <!--CHART type="xxx"-->...<!--/CHART-->
  // 兼容 --> 前有空格：<!--CHART type="table" -->
  const regex = /<!--CHART\s+type="(\w+)"\s*-->([\s\S]*?)<!--\/CHART-->/g
  let lastIdx = 0
  let match: RegExpExecArray | null

  while ((match = regex.exec(content)) !== null) {
    const textBefore = content.slice(lastIdx, match.index).trim()
    if (textBefore) {
      // 检查文本段中是否包含裸JSON，自动转为表格
      const jsonSegs = tryExtractJsonTable(textBefore)
      segments.push(...jsonSegs)
    }
    try {
      const chartType = match[1]
      const rawJson = match[2].trim()
      let chartData: any
      try {
        chartData = JSON.parse(rawJson)
      } catch {
        // 尝试修复常见JSON错误后重试
        const repaired = tryRepairJson(rawJson)
        try {
          chartData = JSON.parse(repaired)
        } catch {
          // 修复后仍失败，显示错误提示表格
          chartData = makeErrorTableData('数据表格解析失败，请重新查询')
        }
      }
      segments.push({ type: 'chart', content: '', chartType, chartData })
    } catch {
      // CHART块完全无法处理，显示错误提示
      segments.push({
        type: 'chart',
        content: '',
        chartType: 'table',
        chartData: makeErrorTableData('数据加载失败，请重试')
      })
    }
    lastIdx = match.index + match[0].length
  }

  const textAfter = content.slice(lastIdx).trim()
  if (textAfter) {
    // 同样检查尾部文本
    const jsonSegs = tryExtractJsonTable(textAfter)
    segments.push(...jsonSegs)
  }

  if (segments.length === 0) {
    // 整个内容都没有CHART标记，检查是否包含JSON
    const jsonSegs = tryExtractJsonTable(content)
    if (jsonSegs.some(s => s.type === 'autoTable')) {
      return jsonSegs
    }
    return [{ type: 'text', content }]
  }

  return segments
}

/**
 * 判断是否显示确认执行/取消按钮
 * 只在AI明确询问"是否确认执行"时显示
 * 纯查询/统计场景不显示按钮
 */
function hasActionableContent(msgIdx: number): boolean {
  const aiContent = messages.value[msgIdx]?.content || ''

  // 只有AI回复中明确询问确认时才显示按钮
  // 匹配：是否确认执行？、请确认是否...、确定要...吗？等
  return /是否确认|确认执行|请确认|确定要/.test(aiContent)
}

/** 将数组行转换为对象，方便 el-table 渲染 */
function arrayToObj(columns: string[], row: any[]): Record<string, any> {
  if (!columns || !row) return {}
  const obj: Record<string, any> = {}
  for (let i = 0; i < columns.length; i++) {
    obj['col_' + i] = row[i] ?? '-'
  }
  return obj
}

/** 生成错误提示表格数据 */
function makeErrorTableData(msg: string) {
  return {
    title: '数据提示',
    columns: ['提示'],
    rows: [[msg]]
  }
}

// ======================= 图表管理 =======================

const chartInstances = new Map<string, any>()

function initChart(msgIdx: number, segIdx: number, el: HTMLElement, chartType: string, chartData: any) {
  const key = `${msgIdx}-${segIdx}`
  if (chartInstances.has(key)) {
    chartInstances.get(key)?.dispose()
  }
  const chart = echarts.init(el)
  chartInstances.set(key, chart)

  if (chartType === 'pie') {
    const items = chartData?.items || []
    chart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c} ({d}%)'
      },
      legend: {
        bottom: 0,
        textStyle: { fontSize: 11, color: '#666' },
        itemWidth: 10,
        itemHeight: 10
      },
      color: items.map((it: any) => it.color || undefined),
      series: [{
        type: 'pie',
        radius: ['45%', '72%'],
        center: ['50%', '43%'],
        label: {
          formatter: '{b}\n{d}%',
          fontSize: 10,
          lineHeight: 14
        },
        emphasis: {
          label: { fontSize: 14, fontWeight: 'bold' },
          scaleSize: 8
        },
        data: items.map((item: any) => ({
          name: item[chartData?.nameKey || 'name'] || item.name,
          value: item[chartData?.valueKey || 'value'] || item.value,
          itemStyle: item.color ? { color: item.color } : undefined
        }))
      }]
    })
  } else if (chartType === 'bar') {
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: { left: '3%', right: '8%', bottom: '8%', top: '8%', containLabel: true },
      xAxis: {
        type: 'category',
        data: (chartData?.items || []).map((item: any) => item[chartData?.xKey || 'name'] || item.name),
        axisLabel: { fontSize: 10, rotate: 30, color: '#666' },
        axisTick: { alignWithLabel: true }
      },
      yAxis: {
        type: 'value',
        axisLabel: { fontSize: 10, color: '#666' },
        splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } }
      },
      series: [{
        type: 'bar',
        data: (chartData?.items || []).map((item: any, i: number) => ({
          value: item[chartData?.yKey || 'value'] || item.value,
          itemStyle: {
            color: item.color || '#409EFF',
            borderRadius: [4, 4, 0, 0]
          }
        })),
        barMaxWidth: 44,
        emphasis: {
          itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.15)' }
        }
      }]
    })
  }
}

function disposeAllCharts() {
  chartInstances.forEach(chart => chart.dispose())
  chartInstances.clear()
}

onBeforeUnmount(() => {
  disposeAllCharts()
})

// ======================= 滚动管理 =======================

function scrollToBottom(smooth = false) {
  nextTick(() => {
    if (chatBodyRef.value) {
      chatBodyRef.value.scrollTo({
        top: chatBodyRef.value.scrollHeight,
        behavior: smooth ? 'smooth' : 'auto'
      })
    }
  })
}

watch(
  () => messages.value.length,
  () => {
    scrollToBottom()
    saveChatHistory()
  }
)

// ======================= 消息管理 =======================

function addMessage(role: 'user' | 'ai', content: string) {
  const now = new Date()
  const time = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`
  messages.value.push({ role, content, time })
  scrollToBottom()
}

function updateLastAiMessage(content: string) {
  const lastMsg = messages.value[messages.value.length - 1]
  if (lastMsg && lastMsg.role === 'ai') {
    lastMsg.content = content
  }
}

// ======================= SSE 流式解析 =======================

/**
 * 解析 SSE 数据流
 * 处理 Spring WebFlux TEXT_EVENT_STREAM 格式：
 *   data: <chunk>\n\n
 *
 * 同时兼容原始文本流（无 data: 前缀）
 */
class SseParser {
  private buffer = ''
  private hasSeenDataPrefix = false

  /** 喂入原始字节，返回解析出的文本片段数组 */
  feed(chunk: string): string[] {
    this.buffer += chunk
    const results: string[] = []

    // 按行解析
    while (this.buffer.includes('\n')) {
      const idx = this.buffer.indexOf('\n')
      let line = this.buffer.slice(0, idx)
      this.buffer = this.buffer.slice(idx + 1)

      // 去掉行尾的 \r
      if (line.endsWith('\r')) {
        line = line.slice(0, -1)
      }

      // 空行 = SSE 事件结束，不影响内容
      if (line === '') continue

      // 处理 data: 前缀
      if (line.startsWith('data:')) {
        this.hasSeenDataPrefix = true
        const data = line.slice(5)
        const trimmedData = data.startsWith(' ') ? data.slice(1) : data
        // 跳过空 data 行（心跳/keep-alive），但保留[DONE]信号
        if (trimmedData === '') continue
        if (trimmedData === '[DONE]') {
          results.push('[DONE]')
          continue
        }
        // 跳过SSE注释行被包装为data内容的情况（如 data:: heartbeat 1）
        if (trimmedData.startsWith(':')) continue
        results.push(trimmedData)
      } else if (line.startsWith('event:') || line.startsWith('id:') || line.startsWith('retry:')) {
        // SSE 控制字段，忽略
        continue
      } else if (line.startsWith(':')) {
        // SSE 注释行，忽略
        continue
      } else {
        // 非 SSE 格式的行，可能是原始文本流
        if (!this.hasSeenDataPrefix) {
          results.push(line)
        }
        // 如果已经见过 data: 前缀，忽略非 data: 行（可能是格式错误）
      }
    }

    return results
  }

  /** 获取 buffer 中剩余的内容 */
  flush(): string {
    const remaining = this.buffer
    this.buffer = ''
    this.hasSeenDataPrefix = false
    return remaining
  }
}

// ======================= 消息发送 =======================

async function sendMessage(text?: string) {
  const question = (text || inputText.value).trim()
  if (!question || loading.value) return

  addMessage('user', question)
  inputText.value = ''
  lastError.value = ''
  loading.value = true
  isThinking.value = true
  streamingMsgIdx.value = -1

  scrollToBottom()

  let timeoutId: ReturnType<typeof setTimeout> | undefined
  let streamDone = false  // 收到[DONE]信号标记，提到try外便于catch访问
  try {
    const { url, options } = getAdminChatStreamConfig({ question, sessionId: 'admin-session' })

    // 创建新的 AbortController，并设置超时自动停止（180秒，匹配后端timeout）
    abortController = new AbortController()
    timeoutId = setTimeout(() => {
      if (abortController) {
        abortController.abort()
        console.log('AI流读取超时，自动停止')
      }
    }, 180000)

    const response = await fetch(url, {
      ...options,
      signal: abortController.signal
    })

    if (!response.ok) {
      const errText = await response.text()
      let errMsg = errText
      try {
        const errJson = JSON.parse(errText)
        errMsg = errJson.message || errJson.msg || errText
      } catch {}
      throw new Error(errMsg || `HTTP ${response.status}`)
    }

    const reader = response.body?.getReader()
    if (!reader) {
      throw new Error('浏览器不支持流式读取')
    }

    const decoder = new TextDecoder()
    const parser = new SseParser()
    let fullContent = ''
    let hasAiMsg = false
    let lastReadTime = Date.now()

    while (true) {
      const { done, value } = await reader.read()
      if (done || streamDone) break

      lastReadTime = Date.now()
      const chunk = decoder.decode(value, { stream: true })
      if (!chunk) continue

      // 使用 SSE 解析器处理
      const texts = parser.feed(chunk)

      for (const text of texts) {
        if (!text) continue
        // 收到[DONE]信号，AI回答完毕，主动中断连接并停止加载
        if (text === '[DONE]') {
          streamDone = true
          // 主动关闭连接，不再等待reader.read()返回done
          if (abortController) {
            abortController.abort()
            abortController = null
          }
          break
        }

        if (!hasAiMsg) {
          isThinking.value = false
          addMessage('ai', text)
          streamingMsgIdx.value = messages.value.length - 1
          fullContent = text
          hasAiMsg = true
        } else {
          fullContent += text
          updateLastAiMessage(fullContent)
        }
        scrollToBottom()
      }
    }

    // 处理 buffer 中剩余的数据
    const remaining = parser.flush()
    if (remaining && remaining !== '[DONE]') {
      if (!hasAiMsg) {
        isThinking.value = false
        addMessage('ai', remaining)
        fullContent = remaining
      } else {
        fullContent += remaining
        updateLastAiMessage(fullContent)
      }
    }

    // 检查是否有实际回复内容
    if (!fullContent.trim()) {
      const emptyMsg = '抱歉，我无法处理这个请求，请稍后重试或换个问题。'
      if (!hasAiMsg) {
        isThinking.value = false
        addMessage('ai', emptyMsg)
      } else {
        updateLastAiMessage(emptyMsg)
      }
    }
  } catch (e: any) {
    // 如果是正常收到[DONE]后的中断，不视为错误
    if (e?.name === 'AbortError' && streamDone) {
      // AI正常回答完毕，流式结束信号已收到，无需任何处理
    } else if (e?.name === 'AbortError') {
      // 用户主动停止，保留已有内容
      const lastMsg = messages.value[messages.value.length - 1]
      if (lastMsg && lastMsg.role === 'ai' && lastMsg.content) {
        lastMsg.content += '\n\n---\n*（已停止生成）*'
      } else {
        addMessage('ai', '已停止生成。')
      }
    } else {
      // 网络错误或其他异常
      const errMsg = e?.message || '请求失败'
      lastError.value = `请求异常: ${errMsg}`
      ElMessage.error(`AI服务异常: ${errMsg}`)

      // 如果已经有部分回复内容，追加错误提示；否则新建错误消息
      const lastMsg = messages.value[messages.value.length - 1]
      if (lastMsg && lastMsg.role === 'ai' && lastMsg.content) {
        lastMsg.content += `\n\n---\n⚠️ *回复中断: ${errMsg}*\n\n请点击下方「重试」或重新发送问题。`
      }
    }
  } finally {
    if (timeoutId) clearTimeout(timeoutId)
    loading.value = false
    isThinking.value = false
    streamingMsgIdx.value = -1
    abortController = null
    scrollToBottom()
  }
}

/** 停止当前生成 */
function stopGeneration() {
  if (abortController) {
    abortController.abort()
    abortController = null
  }
}

/** 重试最后一次发送 */
function retryLast() {
  lastError.value = ''
  // 找到最后一条用户消息
  const lastUserMsg = [...messages.value].reverse().find(m => m.role === 'user')
  if (lastUserMsg) {
    // 移除最后一条AI消息（如果有）
    const lastMsg = messages.value[messages.value.length - 1]
    if (lastMsg && lastMsg.role === 'ai') {
      messages.value.pop()
    }
    sendMessage(lastUserMsg.content)
  }
}

function handleEnter(e: KeyboardEvent) {
  if (!e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function clearChat() {
  disposeAllCharts()
  messages.value = []
  lastError.value = ''
  sessionStorage.removeItem(CHAT_STORAGE_KEY)
}
</script>

<style lang="scss" scoped>
// ======================= 布局 =======================

.ai-chat-container {
  display: flex;
  height: calc(100vh - 120px);
  gap: 16px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  min-width: 0;
}

// ======================= 头部 =======================

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #fafafa 0%, #f5f7fa 100%);
  flex-shrink: 0;

  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .header-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
  }

  .header-info {
    h3 {
      margin: 0;
      font-size: 15px;
      font-weight: 600;
      color: #303133;
    }
    span {
      font-size: 12px;
      color: #999;
    }
  }

  .header-actions {
    display: flex;
    gap: 4px;
  }
}

// ======================= 对话区域 =======================

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafbfc;

  &::-webkit-scrollbar { width: 5px; }
  &::-webkit-scrollbar-thumb {
    background: #d0d0d0;
    border-radius: 3px;
    &:hover { background: #b0b0b0; }
  }
}

// ======================= 欢迎区 =======================

.welcome-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 40px 20px;

  .welcome-icon {
    width: 80px;
    height: 80px;
    border-radius: 20px;
    background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #667eea;
    margin-bottom: 20px;
  }

  h2 {
    margin: 0 0 8px;
    font-size: 20px;
    color: #303133;
  }

  p {
    color: #999;
    margin: 0 0 28px;
    font-size: 14px;
  }
}

.suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
  max-width: 560px;
}

.suggestion-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 22px;
  background: #fff;
  color: #606266;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.25s ease;
  border: 1px solid #e8e8e8;
  box-shadow: 0 1px 2px rgba(0,0,0,0.03);

  &:hover {
    background: #ecf5ff;
    color: #409eff;
    border-color: #c6e2ff;
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(64, 158, 255, 0.12);
  }

  .el-icon { font-size: 14px; }
}

// ======================= 消息列表 =======================

.message-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
  max-width: 88%;

  &.user-msg {
    flex-direction: row-reverse;
    align-self: flex-end;

    .msg-content { align-items: flex-end; }

    .msg-text {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
      border-radius: 16px 4px 16px 16px;
    }
  }

  &.ai-msg {
    align-self: flex-start;

    .msg-text {
      background: #fff;
      border: 1px solid #f0f0f0;
      border-radius: 4px 16px 16px 16px;
      box-shadow: 0 1px 3px rgba(0,0,0,0.04);
    }
  }
}

.msg-avatar {
  flex-shrink: 0;
  padding-top: 2px;
}

.ai-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.msg-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.msg-name {
  font-size: 12px;
  color: #999;
  padding: 0 4px;
}

// ======================= 消息文本 =======================

.msg-text {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.75;
  color: #333;
  word-break: break-word;

  // Markdown 元素样式
  :deep(h1) { font-size: 1.25em; font-weight: 700; margin: 12px 0 8px; color: #303133; }
  :deep(h2) { font-size: 1.15em; font-weight: 600; margin: 10px 0 6px; color: #303133; }
  :deep(h3) { font-size: 1.05em; font-weight: 600; margin: 8px 0 4px; color: #444; }

  :deep(p) {
    margin: 0 0 8px;
    &:last-child { margin-bottom: 0; }
  }

  :deep(strong) {
    font-weight: 600;
    color: #303133;
  }

  :deep(a) {
    color: #409eff;
    text-decoration: none;
    &:hover { text-decoration: underline; }
  }

  :deep(blockquote) {
    margin: 8px 0;
    padding: 8px 14px;
    border-left: 3px solid #667eea;
    background: #f8f9fb;
    border-radius: 0 6px 6px 0;
    color: #666;
  }

  :deep(code) {
    background: rgba(0, 0, 0, 0.06);
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 13px;
    font-family: 'SF Mono', 'Menlo', 'Monaco', monospace;
    color: #e74c3c;
  }

  :deep(pre) {
    background: #1e1e1e;
    color: #d4d4d4;
    padding: 14px 18px;
    border-radius: 8px;
    overflow-x: auto;
    margin: 10px 0;
    line-height: 1.6;

    code {
      background: none;
      padding: 0;
      color: #d4d4d4;
      font-size: 13px;
    }
  }

  :deep(ul), :deep(ol) {
    padding-left: 22px;
    margin: 6px 0;

    li {
      margin-bottom: 4px;
      &::marker { color: #667eea; }
    }
  }

  // Markdown 表格
  :deep(table) {
    width: 100%;
    border-collapse: separate;
    border-spacing: 0;
    margin: 10px 0;
    font-size: 13px;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #e8e8e8;

    th {
      background: linear-gradient(180deg, #f8f9fb 0%, #f0f2f5 100%);
      font-weight: 600;
      color: #444;
      padding: 10px 14px;
      text-align: left;
      border-bottom: 2px solid #e0e0e0;
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.5px;
    }

    td {
      padding: 9px 14px;
      border-bottom: 1px solid #f0f0f0;
    }

    tr:last-child td { border-bottom: none; }
    tr:hover td { background: #f8f9fb; }
    tbody tr:nth-child(even) td { background: #fafafa; }
    tbody tr:nth-child(even):hover td { background: #f0f2f5; }
  }

  :deep(hr) {
    border: none;
    border-top: 1px solid #e8e8e8;
    margin: 14px 0;
  }
}

.msg-time {
  font-size: 11px;
  color: #ccc;
  padding: 0 4px;
  margin-top: 2px;
}

// ======================= 操作按钮 =======================

.msg-actions {
  display: flex;
  gap: 8px;
  padding: 6px 4px 0;

  .el-button {
    border-radius: 8px;
  }
}

// ======================= 加载动画 =======================

.typing-indicator {
  display: flex;
  gap: 5px;
  padding: 12px 16px;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  display: inline-flex;

  span {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #b0b0b0;
    animation: typingBounce 1.4s infinite ease-in-out both;

    &:nth-child(1) { animation-delay: -0.32s; }
    &:nth-child(2) { animation-delay: -0.16s; }
  }
}

@keyframes typingBounce {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.3;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.streaming-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #999;
  padding: 0 4px;

  .streaming-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #67C23A;
    animation: pulse 1.2s infinite;
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(1.3); }
}

// ======================= 底部输入 =======================

.chat-footer {
  border-top: 1px solid #f0f0f0;
  padding: 12px 20px 8px;
  background: #fafafa;
  flex-shrink: 0;
}

.error-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  margin-bottom: 8px;
  background: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 8px;
  font-size: 13px;
  color: #f56c6c;

  .el-icon { font-size: 16px; flex-shrink: 0; }
  span { flex: 1; }
}

.input-area {
  display: flex;
  gap: 10px;
  align-items: flex-end;

  :deep(.el-textarea__inner) {
    border-radius: 10px;
    resize: none;
    font-size: 14px;
    line-height: 1.5;
    padding: 10px 14px;
    background: #fff;
    border-color: #e0e0e0;
    transition: border-color 0.2s;

    &:focus {
      border-color: #667eea;
    }

    &:disabled {
      background: #f5f5f5;
      cursor: not-allowed;
    }
  }

  .el-button {
    border-radius: 10px;
    height: 40px;
    padding: 0 20px;
    flex-shrink: 0;

    &.el-button--primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border: none;
      box-shadow: 0 2px 8px rgba(102, 126, 234, 0.35);

      &:hover {
        box-shadow: 0 4px 16px rgba(102, 126, 234, 0.5);
        transform: translateY(-1px);
      }

      &:disabled {
        background: #c8c9cc;
        box-shadow: none;
        transform: none;
      }
    }
  }
}

.input-hint {
  font-size: 11px;
  color: #ccc;
  text-align: right;
  margin-top: 4px;
  padding-right: 4px;
}

// ======================= 侧边栏 =======================

.chat-sidebar {
  width: 260px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sidebar-card {
  background: #fff;
  border-radius: 12px;
  padding: 18px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);

  h4 {
    display: flex;
    align-items: center;
    gap: 6px;
    margin: 0 0 14px;
    font-size: 14px;
    color: #303133;

    .el-icon { color: #667eea; }
  }
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;

  .el-button {
    border-radius: 8px;
    font-size: 12px;
    justify-content: center;
    width: 100%;
    margin: 0 !important;
    padding: 8px 6px !important;
    height: 34px !important;
    line-height: 1;
    min-height: 34px;
    border-color: #e8e8e8;
    color: #555;
    transition: all 0.2s;

    &:hover {
      color: #409eff;
      border-color: #c6e2ff;
      background: #ecf5ff;
    }
  }
}

.capability-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.capability-item {
  display: flex;
  gap: 10px;
  padding: 10px;
  border-radius: 8px;
  background: #fafbfc;
  transition: background 0.2s;

  &:hover { background: #f0f4ff; }

  .cap-icon {
    font-size: 18px;
    flex-shrink: 0;
    line-height: 1.2;
  }

  strong {
    font-size: 12px;
    color: #444;
  }

  p {
    margin: 3px 0 0;
    font-size: 11px;
    color: #999;
    line-height: 1.4;
  }
}

// ======================= 图表块 =======================

.chart-block {
  margin: 12px 0;
}

.chart-block-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
  padding-left: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
  border-left: 3px solid #667eea;

  .title-count {
    font-size: 11px;
    font-weight: 400;
    color: #999;
    margin-left: 4px;
  }
}

// 统计卡片
.stats-cards-wrap {
  background: #fff;
  border-radius: 10px;
  padding: 16px 18px;
  border: 1px solid #f0f0f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.stats-cards-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 14px;
  padding-left: 10px;
  border-left: 3px solid #667eea;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.stat-card {
  background: #fff;
  border: 1px solid #eee;
  border-left: 3px solid;
  border-radius: 10px;
  padding: 14px 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  transition: all 0.25s ease;
  cursor: default;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0,0,0,0.08);
  }
}

.stat-card-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card-info {
  min-width: 0;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: -0.5px;
}

.stat-label {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

// 表格包装
.chart-table-wrap {
  background: #fff;
  border-radius: 10px;
  padding: 14px 16px;
  border: 1px solid #f0f0f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.table-scroll {
  overflow-x: auto;

  :deep(.el-table) {
    font-size: 12px;
    border-radius: 8px;

    th.el-table__cell {
      background: #f8f9fb;
      font-weight: 600;
      color: #555;
      font-size: 11px;
    }

    .el-table__body tr:hover > td {
      background: #f5f7fa !important;
    }

    .el-table__striped-row td {
      background: #fafafa;
    }
  }
}

// 图表画布
.chart-pie-wrap,
.chart-bar-wrap {
  background: #fff;
  border-radius: 10px;
  padding: 14px 16px;
  border: 1px solid #f0f0f0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.chart-canvas {
  margin-top: 4px;
}

// 响应式
@media (max-width: 1000px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .chat-sidebar { display: none; }
}
</style>