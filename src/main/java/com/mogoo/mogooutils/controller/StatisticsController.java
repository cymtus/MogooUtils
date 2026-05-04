package com.mogoo.mogooutils.controller;

import com.mogoo.mogooutils.dto.ApiResponse;
import com.mogoo.mogooutils.dto.DailyProductSummaryDTO;
import com.mogoo.mogooutils.handler.DeliveryExcelExporter;
import com.mogoo.mogooutils.service.StatisticsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @GetMapping("/daily")
    public ResponseEntity<ApiResponse<List<DailyProductSummaryDTO>>> queryDailySummary(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String productName) {

        List<DailyProductSummaryDTO> data = statisticsService.queryDailySummary(startDate, endDate, productName);
        return ResponseEntity.ok(ApiResponse.success("查询成功", data));
    }

    @GetMapping("/export")
    public void exportSummary(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String productName,
            HttpServletResponse response) throws IOException {

        List<DailyProductSummaryDTO> data = statisticsService.queryDailySummary(startDate, endDate, productName);
        String filename = "daily_summary_" + startDate.format(DATE_FMT) + "_" + endDate.format(DATE_FMT) + ".xlsx";
        DeliveryExcelExporter.exportSummary(response, data, filename);
    }
}