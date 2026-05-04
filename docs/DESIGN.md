# 食堂送货数据管理系统 — 设计文档

## 1. 技术选型

| 层次 | 技术 | 版本说明 |
|------|------|----------|
| 后端框架 | Spring Boot | 3.4.x（注：3.5.13 尚未发布，建议使用最新 3.4.1，兼容 JDK 21） |
| JDK | Java | 21 |
| ORM | MyBatis-Plus | 3.5.7+ |
| Excel 解析 | EasyExcel | 3.3.4+ |
| 数据库 | MySQL | 8.4 |
| 构建工具 | Maven | 3.9+ |
| 前端框架 | Vue | 3.x |
| UI 组件库 | Element Plus | 最新稳定版 |
| 前端构建 | Vite | |
| 图表 | ECharts (可选) | 统计看板可视化 |
| 接口风格 | RESTful API | |
| 前后端通信 | Axios | |

## 2. 架构设计

```
┌─────────────────────────────────────────────┐
│                  前端 (Vue 3)                │
│  ┌──────────┬──────────┬──────────┐         │
│  │ 导入页面 │ 明细查询 │ 统计看板 │         │
│  └────┬─────┴────┬─────┴────┬─────┘         │
│       │ HTTP/REST  API (Axios)              │
├───────┴──────────┴──────────┴───────────────┤
│              后端 (Spring Boot)              │
│  ┌──────────────────────────────────┐       │
│  │           Controller 层           │       │
│  ├────────────┬──────────┬──────────┤       │
│  │ ImportCtrl │DetailCtrl│ StatsCtrl│       │
│  └──────┬─────┴────┬─────┴────┬─────┘       │
│         │          │          │              │
│  ┌──────┴──────────┴──────────┴──────┐       │
│  │           Service 层               │       │
│  │  ImportService / DetailService /   │       │
│  │  StatisticsService                 │       │
│  └──────┬─────────────────────────────┘       │
│         │                                     │
│  ┌──────┴──────────────────────────────┐      │
│  │        Mapper 层 (MyBatis-Plus)      │      │
│  └──────┬──────────────────────────────┘      │
│         │                                     │
├─────────┴─────────────────────────────────────┤
│               MySQL 8.4                        │
│  ┌────────────────┬──────────────┐            │
│  │t_delivery_detail│ t_import_log │            │
│  └────────────────┴──────────────┘            │
└───────────────────────────────────────────────┘
```

## 3. 数据库设计

### 3.1 送货明细表 `t_delivery_detail`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| delivery_date | DATE | NOT NULL | 送货日期 |
| canteen_name | VARCHAR(100) | NOT NULL | 食堂名称 |
| channel | VARCHAR(100) | DEFAULT NULL | 渠道 |
| product_category | VARCHAR(100) | DEFAULT NULL | 商品分类 |
| product_name | VARCHAR(200) | NOT NULL | 商品名称 |
| product_spec | VARCHAR(100) | NOT NULL | 商品规格 |
| product_unit | VARCHAR(50) | DEFAULT NULL | 商品单位 |
| delivery_quantity | DECIMAL(12,2) | NOT NULL, DEFAULT 0.00 | 送货数量 |
| base_price | DECIMAL(10,2) | DEFAULT NULL | 基准价 |
| discounted_price | DECIMAL(10,2) | DEFAULT NULL | 折扣后单价 |
| pre_settlement_amount | DECIMAL(12,2) | DEFAULT NULL | 预结算金额 |
| discounted_pre_settlement | DECIMAL(12,2) | DEFAULT NULL | 折扣后预结算金额 |
| use_date | DATE | DEFAULT NULL | 使用日期 |
| return_info | VARCHAR(255) | DEFAULT NULL | 退货情况 |
| remark | TEXT | DEFAULT NULL | 备注 |
| create_time | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**唯一索引**：
```sql
UNIQUE KEY `uk_detail` (`delivery_date`, `canteen_name`, `product_name`, `product_spec`)
```

### 3.2 导入日志表 `t_import_log`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| file_name | VARCHAR(255) | NOT NULL | 原始文件名 |
| file_md5 | CHAR(32) | NOT NULL | 文件 MD5 值 |
| total_rows | INT | NOT NULL, DEFAULT 0 | 解析总行数 |
| inserted | INT | NOT NULL, DEFAULT 0 | 新增条数 |
| updated | INT | NOT NULL, DEFAULT 0 | 更新（累加）条数 |
| status | VARCHAR(20) | NOT NULL | SUCCESS / PARTIAL / FAILED |
| error_detail | TEXT | DEFAULT NULL | 错误详情 JSON |
| import_time | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 导入时间 |

