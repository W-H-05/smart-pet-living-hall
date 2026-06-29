import request from '../request'

export function fullVectorize() {
  return request.post('/admin/knowledge-base/full-vectorize', null, { timeout: 60000 })
}
export function getVectorizeStatus() {
  return request.get('/admin/knowledge-base/vectorize-status')
}
export function incrementalVectorize(filePath: string) {
  return request.post('/admin/knowledge-base/incremental-vectorize', null, { params: { filePath } })
}
export function listKnowledgeFiles() {
  return request.get('/admin/knowledge-base/files')
}
export function uploadFile(file: File, category: string = 'common') {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('category', category)
  return request.post('/admin/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}