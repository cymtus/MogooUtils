package com.mogoo.mogooutils.handler;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.mogoo.mogooutils.dto.ImportResultDTO;
import com.mogoo.mogooutils.entity.DeliveryDetail;
import com.mogoo.mogooutils.service.DeliveryDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class DeliveryDetailReadListener extends AnalysisEventListener<DeliveryExcelRow> {
    private static final int BATCH_SIZE = 500;

    private final DeliveryDetailService detailService;
    private final ImportResultDTO result;
    private final String importFileName;
    private final List<DeliveryDetail> batch = new ArrayList<>(BATCH_SIZE);

    // 当前解析行号（从 2 开始，第 1 行是表头）
    private int rowIndex = 1;

    public DeliveryDetailReadListener(DeliveryDetailService detailService, ImportResultDTO result, String importFileName) {
        this.detailService = detailService;
        this.result = result;
        this.importFileName = importFileName;
    }

    @Override
    public void invoke(DeliveryExcelRow row, AnalysisContext context) {
        rowIndex++;
        result.setTotalRows(result.getTotalRows() + 1);

        // 数据校验
        String error = validate(row, rowIndex);
        if (error != null) {
            result.setFailed(result.getFailed() + 1);
            result.getErrors().add(new ImportResultDTO.RowErrorDTO(rowIndex, error));
            return;
        }

        batch.add(convert(row));

        if (batch.size() >= BATCH_SIZE) {
            flushBatch();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!batch.isEmpty()) {
            flushBatch();
        }
        log.info("Excel 解析完成，总行数：{}，新增：{}，更新：{}，失败：{}",
                result.getTotalRows(), result.getInserted(), result.getUpdated(), result.getFailed());
    }

    private void flushBatch() {
        for (DeliveryDetail detail : batch) {
            try {
                boolean isNew = detailService.upsert(detail, importFileName);
                if (isNew) {
                    result.setInserted(result.getInserted() + 1);
                } else {
                    result.setUpdated(result.getUpdated() + 1);
                }
            } catch (Exception e) {
                result.setFailed(result.getFailed() + 1);
                log.error("处理数据失败：{}", e.getMessage());
            }
        }
        batch.clear();
    }

    private String validate(DeliveryExcelRow row, int rowIndex) {
        if (row.getDeliveryDate() == null) {
            return "送货日期不能为空或格式错误";
        }
        if (!StringUtils.hasText(row.getCanteenName())) {
            return "食堂名称不能为空";
        }
        if (!StringUtils.hasText(row.getProductName())) {
            return "商品名称不能为空";
        }
        if (row.getDeliveryQuantity() == null || row.getDeliveryQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            return "送货数量必须大于 0";
        }
        return null;
    }

    private DeliveryDetail convert(DeliveryExcelRow row) {
        DeliveryDetail d = new DeliveryDetail();
        d.setDeliveryDate(row.getDeliveryDate());
        d.setCanteenName(row.getCanteenName());
        d.setChannel(row.getChannel());
        d.setProductCategory(row.getProductCategory());
        d.setProductName(row.getProductName());
        d.setProductSpec(row.getProductSpec());
        d.setProductUnit(row.getProductUnit());
        d.setDeliveryQuantity(row.getDeliveryQuantity());
        d.setBasePrice(row.getBasePrice());
        d.setDiscountedPrice(row.getDiscountedPrice());
        d.setPreSettlementAmount(row.getPreSettlementAmount());
        d.setDiscountedPreSettlement(row.getDiscountedPreSettlement());
        d.setUseDate(row.getUseDate());
        d.setReturnInfo(row.getReturnInfo());
        d.setRemark(row.getRemark());
        return d;
    }
}
