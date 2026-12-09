package com.lz.module.erp.enums.finance;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ErpFinanceTypeEnum implements ArrayValuable<Integer> {

    TYPE_0(0, "其他"),
    TYPE_1(1, "尾款"),
    TYPE_2(2, "定金"),
    TYPE_3(3, "中期款"),
    TYPE_4(4, "退款");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpFinanceTypeEnum::getStatus).toArray(Integer[]::new);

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
