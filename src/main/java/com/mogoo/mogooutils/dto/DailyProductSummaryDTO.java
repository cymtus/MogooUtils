package com.mogoo.mogooutils.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailyProductSummaryDTO {

    private LocalDate deliveryDate;
    private String productName;
    private String productUnit;
    private BigDecimal totalQuantity;
    private Integer canteenCount;
}