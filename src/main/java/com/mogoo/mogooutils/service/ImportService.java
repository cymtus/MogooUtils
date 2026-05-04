package com.mogoo.mogooutils.service;

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.exception.ExcelAnalysisException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mogoo.mogooutils.dto.ImportResultDTO;
import com.mogoo.mogooutils.entity.ImportLog;
import com.mogoo.mogooutils.handler.DeliveryDetailReadListener;
import com.mogoo.mogooutils.handler.DeliveryExcelRow;
import com.mogoo.mogooutils.mapper.ImportLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService extends ServiceImpl<ImportLogMapper, ImportLog> {

    private final DeliveryDetailService detailService;
    private final ObjectMapper objectMapper;

    /**
     * 核心导入方法
     */
    public ImportResultDTO importExcel(MultipartFile file) throws IOException {
        String originalName = file.getOriginalFilename();

        // 计算 MD5
        String md5 = DigestUtil.md5Hex(file.getInputStream());

        // MD5 去重
        if (existsByMd5(md5)) {
            throw new IllegalStateException("该文件已导入过，请勿重复导入");
        }

        ImportResultDTO result = new ImportResultDTO();
        result.setFileName(originalName);

        // EasyExcel 解析
        try (InputStream is = file.getInputStream()) {
            EasyExcel.read(is, DeliveryExcelRow.class,
                            new DeliveryDetailReadListener(detailService, result, originalName))
                    .sheet()
                    .doRead();
        } catch (ExcelAnalysisException e) {
            log.error("Excel 解析异常：{}", e.getMessage());
            result.setStatus("FAILED");
            persistLog(md5, originalName, result);
            throw new IllegalArgumentException("Excel 解析失败：列头不匹配或文件损坏");
        }

        // 设置最终状态
        if (result.getFailed() == 0) {
            result.setStatus("SUCCESS");
        } else if (result.getInserted() + result.getUpdated() > 0) {
            result.setStatus("PARTIAL");
        } else {
            result.setStatus("FAILED");
        }

        // 写入导入日志
        persistLog(md5, originalName, result);

        return result;
    }

    private boolean existsByMd5(String md5) {
        return count(new LambdaQueryWrapper<ImportLog>()
                .eq(ImportLog::getFileMd5, md5)
                .ne(ImportLog::getStatus, "FAILED")) > 0;
    }

    private void persistLog(String md5, String fileName, ImportResultDTO result) {
        ImportLog log = new ImportLog();
        log.setFileMd5(md5);
        log.setFileName(fileName);
        log.setTotalRows(result.getTotalRows());
        log.setInserted(result.getInserted());
        log.setUpdated(result.getUpdated());
        log.setStatus(result.getStatus());
        try {
            if (!result.getErrors().isEmpty()) {
                log.setErrorDetail(objectMapper.writeValueAsString(result.getErrors()));
            }
        } catch (Exception ignored) {}
        save(log);
    }
}