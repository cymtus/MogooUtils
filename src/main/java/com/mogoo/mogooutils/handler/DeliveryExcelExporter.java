package com.mogoo.mogooutils.handler;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.mogoo.mogooutils.dto.DailyProductSummaryDTO;
import com.mogoo.mogooutils.dto.DailyProductSummaryExportRow;
import com.mogoo.mogooutils.entity.DeliveryDetail;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DeliveryExcelExporter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 导出送货明细 Excel（列头与导入模板完全一致，无合计行）
     */
    public static void exportDetails(HttpServletResponse response, List<DeliveryDetail> data, String filename) throws IOException {
        setResponseHeader(response, filename);
        EasyExcel.write(response.getOutputStream(), DeliveryExcelRow.class)
                .registerWriteHandler(buildStyleStrategy())
                .sheet("送货明细")
                .doWrite(() -> data.stream().map(DeliveryExcelExporter::toExcelRow).toList());
    }

    /**
     * 导出统计汇总 Excel（按日汇总）
     */
    public static void exportSummary(HttpServletResponse response, List<DailyProductSummaryDTO> data, String filename) throws IOException {
        setResponseHeader(response, filename);
        EasyExcel.write(response.getOutputStream(), DailyProductSummaryDTO.class)
                .registerWriteHandler(buildStyleStrategy())
                .sheet("每日汇总")
                .doWrite(data);
    }

    /**
     * 导出统计汇总 Excel（含食堂明细，按行展开）
     */
    public static void exportSummaryWithCanteen(HttpServletResponse response, List<DailyProductSummaryExportRow> data, String filename) throws IOException {
        setResponseHeader(response, filename);
        EasyExcel.write(response.getOutputStream(), DailyProductSummaryExportRow.class)
                .registerWriteHandler(buildStyleStrategy())
                .registerWriteHandler(new DeliverySummaryMergeStrategy(data))
                .sheet("每日汇总明细")
                .doWrite(data);
    }

    private static DeliveryExcelRow toExcelRow(DeliveryDetail d) {
        DeliveryExcelRow row = new DeliveryExcelRow();
        row.setCanteenName(d.getCanteenName());
        row.setChannel(d.getChannel());
        row.setProductCategory(d.getProductCategory());
        row.setProductName(d.getProductName());
        row.setProductSpec(d.getProductSpec());
        row.setProductUnit(d.getProductUnit());
        row.setDeliveryQuantity(d.getDeliveryQuantity());
        row.setBasePrice(d.getBasePrice());
        row.setDiscountedPrice(d.getDiscountedPrice());
        row.setPreSettlementAmount(d.getPreSettlementAmount());
        row.setDiscountedPreSettlement(d.getDiscountedPreSettlement());
        row.setUseDate(d.getUseDate());
        row.setDeliveryDate(d.getDeliveryDate());
        row.setReturnInfo(d.getReturnInfo());
        row.setRemark(d.getRemark());
        return row;
    }

    private static void setResponseHeader(HttpServletResponse response, String filename) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8).replace("+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
        response.setCharacterEncoding("UTF-8");
    }

    private static HorizontalCellStyleStrategy buildStyleStrategy() {
        // 表头样式
        WriteCellStyle headStyle = new WriteCellStyle();
        headStyle.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
        WriteFont headFont = new WriteFont();
        headFont.setBold(true);
        headFont.setColor(IndexedColors.WHITE.getIndex());
        headFont.setFontHeightInPoints((short) 11);
        headStyle.setWriteFont(headFont);
        headStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);

        // 数据行样式
        WriteCellStyle contentStyle = new WriteCellStyle();
        contentStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);

        return new HorizontalCellStyleStrategy(headStyle, contentStyle);
    }
}