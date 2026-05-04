# 食堂送货数据管理系统 — 接口文档

## 1. 基础信息

| 项目 | 说明 |
|------|------|
| 基础路径 | `http://{host}:{port}/api` |
| 请求格式 | JSON / multipart/form-data |
| 响应格式 | JSON |
| 字符编码 | UTF-8 |

### 1.1 通用响应结构

成功响应：
```json
{
  "success": true,
  "message": "操作成功",
  "data": { }
}
```

失败响应：
```json
{
  "success": false,
  "message": "错误描述",
  "data": null
}
```

分页响应：

| 字段 | 类型 | 说明 |
|------|------|------|
| records | array | 数据列表 |
| total | long | 总条数 |
| size | long | 每页条数 |
| current | long | 当前页码 |
| pages | long | 总页数 |

---

## 2. 数据导入

### 2.1 上传并导入 Excel

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| POST | `/api/import/excel` | `multipart/form-data` |

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | Excel 文件（.xlsx 或 .xls） |

**校验规则**

| 规则 | 说明 |
|------|------|
| 文件非空 | 文件不能为空 |
| 格式校验 | 仅支持 `xlsx`、`xls` |
| 大小限制 | 单文件不超过 10MB |
| MD5 去重 | 与 `t_import_log` 比对，重复则拒绝 |
| 列头校验 | 第一行表头需与模板一致（缺少列或列名不匹配则失败） |
| 数据校验 | 送货日期为必填且格式正确；食堂名称、商品名称、商品规格为必填；送货数量 > 0 |

**成功响应**

```json
{
  "success": true,
  "message": "导入完成",
  "data": {
    "fileName": "2025-03-18_送货单.xlsx",
    "totalRows": 200,
    "inserted": 30,
    "updated": 170,
    "status": "SUCCESS",
    "errors": []
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| fileName | string | 原始文件名 |
| totalRows | int | Excel 中解析出的数据总行数 |
| inserted | int | 新增记录数 |
| updated | int | 更新（累加）记录数 |
| status | string | SUCCESS / PARTIAL / FAILED |
| errors | array | 错误详情列表 |

errors 元素结构：
```json
{
  "row": 5,
  "message": "送货日期格式错误"
}
```

**失败响应（MD5 重复）**

```json
{
  "success": false,
  "message": "该文件已导入过，请勿重复导入",
  "data": null
}
```

**失败响应（文件格式/大小错误）**

```json
{
  "success": false,
  "message": "仅支持 .xlsx 或 .xls 格式",
  "data": null
}
```

---

## 3. 明细查询

### 3.1 分页查询送货明细

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| GET | `/api/details` | `application/x-www-form-urlencoded` |

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页条数，默认 20，最大 100 |
| deliveryDate | string | 否 | 送货日期，格式 `yyyy-MM-dd`，不传则查全部 |
| canteenName | string | 否 | 食堂名称，模糊搜索 |
| productName | string | 否 | 商品名称，模糊搜索 |
| channel | string | 否 | 渠道，模糊搜索 |

**成功响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "deliveryDate": "2025-03-18",
        "canteenName": "第一食堂",
        "channel": "京东",
        "productCategory": "粮油",
        "productName": "大米",
        "productSpec": "25kg/袋",
        "productUnit": "袋",
        "deliveryQuantity": 50.00,
        "basePrice": 120.00,
        "discountedPrice": 115.00,
        "preSettlementAmount": 6000.00,
        "discountedPreSettlement": 5750.00,
        "useDate": "2025-03-20",
        "returnInfo": "无",
        "remark": ""
      }
    ],
    "total": 150,
    "size": 20,
    "current": 1,
    "pages": 8
  }
}
```

### 3.2 导出明细 Excel

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| GET | `/api/details/export` | `application/x-www-form-urlencoded` |

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| deliveryDate | string | 否 | 同查询接口，导出可不分页（默认导出全部匹配数据） |
| canteenName | string | 否 | 同上 |
| productName | string | 否 | 同上 |
| channel | string | 否 | 同上 |

**成功响应**

- 返回文件流
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 响应头: `Content-Disposition: attachment; filename=delivery_details_2025-03-18.xlsx`
- 文件格式与导入模板完全一致（15 列），不含合计行

---

## 4. 统计查询

### 4.1 查询每日商品汇总

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| GET | `/api/statistics/daily` | `application/x-www-form-urlencoded` |

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| startDate | string | 是 | 开始日期，格式 `yyyy-MM-dd` |
| endDate | string | 是 | 结束日期，格式 `yyyy-MM-dd` |
| productName | string | 否 | 商品名称，模糊搜索 |

**成功响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": [
    {
      "deliveryDate": "2025-03-18",
      "productName": "大米",
      "productUnit": "袋",
      "totalQuantity": 350.00,
      "canteenCount": 3
    },
    {
      "deliveryDate": "2025-03-18",
      "productName": "大白菜",
      "productUnit": "斤",
      "totalQuantity": 120.00,
      "canteenCount": 2
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| deliveryDate | string | 送货日期 |
| productName | string | 商品名称 |
| productUnit | string | 商品单位 |
| totalQuantity | number | 当天该商品总送货量 |
| canteenCount | int | 涉及食堂数量 |

### 4.2 导出统计 Excel

**请求**

| 方法 | 路径 | Content-Type |
|------|------|--------------|
| GET | `/api/statistics/export` | `application/x-www-form-urlencoded` |

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| startDate | string | 是 | 同上 |
| endDate | string | 是 | 同上 |
| productName | string | 否 | 同上 |

**成功响应**

- 返回文件流
- Content-Type: `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`
- 响应头: `Content-Disposition: attachment; filename=daily_summary_2025-03-01_2025-03-31.xlsx`
- Excel 列：`送货日期 | 商品名称 | 商品单位 | 总送货量 | 涉及食堂数`

---

## 5. HTTP 状态码约定

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 参数校验失败（如日期格式错误、文件为空） |
| 409 | 文件 MD5 重复（导入冲突） |
| 413 | 文件大小超过限制 |
| 500 | 服务器内部错误 |