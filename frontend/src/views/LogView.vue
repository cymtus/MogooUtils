<template>
  <div class="log-view">
    <!-- 筛选栏 -->
    <div class="filter-card">
      <div class="filter-row">
        <div class="filter-item">
          <label>变更时间</label>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </div>
        <div class="filter-item">
          <label>食堂名称</label>
          <el-input
            v-model="filters.canteenName"
            placeholder="模糊搜索"
            clearable
            style="width: 140px"
          />
        </div>
        <div class="filter-item">
          <label>商品名称</label>
          <el-input
            v-model="filters.productName"
            placeholder="模糊搜索"
            clearable
            style="width: 140px"
          />
        </div>
        <div class="filter-actions">
          <el-button type="primary" :loading="loading" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <div class="table-header">
        <div class="table-title">
          <span>数量变更日志</span>
          <el-tag type="info" size="small" round>共 {{ total }} 条</el-tag>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        border
        size="small"
        style="width: 100%"
        :header-cell-style="{ fontWeight: '600', fontSize: '12px' }"
        empty-text="暂无数据，请调整筛选条件"
      >
        <el-table-column type="index" label="#" width="50" fixed="left" align="center" />
        <el-table-column prop="changeTime" label="变更时间" width="165" align="center">
          <template #default="{ row }">
            <span class="time-cell">{{ formatDateTime(row.changeTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryDate" label="送货日期" width="105" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small" effect="plain">{{ row.deliveryDate }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="canteenName"  label="食堂名称"  width="115" show-overflow-tooltip />
        <el-table-column prop="productName"  label="商品名称"  width="140" show-overflow-tooltip />
        <el-table-column prop="productSpec"  label="规格"      width="110" show-overflow-tooltip />
        <el-table-column prop="oldQuantity"      label="原数量"     width="90"  align="right">
          <template #default="{ row }">
            <span class="num-cell">{{ row.oldQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="incomingQuantity" label="本次导入量"  width="95"  align="right">
          <template #default="{ row }">
            <span class="num-incoming">+{{ row.incomingQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="newQuantity"      label="变更后数量"  width="100" align="right">
          <template #default="{ row }">
            <span class="num-new">{{ row.newQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="importFileName" label="来源文件" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="filename-cell">
              <el-icon style="margin-right:4px;vertical-align:-2px;"><Document /></el-icon>
              {{ row.importFileName }}
            </span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="handleQuery"
          @size-change="handleQuery"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { getChangeLogs } from '@/api/index.js'

const today        = new Date().toISOString().slice(0, 10)
const sevenDaysAgo = new Date(Date.now() - 6 * 86400000).toISOString().slice(0, 10)

const dateRange = ref([sevenDaysAgo, today])
const filters   = reactive({ canteenName: '', productName: '' })

const loading     = ref(false)
const tableData   = ref([])
const total       = ref(0)
const currentPage = ref(1)
const pageSize    = ref(20)

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getChangeLogs({
      page:        currentPage.value,
      size:        pageSize.value,
      startDate:   dateRange.value?.[0],
      endDate:     dateRange.value?.[1],
      canteenName: filters.canteenName || undefined,
      productName: filters.productName || undefined
    })
    if (res.success) {
      tableData.value = res.data.records
      total.value     = Number(res.data.total)
    }
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  dateRange.value      = [sevenDaysAgo, today]
  filters.canteenName  = ''
  filters.productName  = ''
  currentPage.value    = 1
  handleQuery()
}

const formatDateTime = (val) => {
  if (!val) return ''
  const d = new Date(val)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

onMounted(handleQuery)
</script>

<style scoped>
.log-view { display: flex; flex-direction: column; gap: 20px; }

/* 筛选栏 */
.filter-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 20px 24px;
  box-shadow: var(--shadow-sm);
}
.filter-row {
  display: flex;
  align-items: flex-end;
  flex-wrap: wrap;
  gap: 16px;
}
.filter-item { display: flex; flex-direction: column; gap: 6px; }
.filter-item label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: .3px;
}
.filter-actions { display: flex; gap: 8px; margin-left: auto; flex-wrap: wrap; }

/* 表格卡片 */
.table-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 0;
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}
.table-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.table-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
}

/* 单元格样式 */
.time-cell     { font-size: 12px; color: var(--text-secondary); font-variant-numeric: tabular-nums; }
.num-cell      { font-variant-numeric: tabular-nums; color: #64748b; }
.num-incoming  { font-variant-numeric: tabular-nums; color: #059669; font-weight: 600; }
.num-new       { font-variant-numeric: tabular-nums; color: #7c3aed; font-weight: 700; }
.filename-cell { font-size: 12px; color: #475569; display: flex; align-items: center; }

.pagination-wrap {
  padding: 14px 20px;
  border-top: 1px solid var(--border);
  display: flex;
  justify-content: flex-end;
}
</style>