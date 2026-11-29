package com.lz.module.erp.enums.sale;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 发货通知单出库状态枚举
 *
 * <p>出库数量只统计「已审核」的销售出库单：
 * <ul>
 *     <li>出库数量为 0（未出库或已反审批）：无；</li>
 *     <li>出库数量小于订单数量：部分出库；</li>
 *     <li>出库数量大于等于订单数量：完全出库。</li>
 * </ul>
 *
 * @author 荔枝软件
 */
@Getter
@AllArgsConstructor
public enum ErpSaleOrderItemsOutStatusEnum implements ArrayValuable<Integer> {

    OUT_STATUS_1(1, "无"),
    OUT_STATUS_2(2, "部分出库"),
    OUT_STATUS_3(3, "完全出库");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpSaleOrderItemsOutStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态值
     */
    private final Integer status;

    /**
     * 状态名
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }
}
