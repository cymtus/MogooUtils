<template>
  <div class="import-view">
    <!-- 顶部状态卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon blue"><el-icon><Upload /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">累计导入次数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon green"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.success }}</div>
          <div class="stat-label">成功导入</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon orange"><el-icon><Warning /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.partial }}</div>
          <div class="stat-label">部分成功</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon red"><el-icon><CircleClose /></el-icon></div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.failed }}</div>
          <div class="stat-label">导入失败</div>
        </div>
      </div>
    </div>

    <!-- 上传区域 -->
    <div class="upload-card">
      <div class="upload-header">
        <h3>上传 Excel 文件</h3>
        <span class="upload-hint">支持 .xlsx / .xls，单文件最大 10MB</span>
      </div>

      <el-upload
        class="upload-dragger"
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :show-file-list="false"
        accept=".xlsx,.xls"
      >
        <div class="upload-inner" :class="{ 'has-file': selectedFile }">
          <template v-if="!selectedFile">
            <div class="upload-icon-wrap">
              <el-icon class="upload-big-icon"><Upload /></el-icon>
            </div>
            <p class="upload-text">将 Excel 文件拖拽至此处</p>
            <p class="upload-subtext">或 <em>点击选择文件</em></p>
          </template>
          <template v-else>
            <div class="file-preview">
              <div class="file-icon">📊</div>
              <div class="file-info">
                <div class="file-name">{{ selectedFile.name }}</div>
                <div class="file-size">{{ formatSize(selectedFile.size) }}</div>
              </div>
              <el-button
                class="file-clear"
                type="danger"
                link
                @click.stop="clearFile"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
          </template>
        </div>
      </el-upload>

      <!-- 进度条 -->
      <div v-if="uploading" class="progress-wrap">
        <div class="progress-info">
          <span>正在上传...</span>
          <span>{{ progress }}%</span>
        </div>
        <el-progress :percentage="progress" :show-text="false" status="striped" striped-flow :duration="10" />
      </div>

      <div class="upload-actions">
        <el-button
          type="primary"
          size="large"
          :loading="uploading"
          :disabled="!selectedFile"
          class="btn-upload"
          @click="handleUpload"
        >
          <el-icon v-if="!uploading"><Upload /></el-icon>
          {{ uploading ? '导入中...' : '开始导入' }}
        </el-button>
      </div>
    </div>

    <!-- 结果弹窗 -->
    <el-dialog
      v-model="resultVisible"
      :title="resultTitle"
      width="560px"
      :close-on-click-modal="false"
      class="result-dialog"
    >
      <div v-if="importResult" class="result-content">
        <div class="result-header" :class="resultStatusClass">
          <el-icon class="result-icon"><component :is="resultIcon" /></el-icon>
          <div>
            <div class="result-status-text">{{ resultStatusText }}</div>
            <div class="result-filename">{{ importResult.fileName }}</div>
          </div>
        </div>

        <div class="result-stats">
          <div class="result-stat-item">
            <div class="result-stat-value">{{ importResult.totalRows }}</div>
            <div class="result-stat-label">解析总行数</div>
          </div>
          <div class="result-stat-item green">
            <div class="result-stat-value">{{ importResult.inserted }}</div>
            <div class="result-stat-label">新增条数</div>
          </div>
          <div class="result-stat-item blue">
            <div class="result-stat-value">{{ importResult.updated }}</div>
            <div class="result-stat-label">更新条数</div>
          </div>
          <div class="result-stat-item" :class="importResult.failed > 0 ? 'red' : ''">
            <div class="result-stat-value">{{ importResult.failed }}</div>
            <div class="result-stat-label">失败条数</div>
          </div>
        </div>

        <div v-if="importResult.errors && importResult.errors.length > 0" class="errors-section">
          <el-collapse>
            <el-collapse-item :title="`查看错误详情（${importResult.errors.length} 条）`" name="errors">
              <div class="error-list">
                <div
                  v-for="err in importResult.errors"
                  :key="err.row"
                  class="error-item"
                >
                  <el-tag type="danger" size="small">第 {{ err.row }} 行</el-tag>
                  <span class="error-msg">{{ err.message }}</span>
                </div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>

      <template #footer>
        <el-button type="primary" @click="resultVisible = false">确认</el-button>
        <el-button @click="goToDetails">查看明细</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { uploadExcel } from '@/api/index.js'

const router = useRouter()

const stats = ref({ total: 0, success: 0, partial: 0, failed: 0 })
const selectedFile = ref(null)
const uploading = ref(false)
const progress = ref(0)
const resultVisible = ref(false)
const importResult = ref(null)

const handleFileChange = (file) => {
  selectedFile.value = file.raw
}

const clearFile = () => { selectedFile.value = null }

const formatSize = (bytes) => {
  if (!bytes) return ''
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / 1024 / 1024).toFixed(2) + ' MB'
}

const handleUpload = async () => {
  if (!selectedFile.value) return
  uploading.value = true
  progress.value = 0

  try {
    const res = await uploadExcel(selectedFile.value, (p) => { progress.value = p })
    if (res.success) {
      importResult.value = res.data
      resultVisible.value = true
      stats.value.total++
      if (res.data.status === 'SUCCESS') stats.value.success++
      else if (res.data.status === 'PARTIAL') stats.value.partial++
      else stats.value.failed++
      selectedFile.value = null
    }
  } catch (e) {
    stats.value.total++
    stats.value.failed++
  } finally {
    uploading.value = false
    progress.value = 0
  }
}

