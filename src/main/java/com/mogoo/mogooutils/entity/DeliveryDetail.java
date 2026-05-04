package com.mogoo.mogooutils.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_delivery_detail")
public class DeliveryDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate deliveryDate;
    private String canteenName;
    private String channel;
    private String productCategory;
    private String productName;
    private String productSpec;
    private String productUnit;
    private BigDecimal deliveryQuantity;
    private BigDecimal basePrice;
    private BigDecimal discountedPrice;
    private BigDecimal preSettlementAmount;
    private BigDecimal discountedPreSettlement;
    private LocalDate useDate;
    private String returnInfo;
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}