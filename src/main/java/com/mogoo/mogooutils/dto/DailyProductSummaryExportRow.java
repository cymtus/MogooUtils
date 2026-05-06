package com.mogoo.mogooutils.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 统计看板导出行（含食堂明细的扁平结构）
 * 参照可展开行列表字段，日期列在前且相同日期合并
 */
@Data
public class DailyProductSummaryExportRow {

    @ExcelProperty(value = "送货日期", index = 0)
    @DateTimeFormat("yyyy-MM-dd")
    private LocalDate deliveryDate;

    @ExcelProperty(value = "商品名称", index = 1)
    private String productName;

    @ExcelProperty(value = "商品单位", index = 2)
    private String productUnit;

    @ExcelProperty(value = "食堂送货量", index = 3)
    private BigDecimal canteenQuantity;

    @ExcelProperty(value = "商品当日合计", index = 4)
    private BigDecimal totalQuantity;

    @ExcelProperty(value = "食堂名称", index = 5)
    private String canteenName;
}