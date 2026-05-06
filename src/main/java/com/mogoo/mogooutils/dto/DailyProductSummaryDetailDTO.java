package com.mogoo.mogooutils.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日商品汇总（含食堂明细）
 */
@Data
public class DailyProductSummaryDetailDTO {
    private LocalDate deliveryDate;
    private String productName;
    private String productUnit;
    private BigDecimal totalQuantity;
    private Integer canteenCount;
    private List<CanteenQuantityDTO> canteenBreakdown;
}