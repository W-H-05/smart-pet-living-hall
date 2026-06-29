import request from '../request'

/** 非流式对话 */
export function adminChat(data: { question: string; sessionId?: string }) {
  return request.post('/admin/ai/chat', data)
}

/** 流式对话 - 返回SSE stream URL和请求体 */
export function getAdminChatStreamConfig(data: { question: string; sessionId?: string }) {
  return {
    url: `${import.meta.env.VITE_API_BASE_URL || ''}/api/admin/ai/chat/stream`,
    options: {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${localStorage.getItem('token') || ''}`
      },
      body: JSON.stringify(data)
    }
  }
}