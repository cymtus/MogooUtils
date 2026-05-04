package com.mogoo.mogooutils.handler;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * EasyExcel 映射：与导入 Excel 列头完全一致
 */
@Data
public class DeliveryExcelRow {

    @ExcelProperty("食堂名称")
    private String canteenName;

    @ExcelProperty("渠道")
    private String channel;

    @ExcelProperty("商品分类")
    private String productCategory;

    @ExcelProperty("商品名称")
    private String productName;

    @ExcelProperty("商品规格")
    private String productSpec;

    @ExcelProperty("商品单位")
    private String productUnit;

    @ExcelProperty("送货数量")
    private BigDecimal deliveryQuantity;

    @ExcelProperty("基准价")
    private BigDecimal basePrice;

    @ExcelProperty("折扣后")
    private BigDecimal discountedPrice;

    @ExcelProperty("预结算金额")
    private BigDecimal preSettlementAmount;

    @ExcelProperty("折扣后预结算金额")
    private BigDecimal discountedPreSettlement;

    @ExcelProperty("使用日期")
    @DateTimeFormat("yyyy-MM-dd")
    private LocalDate useDate;

    @ExcelProperty("送货日期")
    @DateTimeFormat("yyyy-MM-dd")
    private LocalDate deliveryDate;

    @ExcelProperty("退货情况")
    private String returnInfo;

    @ExcelProperty("备注")
    private String remark;
}