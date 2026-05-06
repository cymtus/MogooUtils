package com.mogoo.mogooutils.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mogoo.mogooutils.dto.DailyProductSummaryDTO;
import com.mogoo.mogooutils.entity.DeliveryDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface DeliveryDetailMapper extends BaseMapper<DeliveryDetail> {

    @Select("""
            SELECT
                delivery_date,
                product_name,
                product_unit,
                SUM(delivery_quantity)      AS total_quantity,
                COUNT(DISTINCT canteen_name) AS canteen_count
            FROM t_delivery_detail
            WHERE delivery_date BETWEEN #{startDate} AND #{endDate}
              AND (#{productName} IS NULL OR product_name LIKE CONCAT('%', #{productName}, '%'))
            GROUP BY delivery_date, product_name, product_unit
            ORDER BY delivery_date DESC, total_quantity DESC
            """)
    List<DailyProductSummaryDTO> queryDailySummary(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("productName") String productName
    );

    /**
     * 查询每日商品各食堂送货明细
     */
    @Select("""
            SELECT
                delivery_date         AS deliveryDate,
                product_name          AS productName,
                product_unit          AS productUnit,
                canteen_name          AS canteenName,
                SUM(delivery_quantity) AS quantity
            FROM t_delivery_detail
            WHERE delivery_date BETWEEN #{startDate} AND #{endDate}
              AND (#{productName} IS NULL OR product_name LIKE CONCAT('%', #{productName}, '%'))
            GROUP BY delivery_date, product_name, product_unit, canteen_name
            ORDER BY delivery_date DESC, product_name, product_unit, canteen_name
            """)
    List<Map<String, Object>> queryCanteenDetails(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("productName") String productName
    );
}