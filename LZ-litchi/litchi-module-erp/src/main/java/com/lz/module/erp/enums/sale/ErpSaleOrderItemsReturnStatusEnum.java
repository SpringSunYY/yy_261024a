package com.lz.module.erp.enums.sale;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ErpSaleOrderItemsReturnStatusEnum implements ArrayValuable<Integer> {

    RETURN_STATUS_1(1, "无"),
    RETURN_STATUS_2(2, "部分入库"),
    RETURN_STATUS_3(3, "完全入库");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpSaleOrderItemsReturnStatusEnum::getStatus).toArray(Integer[]::new);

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
