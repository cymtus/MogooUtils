package com.mogoo.mogooutils.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mogoo.mogooutils.dto.ApiResponse;
import com.mogoo.mogooutils.dto.DetailQueryDTO;
import com.mogoo.mogooutils.entity.DeliveryDetail;
import com.mogoo.mogooutils.handler.DeliveryExcelExporter;
import com.mogoo.mogooutils.service.DeliveryDetailService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/details")
@RequiredArgsConstructor
public class DetailController {

    private final DeliveryDetailService detailService;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @GetMapping
    public ResponseEntity<ApiResponse<Page<DeliveryDetail>>> queryDetails(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate deliveryDate,
            @RequestParam(required = false) String canteenName,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String channel) {

        DetailQueryDTO dto = new DetailQueryDTO();
        dto.setPage(page);
        dto.setSize(Math.min(size, 100));
        dto.setDeliveryDate(deliveryDate);
        dto.setCanteenName(canteenName);
        dto.setProductName(productName);
        dto.setChannel(channel);

        Page<DeliveryDetail> result = detailService.queryPage(dto);
        return ResponseEntity.ok(ApiResponse.success("查询成功", result));
    }

    @GetMapping("/export")
    public void exportDetails(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate deliveryDate,
            @RequestParam(required = false) String canteenName,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String channel,
            HttpServletResponse response) throws IOException {

        DetailQueryDTO dto = new DetailQueryDTO();
        dto.setDeliveryDate(deliveryDate);
        dto.setCanteenName(canteenName);
        dto.setProductName(productName);
        dto.setChannel(channel);

        List<DeliveryDetail> data = detailService.queryAll(dto);
        String dateStr = deliveryDate != null ? deliveryDate.format(DATE_FMT) : "all";
        String filename = "delivery_details_" + dateStr + ".xlsx";
        DeliveryExcelExporter.exportDetails(response, data, filename);
    }
}