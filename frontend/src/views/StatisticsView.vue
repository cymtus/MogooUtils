<template>
  <div class="statistics-view">
    <!-- 筛选栏 -->
    <div class="filter-card">
      <div class="filter-row">
        <div class="filter-item">
          <label>日期范围</label>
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
          <label>商品名称</label>
          <el-input
            v-model="productName"
            placeholder="可选，模糊搜索"
            clearable
            style="width: 160px"
          />
        </div>
        <div class="filter-actions">
          <el-button type="primary" :loading="loading" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" :disabled="!tableData.length" @click="handleExport">
            <el-icon><Download /></el-icon>导出 Excel
          </el-button>
        </div>
      </div>
    </div>

    <!-- ECharts 图表 -->
    <div v-if="chartData.length" class="chart-card">
      <div class="chart-header">
        <h3>商品送货量 TOP 10</h3>
        <span class="chart-sub">按总送货量降序排列</span>
      </div>
      <div ref="chartRef" class="chart-container" />
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <div class="table-header">
        <div class="table-title">
          <span>每日商品汇总</span>
          <el-tag type="info" size="small" round>共 {{ tableData.length }} 条</el-tag>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="pagedData"
        stripe
        border
        size="default"
        style="width: 100%"
        empty-text="请选择日期范围后查询"
      >
        <!-- 可展开行 -->
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-content">
            <el-table
              :data="row.canteenBreakdown"
              size="small"
              border
              style="width: 80%; margin: 10px 20px;"
            >
              <el-table-column label="商品名称" width="200" show-overflow-tooltip>
                <template #default>
                  <span>{{ row.productName }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="quantity" label="送货数量" width="150" align="right">
                <template #default="{ row: innerRow }">
                  <span class="inner-quantity-cell">{{ innerRow.quantity }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="canteenName" label="食堂名称" width="200" show-overflow-tooltip />
            </el-table>
            </div>
          </template>
        </el-table-column>

        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column prop="deliveryDate" label="送货日期" width="130" align="center">
          <template #default="{ row }">
            <el-tag type="primary" effect="plain" size="small">{{ row.deliveryDate }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="productUnit" label="单位" width="80" align="center" />
        <el-table-column prop="totalQuantity" label="总送货量" width="130" align="right">
          <template #default="{ row }">
            <span class="quantity-cell">{{ row.totalQuantity }}</span>
          </template>
        </el-table-column>
        <!-- <el-table-column prop="canteenCount" label="涉及食堂数" width="110" align="center">
          <template #default="{ row }">
            <el-badge :value="row.canteenCount" :max="99" type="primary">
              <span class="canteen-badge-placeholder" />
            </el-badge>
          </template>
        </el-table-column> -->
      </el-table>

      <div v-if="tableData.length > pageSize" class="pagination-wrap">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="tableData.length"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getDailySummaryDetail, exportSummary } from '@/api/index.js'

/* ── 筛选 ── */
const today = new Date().toISOString().slice(0, 10)
const tenDaysLater = new Date(Date.now() + 10 * 86400000).toISOString().slice(0, 10)
const dateRange  = ref([today, tenDaysLater])
const productName = ref('')

/* ── 数据 ── */
const loading   = ref(false)
const tableData = ref([])
const currentPage = ref(1)
const pageSize    = ref(20)

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return tableData.value.slice(start, start + pageSize.value)
})

/* ── 图表 ── */
const chartRef  = ref(null)
let chartInstance = null

const chartData = computed(() => {
  // 聚合 top10
  const map = {}
  tableData.value.forEach(r => {
    if (!map[r.productName]) map[r.productName] = 0
    map[r.productName] += Number(r.totalQuantity)
  })
  return Object.entries(map)
    .map(([name, qty]) => ({ name, qty }))
    .sort((a, b) => b.qty - a.qty)
    .slice(0, 10)
})

const renderChart = () => {
  if (!chartRef.value || !chartData.value.length) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  const names = chartData.value.map(d => d.name)
  const qtys  = chartData.value.map(d => d.qty)

  chartInstance.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLabel: { color: '#64748b', fontSize: 12 },
      splitLine: { lineStyle: { color: '#f1f5f9' } }
    },
    yAxis: {
      type: 'category',
      data: names.reverse(),
      axisLabel: { color: '#334155', fontSize: 12 }
    },
    series: [{
      name: '总送货量',
      type: 'bar',
      data: qtys.reverse(),
      barMaxWidth: 32,
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#818cf8' },
          { offset: 1, color: '#4f6ef7' }
        ])
      },
      label: {
        show: true,
        position: 'right',
        color: '#64748b',
        fontSize: 11
      }
    }]
  })
}

watch(chartData, async () => {
  await nextTick()
  renderChart()
})

const handleResize = () => { chartInstance?.resize() }

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})

/* ── 操作 ── */
const handleQuery = async () => {
  if (!dateRange.value || !dateRange.value[0]) {
    ElMessage.warning('请选择日期范围')
    return
  }
  loading.value = true
  try {
    const res = await getDailySummaryDetail({
      startDate: dateRange.value[0],
      endDate:   dateRange.value[1],
      productName: productName.value || undefined
    })
    if (res.success) {
      tableData.value = res.data
      currentPage.value = 1
    }
  } finally {
    loading.value = false
  }
}

const handleReset = () => {
  dateRange.value  = [today, tenDaysLater]
  productName.value = ''
  tableData.value  = []
}

const handleExport = () => {
  exportSummary({
    startDate: dateRange.value[0],
    endDate:   dateRange.value[1],
    productName: productName.value || undefined
  })
  ElMessage.success('正在生成导出文件...')
}
</script>

<style scoped>
.statistics-view { display: flex; flex-direction: column; gap: 20px; }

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
  font-size: 12px; font-weight: 600;
  color: var(--text-secondary); letter-spacing: .3px;
}
.filter-actions { display: flex; gap: 8px; margin-left: auto; flex-wrap: wrap; }

/* 图表 */
.chart-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 20px 24px;
  box-shadow: var(--shadow-sm);
}
.chart-header {
  display: flex; align-items: center; gap: 12px;
  margin-bottom: 16px;
}
.chart-header h3 { font-size: 15px; font-weight: 600; }
.chart-sub { font-size: 13px; color: var(--text-secondary); }

.chart-container { width: 100%; height: 320px; }

/* 表格 */
.table-card {
  background: var(--card-bg);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}
.table-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border);
}
.table-title {
  display: flex; align-items: center; gap: 10px;
  font-size: 15px; font-weight: 600;
}

.quantity-cell {
  font-variant-numeric: tabular-nums;
  font-weight: 700;
  color: #4f6ef7;
  font-size: 15px;
}

.canteen-badge-placeholder {
  display: inline-block; width: 16px; height: 16px;
}

.pagination-wrap {
  padding: 14px 20px;
  border-top: 1px solid var(--border);
  display: flex;
  justify-content: flex-end;
}

/* 展开行样式 */
.expand-content {
  background: #fafcff;
  padding: 10px 0;
}

.inner-quantity-cell {
  font-variant-numeric: tabular-nums;
  font-weight: 600;
  color: #059669;
}
</style>