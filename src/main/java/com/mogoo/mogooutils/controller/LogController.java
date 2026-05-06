package com.mogoo.mogooutils.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mogoo.mogooutils.dto.ApiResponse;
import com.mogoo.mogooutils.entity.DeliveryChangeLog;
import com.mogoo.mogooutils.service.DeliveryChangeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final DeliveryChangeLogService changeLogService;

    @GetMapping("/change")
    public ResponseEntity<ApiResponse<Page<DeliveryChangeLog>>> queryChangeLogs(
            @RequestParam(defaultValue = "1")  Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String canteenName,
            @RequestParam(required = false) String productName) {

        Page<DeliveryChangeLog> pageObj = new Page<>(page, Math.min(size, 100));

        LambdaQueryWrapper<DeliveryChangeLog> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(DeliveryChangeLog::getChangeTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.le(DeliveryChangeLog::getChangeTime, endDate.plusDays(1).atStartOfDay());
        }
        if (StringUtils.hasText(canteenName)) {
            wrapper.like(DeliveryChangeLog::getCanteenName, canteenName);
        }
        if (StringUtils.hasText(productName)) {
            wrapper.like(DeliveryChangeLog::getProductName, productName);
        }
        wrapper.orderByDesc(DeliveryChangeLog::getChangeTime);

        Page<DeliveryChangeLog> result = changeLogService.page(pageObj, wrapper);
        return ResponseEntity.ok(ApiResponse.success("查询成功", result));
    }
}