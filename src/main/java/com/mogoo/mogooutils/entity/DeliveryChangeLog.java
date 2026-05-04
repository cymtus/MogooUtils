package com.mogoo.mogooutils.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_delivery_change_log")
public class DeliveryChangeLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long deliveryDetailId;
    private LocalDate deliveryDate;
    private String canteenName;
    private String productName;
    private String productSpec;
    private BigDecimal oldQuantity;
    private BigDecimal incomingQuantity;
    private BigDecimal newQuantity;
    private String importFileName;
    private LocalDateTime changeTime;
}