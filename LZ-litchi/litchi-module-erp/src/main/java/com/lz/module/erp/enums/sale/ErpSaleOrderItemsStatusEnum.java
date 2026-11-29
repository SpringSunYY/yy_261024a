package com.lz.module.erp.enums.sale;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ErpSaleOrderItemsStatusEnum implements ArrayValuable<Integer> {

    STATUS_1(1, "待出库"),
    STATUS_2(2, "部分出库"),
    STATUS_3(3, "完全出库"),
    STATUS_4(4, "待入库"),
    STATUS_5(5, "部分入库"),
    STATUS_6(6, "完全入库");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpSaleOrderItemsStatusEnum::getStatus).toArray(Integer[]::new);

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
