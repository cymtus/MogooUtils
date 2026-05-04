package com.mogoo.mogooutils.controller;

import com.mogoo.mogooutils.dto.ApiResponse;
import com.mogoo.mogooutils.dto.ImportResultDTO;
import com.mogoo.mogooutils.service.ImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Slf4j
@RestController
@RequestMapping("/api/import")
@RequiredArgsConstructor
public class ImportController {

    private final ImportService importService;

    @PostMapping("/excel")
    public ResponseEntity<ApiResponse<ImportResultDTO>> importExcel(
            @RequestParam("file") MultipartFile file) {

        // 文件非空校验
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail("文件不能为空"));
        }

        // 格式校验
        String filename = Objects.requireNonNullElse(file.getOriginalFilename(), "");
        if (!filename.endsWith(".xlsx") && !filename.endsWith(".xls")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail("仅支持 .xlsx 或 .xls 格式"));
        }

        // 大小校验（10MB）
        if (file.getSize() > 10 * 1024 * 1024) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                    .body(ApiResponse.fail("文件大小不能超过 10MB"));
        }

        try {
            ImportResultDTO result = importService.importExcel(file);
            return ResponseEntity.ok(ApiResponse.success("导入完成", result));
        } catch (IllegalStateException e) {
            // MD5 重复
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.fail(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.fail(e.getMessage()));
        } catch (Exception e) {
            log.error("导入失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.fail("服务器内部错误，导入失败"));
        }
    }
}