**唯一索引**：
```sql
UNIQUE KEY `uk_file_md5` (`file_md5`)
```

## 4. 核心流程设计

### 4.1 导入流程

```
前端上传 Excel
       │
       ▼
后端接收文件 → 计算 MD5
       │
       ▼
  查 t_import_log 是否存在该 MD5
       │
   ┌───┴───┐
  存在    不存在
   │       │
   ▼       ▼
拒绝导入   EasyExcel 解析
返回提示   分批读取（每 500 行）
           │
           ▼
      逐批处理：
      1. 查 t_delivery_detail 是否存在相同唯一键
      2. 存在 → UPDATE：数量累加、金额累加、单价覆盖、文本覆盖
      3. 不存在 → INSERT
           │
           ▼
      整文件处理完成 → 写入 t_import_log
           │
           ▼
      返回导入统计结果给前端
```

### 4.2 导出设计
- 使用 EasyExcel 导出，列头与导入模板完全一致（15 列）
- 数据行只有明细数据，无合计行、无空行
- 日期格式与导入一致（`yyyy-MM-dd`）
- 文件名格式：`delivery_details_{日期}.xlsx`（明细）/ `daily_summary_{日期范围}.xlsx`（统计）

### 4.3 统计查询 SQL

```sql
SELECT
  delivery_date,
  product_name,
  product_unit,
  SUM(delivery_quantity) AS total_quantity,
  COUNT(DISTINCT canteen_name) AS canteen_count
FROM t_delivery_detail
WHERE delivery_date BETWEEN ? AND ?
GROUP BY delivery_date, product_name, product_unit
ORDER BY delivery_date DESC, total_quantity DESC;
```

## 5. 前端页面设计

### 5.1 路由
```
/            → 重定向到 /details
/details     → 明细查询页（主页面，默认展示当天）
/import      → 数据导入页
/statistics  → 统计看板页
```

### 5.2 页面布局
- 左侧导航栏（或顶部标签切换）
- 三个主页面各自独立

### 5.3 各页面功能

**导入页**
- 拖拽区域（`el-upload`），支持点击选择文件和拖入文件
- 上传中显示进度
- 上传完成后弹窗显示结果：文件名、总行数、新增 X 条、更新 X 条、失败 X 条
- 错误详情可展开查看

**明细查询页**
- 筛选栏：日期选择器（默认今天）、食堂名称输入框、商品名称输入框、查询按钮、导出按钮
- 表格：15 列数据，分页显示
- 点击"导出"按钮，下载当前筛选条件下的 Excel（不含合计）

**统计看板页**
- 筛选栏：开始日期、结束日期、商品名称（可选）、查询按钮、导出按钮
- 表格：日期、商品名称、单位、总送货量、涉及食堂数
- 可选配柱状图（ECharts），展示近 7 天/30 天 TOP10 商品总量
- 统计结果可导出为 Excel

## 6. 工程结构

### 6.1 后端
```
src/main/java/com/mogoo/mogooutils/
├── MogooUtilsApplication.java
├── config/
│   ├── WebConfig.java           // CORS 跨域配置
│   └── GlobalExceptionHandler.java
├── controller/
│   ├── ImportController.java
│   ├── DetailController.java
│   └── StatisticsController.java
├── service/
│   ├── ImportService.java
│   ├── DeliveryDetailService.java
│   └── StatisticsService.java
├── mapper/
│   ├── DeliveryDetailMapper.java
│   └── ImportLogMapper.java
├── entity/
│   ├── DeliveryDetail.java
│   └── ImportLog.java
├── dto/
│   ├── ImportResultDTO.java
│   ├── DetailQueryDTO.java
│   └── DailyProductSummaryDTO.java
└── handler/
    └── DeliveryDetailReadListener.java   // EasyExcel 分批读取
```

### 6.2 前端
```
src/
├── views/
│   ├── ImportView.vue
│   ├── DetailView.vue
│   └── StatisticsView.vue
├── router/
│   └── index.js
├── api/
│   └── index.js           // axios 封装 + 接口方法
├── App.vue
└── main.js
```