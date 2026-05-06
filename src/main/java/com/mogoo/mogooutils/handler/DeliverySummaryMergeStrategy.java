package com.mogoo.mogooutils.handler;

import com.alibaba.excel.metadata.Head;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.mogoo.mogooutils.dto.DailyProductSummaryExportRow;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.List;

/**
 * 导出统计汇总时，相同日期合并列0，相同(日期+商品)合并列4(当日合计)
 * 同时设置这两列数据水平居中+垂直居中
 */
public class DeliverySummaryMergeStrategy implements SheetWriteHandler, CellWriteHandler {

    private final List<DailyProductSummaryExportRow> rows;

    public DeliverySummaryMergeStrategy(List<DailyProductSummaryExportRow> rows) {
        this.rows = rows;
    }

    // ========== SheetWriteHandler：提前添加合并区域 ==========
    @Override
    public void afterSheetCreate(WriteWorkbookHolder workbookHolder, WriteSheetHolder sheetHolder) {
        Sheet sheet = sheetHolder.getSheet();
        int size = rows.size();
        if (size < 2) return;

        mergeColumnByDate(sheet);
        mergeColumnByProductAndDate(sheet);
    }

    // ========== CellWriteHandler：每个单元格写出后设置居中 ==========
    @Override
    public void afterCellDispose(WriteSheetHolder writeSheetHolder, WriteTableHolder writeTableHolder,
                                 List<WriteCellData<?>> cellDataList, Cell cell, Head head,
                                 Integer relativeRowIndex, Boolean isHead) {
        if (isHead != null && isHead) return;
        if (cell == null) return;

        int colIndex = cell.getColumnIndex();
        if (colIndex != 0 && colIndex != 4) return;
        Workbook workbook = writeSheetHolder.getParentWriteWorkbookHolder().getWorkbook();
        CellStyle centerStyle = workbook.createCellStyle();
        centerStyle.setAlignment(HorizontalAlignment.CENTER);
        centerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cell.setCellStyle(centerStyle);
    }

    // ========== 合并逻辑 ==========
    private void mergeColumnByDate(Sheet sheet) {
        int row = 1;
        int start = row;
        int end = row;
        for (int i = 0; i < rows.size() - 1; i++) {
            if (rows.get(i).getDeliveryDate().equals(rows.get(i + 1).getDeliveryDate())) {
                end++;
            } else {
                if (start < end) sheet.addMergedRegion(new CellRangeAddress(start, end, 0, 0));
                start = end + 1;
                end = start;
            }
        }
        if (start < end) sheet.addMergedRegion(new CellRangeAddress(start, end, 0, 0));
    }
    private void mergeColumnByProductAndDate(Sheet sheet) {
        int row = 1;
        int start = row;
        int end = row;
        for (int i = 0; i < rows.size() - 1; i++) {
            DailyProductSummaryExportRow cur = rows.get(i);
            DailyProductSummaryExportRow nxt = rows.get(i + 1);
            if (cur.getDeliveryDate().equals(nxt.getDeliveryDate())
                    && cur.getProductName().equals(nxt.getProductName())) {
                end++;
            } else {
                if (start < end) sheet.addMergedRegion(new CellRangeAddress(start, end, 4, 4));
                start = end + 1;
                end = start;
            }
        }
        if (start < end) sheet.addMergedRegion(new CellRangeAddress(start, end, 4, 4));
    }
}
