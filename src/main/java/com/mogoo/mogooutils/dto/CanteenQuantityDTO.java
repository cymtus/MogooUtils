package com.mogoo.mogooutils.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 食堂送货数量明细
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CanteenQuantityDTO {
    private String canteenName;
    private BigDecimal quantity;
}