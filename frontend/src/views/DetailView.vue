<template>
  <div class="detail-view">
    <!-- 筛选栏 -->
    <div class="filter-card">
      <div class="filter-row">
        <div class="filter-item">
          <label>送货日期</label>
          <el-date-picker
            v-model="filters.deliveryDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            clearable
            style="width: 160px"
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
        <div class="filter-item">
          <label>渠道</label>
          <el-input
            v-model="filters.channel"
            placeholder="模糊搜索"
            clearable
            style="width: 120px"
          />
        </div>
        <div class="filter-actions">
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出 Excel
          </el-button>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-card">
      <div class="table-header">
        <div class="table-title">
          <span>送货明细</span>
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
        <el-table-column prop="canteenName"    label="食堂名称"       width="110" fixed="left" show-overflow-tooltip />
        <el-table-column prop="channel"        label="渠道"           width="90"  show-overflow-tooltip />
        <el-table-column prop="productCategory"label="商品分类"       width="90"  show-overflow-tooltip />
        <el-table-column prop="productName"    label="商品名称"       width="130" show-overflow-tooltip />
        <el-table-column prop="productSpec"    label="商品规格"       width="110" show-overflow-tooltip />
        <el-table-column prop="productUnit"    label="单位"           width="65"  align="center" />
        <el-table-column prop="deliveryQuantity" label="送货数量"     width="85"  align="right">
          <template #default="{ row }">
            <span class="num-cell">{{ row.deliveryQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="basePrice"      label="基准价"         width="85"  align="right">
          <template #default="{ row }">
            <span class="num-cell">{{ row.basePrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="discountedPrice" label="折扣后单价"    width="90"  align="right">
          <template #default="{ row }">
            <span class="num-cell">{{ row.discountedPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="preSettlementAmount" label="预结算金额" width="100" align="right">
          <template #default="{ row }">
            <span class="money-cell">{{ row.preSettlementAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="discountedPreSettlement" label="折后金额" width="90" align="right">
          <template #default="{ row }">
            <span class="money-cell highlight">{{ row.discountedPreSettlement }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="useDate"        label="使用日期"       width="100" align="center" />
        <el-table-column prop="deliveryDate"   label="送货日期"       width="100" align="center">
          <template #default="{ row }">
            <el-tag type="primary" size="small" effect="plain">{{ row.deliveryDate }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="returnInfo"     label="退货情况"       width="90"  show-overflow-tooltip />
        <el-table-column prop="remark"         label="备注"           min-width="100" show-overflow-tooltip />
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
import { ElMessage } from 'element-plus'
import { getDetails, exportDetails } from '@/api/index.js'

const today = new Date().toISOString().slice(0, 10)

const filters = reactive({
  deliveryDate: today,
  canteenName: '',
  productName: '',
  channel: ''
})

const loading    = ref(false)
const tableData  = ref([])
const total      = ref(0)
const currentPage = ref(1)
const pageSize    = ref(20)

const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getDetails({
      page: currentPage.value,
      size: pageSize.value,
      ...buildParams()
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
  filters.deliveryDate = today
  filters.canteenName  = ''
  filters.productName  = ''
  filters.channel      = ''
  currentPage.value    = 1
  handleQuery()
}

const handleExport = () => {
  exportDetails(buildParams())
  ElMessage.success('正在生成导出文件...')
}

const buildParams = () => {
  const p = {}
  if (filters.deliveryDate) p.deliveryDate = filters.deliveryDate
  if (filters.canteenName)  p.canteenName  = filters.canteenName
  if (filters.productName)  p.productName  = filters.productName
  if (filters.channel)      p.channel      = filters.channel
  return p
}

onMounted(handleQuery)
</script>

<style scoped>
.detail-view { display: flex; flex-direction: column; gap: 20px; }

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

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.filter-item label {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: .3px;
}

.filter-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
  flex-wrap: wrap;
}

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

.num-cell   { font-variant-numeric: tabular-nums; color: #1e293b; }
.money-cell { font-variant-numeric: tabular-nums; color: #059669; font-weight: 600; }
.money-cell.highlight { color: #7c3aed; }

.pagination-wrap {
  padding: 14px 20px;
  border-top: 1px solid var(--border);
  display: flex;
  justify-content: flex-end;
}
</style>