const resultTitle = computed(() => '导入结果')
const resultStatusClass = computed(() => {
  if (!importResult.value) return ''
  const s = importResult.value.status
  return s === 'SUCCESS' ? 'success' : s === 'PARTIAL' ? 'warning' : 'danger'
})
const resultStatusText = computed(() => {
  if (!importResult.value) return ''
  const s = importResult.value.status
  return s === 'SUCCESS' ? '导入成功' : s === 'PARTIAL' ? '部分成功' : '导入失败'
})
const resultIcon = computed(() => {
  if (!importResult.value) return 'CircleCheck'
  const s = importResult.value.status
  return s === 'SUCCESS' ? 'CircleCheck' : s === 'PARTIAL' ? 'WarningFilled' : 'CircleClose'
})

const goToDetails = () => {
  resultVisible.value = false
  router.push('/details')
}
</script>

<style scoped>
.import-view { display: flex; flex-direction: column; gap: 24px; }

/* 统计卡片 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  transition: transform .2s, box-shadow .2s;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }

.stat-icon {
  width: 48px; height: 48px;
  border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  font-size: 22px; flex-shrink: 0;
}
.stat-icon.blue   { background: #eff6ff; color: #3b82f6; }
.stat-icon.green  { background: #f0fdf4; color: #22c55e; }
.stat-icon.orange { background: #fffbeb; color: #f59e0b; }
.stat-icon.red    { background: #fef2f2; color: #ef4444; }

.stat-value { font-size: 28px; font-weight: 700; color: var(--text-primary); line-height: 1; }
.stat-label { font-size: 13px; color: var(--text-secondary); margin-top: 4px; }

/* 上传卡片 */
.upload-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 28px 32px;
  box-shadow: var(--shadow-sm);
}

.upload-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.upload-header h3 { font-size: 16px; font-weight: 600; }
.upload-hint { font-size: 13px; color: var(--text-secondary); }

/* 覆盖 Element Plus 拖拽区域 */
:deep(.el-upload) { width: 100%; }
:deep(.el-upload-dragger) {
  width: 100%;
  height: auto;
  padding: 0;
  border: 2px dashed var(--border);
  border-radius: var(--radius);
  background: #fafcff;
  transition: all .25s;
}
:deep(.el-upload-dragger:hover),
:deep(.el-upload-dragger.is-dragover) {
  border-color: var(--primary);
  background: var(--primary-light);
}

.upload-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 24px;
  min-height: 200px;
  cursor: pointer;
}

.upload-icon-wrap {
  width: 72px; height: 72px;
  border-radius: 20px;
  background: var(--primary-light);
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 16px;
}
.upload-big-icon { font-size: 36px; color: var(--primary); }

.upload-text { font-size: 16px; font-weight: 600; color: var(--text-primary); margin-bottom: 6px; }
.upload-subtext { font-size: 14px; color: var(--text-secondary); }
.upload-subtext em { color: var(--primary); font-style: normal; text-decoration: underline; }

/* 已选文件预览 */
.file-preview {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: var(--radius);
  padding: 16px 20px;
  width: 100%;
  max-width: 480px;
}
.file-icon { font-size: 40px; }
.file-name { font-size: 15px; font-weight: 600; color: var(--text-primary); }
.file-size { font-size: 13px; color: var(--text-secondary); margin-top: 3px; }
.file-clear { margin-left: auto; }

/* 进度条 */
.progress-wrap { margin-top: 16px; }
.progress-info {
  display: flex; justify-content: space-between;
  font-size: 13px; color: var(--text-secondary);
  margin-bottom: 6px;
}

.upload-actions { display: flex; justify-content: center; margin-top: 24px; }
.btn-upload { min-width: 160px; height: 44px; font-size: 15px; font-weight: 600; border-radius: 10px; }

/* 结果弹窗 */
.result-content { display: flex; flex-direction: column; gap: 20px; }

.result-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  border-radius: var(--radius);
}
.result-header.success { background: #f0fdf4; border: 1px solid #bbf7d0; }
.result-header.warning { background: #fffbeb; border: 1px solid #fde68a; }
.result-header.danger  { background: #fef2f2; border: 1px solid #fecaca; }

.result-icon { font-size: 32px; }
.result-header.success .result-icon { color: #22c55e; }
.result-header.warning .result-icon { color: #f59e0b; }
.result-header.danger  .result-icon { color: #ef4444; }

.result-status-text { font-size: 16px; font-weight: 700; }
.result-filename    { font-size: 13px; color: var(--text-secondary); margin-top: 2px; }

.result-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.result-stat-item {
  text-align: center;
  padding: 14px 8px;
  border-radius: var(--radius-sm);
  background: #f8fafc;
  border: 1px solid var(--border);
}
.result-stat-item.green { background: #f0fdf4; border-color: #bbf7d0; }
.result-stat-item.blue  { background: #eff6ff; border-color: #bfdbfe; }
.result-stat-item.red   { background: #fef2f2; border-color: #fecaca; }

.result-stat-value { font-size: 24px; font-weight: 700; }
.result-stat-label { font-size: 12px; color: var(--text-secondary); margin-top: 4px; }

.error-list { display: flex; flex-direction: column; gap: 8px; max-height: 200px; overflow-y: auto; padding: 4px; }
.error-item { display: flex; align-items: center; gap: 10px; }
.error-msg  { font-size: 13px; color: var(--text-secondary); }
</style>