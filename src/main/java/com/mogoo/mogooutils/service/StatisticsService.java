package com.mogoo.mogooutils.service;

import com.mogoo.mogooutils.dto.CanteenQuantityDTO;
import com.mogoo.mogooutils.dto.DailyProductSummaryDTO;
import com.mogoo.mogooutils.dto.DailyProductSummaryDetailDTO;
import com.mogoo.mogooutils.mapper.DeliveryDetailMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final DeliveryDetailMapper detailMapper;

    public List<DailyProductSummaryDTO> queryDailySummary(LocalDate startDate, LocalDate endDate, String productName) {
        return detailMapper.queryDailySummary(startDate, endDate, productName);
    }

    /**
     * 查询每日商品汇总（含各食堂明细）
     */
    public List<DailyProductSummaryDetailDTO> queryDailySummaryWithCanteen(LocalDate startDate, LocalDate endDate, String productName) {
        List<Map<String, Object>> detailRows = detailMapper.queryCanteenDetails(startDate, endDate, productName);

        // 按 (deliveryDate, productName, productUnit) 分组
        Map<String, DailyProductSummaryDetailDTO> groupMap = new LinkedHashMap<>();

        for (Map<String, Object> row : detailRows) {
            LocalDate deliveryDate = ((Date) row.get("deliveryDate")).toLocalDate();
            String prodName = (String) row.get("productName");
            String unit = (String) row.get("productUnit");
            String canteenName = (String) row.get("canteenName");
            BigDecimal quantity = new BigDecimal(row.get("quantity").toString());

            String key = deliveryDate + "|" + prodName + "|" + unit;

            DailyProductSummaryDetailDTO dto = groupMap.computeIfAbsent(key, k -> {
                DailyProductSummaryDetailDTO newDto = new DailyProductSummaryDetailDTO();
                newDto.setDeliveryDate(deliveryDate);
                newDto.setProductName(prodName);
                newDto.setProductUnit(unit);
                newDto.setTotalQuantity(BigDecimal.ZERO);
                newDto.setCanteenBreakdown(new ArrayList<>());
                return newDto;
            });

            // 累加总量
            dto.setTotalQuantity(dto.getTotalQuantity().add(quantity));
            // 添加食堂明细
            dto.getCanteenBreakdown().add(new CanteenQuantityDTO(canteenName, quantity));
        }

        // 设置食堂数量
        List<DailyProductSummaryDetailDTO> result = new ArrayList<>(groupMap.values());
        result.forEach(dto -> dto.setCanteenCount(dto.getCanteenBreakdown().size()));

        // 按送货日期降序、总量降序排列
        result.sort(Comparator.comparing(DailyProductSummaryDetailDTO::getDeliveryDate).reversed()
                .thenComparing(DailyProductSummaryDetailDTO::getTotalQuantity).reversed());

        return result;
    }
}