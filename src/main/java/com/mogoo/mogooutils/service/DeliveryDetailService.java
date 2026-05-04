package com.mogoo.mogooutils.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mogoo.mogooutils.dto.DetailQueryDTO;
import com.mogoo.mogooutils.entity.DeliveryDetail;
import com.mogoo.mogooutils.entity.DeliveryChangeLog;
import com.mogoo.mogooutils.mapper.DeliveryDetailMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryDetailService extends ServiceImpl<DeliveryDetailMapper, DeliveryDetail> {

    private final DeliveryDetailMapper deliveryDetailMapper;
    private final DeliveryChangeLogService changeLogService;

    /**
     * 按唯一键 upsert：
     * - 存在 → 累加数量/金额，覆盖单价/文本字段
     * - 不存在 → 新增
     *
     * @return true = 新增， false = 更新
     */
    public boolean upsert(DeliveryDetail incoming, String fileName) {
        DeliveryDetail existing = getOne(
                new LambdaQueryWrapper<DeliveryDetail>()
                        .eq(DeliveryDetail::getDeliveryDate, incoming.getDeliveryDate())
                        .eq(DeliveryDetail::getCanteenName, incoming.getCanteenName())
                        .eq(DeliveryDetail::getProductName, incoming.getProductName())
                        .eq(DeliveryDetail::getProductSpec, incoming.getProductSpec())
        );

        if (existing == null) {
            save(incoming);
            return true;
        } else {
            // 记录变化前数量
            BigDecimal oldQty = existing.getDeliveryQuantity();

            update(new LambdaUpdateWrapper<DeliveryDetail>()
                    .eq(DeliveryDetail::getId, existing.getId())
                    // 累加字段
                    .setSql("delivery_quantity = delivery_quantity + " + incoming.getDeliveryQuantity())
                    .setSql("pre_settlement_amount = pre_settlement_amount + " + incoming.getPreSettlementAmount())
                    .setSql("discounted_pre_settlement = discounted_pre_settlement + " + incoming.getDiscountedPreSettlement())
                    // 覆盖字段
                    .set(DeliveryDetail::getBasePrice, incoming.getBasePrice())
                    .set(DeliveryDetail::getDiscountedPrice, incoming.getDiscountedPrice())
                    .set(DeliveryDetail::getChannel, incoming.getChannel())
                    .set(DeliveryDetail::getProductUnit, incoming.getProductUnit())
                    .set(DeliveryDetail::getProductCategory, incoming.getProductCategory())
                    .set(DeliveryDetail::getUseDate, incoming.getUseDate())
                    .set(DeliveryDetail::getReturnInfo, incoming.getReturnInfo())
                    .set(DeliveryDetail::getRemark, incoming.getRemark())
            );
            // 写入变更日志
            DeliveryChangeLog changeLog = new DeliveryChangeLog();
            changeLog.setDeliveryDetailId(existing.getId());
            changeLog.setDeliveryDate(existing.getDeliveryDate());
            changeLog.setCanteenName(existing.getCanteenName());
            changeLog.setProductName(existing.getProductName());
            changeLog.setProductSpec(existing.getProductSpec());
            changeLog.setOldQuantity(oldQty);
            changeLog.setIncomingQuantity(incoming.getDeliveryQuantity());
            changeLog.setNewQuantity(oldQty.add(incoming.getDeliveryQuantity()));
            changeLog.setImportFileName(fileName);
            changeLog.setChangeTime(LocalDateTime.now());
            changeLogService.save(changeLog);

            return false;
        }
    }

    /**
     * 分页查询明细
     */
    public Page<DeliveryDetail> queryPage(DetailQueryDTO dto) {
        Page<DeliveryDetail> page = new Page<>(dto.getPage(), dto.getSize());
        LambdaQueryWrapper<DeliveryDetail> wrapper = buildQueryWrapper(dto);
        wrapper.orderByDesc(DeliveryDetail::getDeliveryDate)
               .orderByAsc(DeliveryDetail::getCanteenName);
        return page(page, wrapper);
    }

    /**
     * 查询全部（用于导出）
     */
    public List<DeliveryDetail> queryAll(DetailQueryDTO dto) {
        LambdaQueryWrapper<DeliveryDetail> wrapper = buildQueryWrapper(dto);
        wrapper.orderByDesc(DeliveryDetail::getDeliveryDate)
               .orderByAsc(DeliveryDetail::getCanteenName);
        return list(wrapper);
    }

    private LambdaQueryWrapper<DeliveryDetail> buildQueryWrapper(DetailQueryDTO dto) {
        LambdaQueryWrapper<DeliveryDetail> wrapper = new LambdaQueryWrapper<>();
        if (dto.getDeliveryDate() != null) {
            wrapper.eq(DeliveryDetail::getDeliveryDate, dto.getDeliveryDate());
        }
        if (StringUtils.hasText(dto.getCanteenName())) {
            wrapper.like(DeliveryDetail::getCanteenName, dto.getCanteenName());
        }
        if (StringUtils.hasText(dto.getProductName())) {
            wrapper.like(DeliveryDetail::getProductName, dto.getProductName());
        }
        if (StringUtils.hasText(dto.getChannel())) {
            wrapper.like(DeliveryDetail::getChannel, dto.getChannel());
        }
        return wrapper;
    }
}