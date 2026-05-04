package com.mogoo.mogooutils.service;

import com.mogoo.mogooutils.dto.DailyProductSummaryDTO;
import com.mogoo.mogooutils.mapper.DeliveryDetailMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final DeliveryDetailMapper detailMapper;

    public List<DailyProductSummaryDTO> queryDailySummary(LocalDate startDate, LocalDate endDate, String productName) {
        return detailMapper.queryDailySummary(startDate, endDate, productName);
    }
}