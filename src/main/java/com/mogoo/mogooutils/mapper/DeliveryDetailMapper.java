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
}