import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// 响应拦截
http.interceptors.response.use(
  (res) => res.data,
  (err) => {
    const msg = err.response?.data?.message || err.message || '请求失败'
    ElMessage.error(msg)
    return Promise.reject(err)
  }
)

/* ─── 导入 ─────────────────────────────────── */
export const uploadExcel = (file, onProgress) => {
  const form = new FormData()
  form.append('file', file)
  return http.post('/import/excel', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
    onUploadProgress: (e) => {
      if (onProgress && e.total) onProgress(Math.round(e.loaded / e.total * 100))
    }
  })
}

/* ─── 明细查询 ───────────────────────────────── */
export const getDetails = (params) => http.get('/details', { params })

export const exportDetails = (params) => {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([k, v]) => { if (v != null && v !== '') query.append(k, v) })
  window.open(`/api/details/export?${query.toString()}`)
}

/* ─── 变更日志 ───────────────────────────────── */
export const getChangeLogs = (params) => http.get('/logs/change', { params })

/* ─── 统计查询 ───────────────────────────────── */
export const getDailySummary = (params) => http.get('/statistics/daily', { params })

export const getDailySummaryDetail = (params) => http.get('/statistics/daily-detail', { params })

export const exportSummary = (params) => {
  const query = new URLSearchParams()
  Object.entries(params).forEach(([k, v]) => { if (v != null && v !== '') query.append(k, v) })
  window.open(`/api/statistics/export?${query.toString()}`)
}

