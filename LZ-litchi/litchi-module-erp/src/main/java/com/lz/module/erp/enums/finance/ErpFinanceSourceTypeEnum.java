package com.lz.module.erp.enums.finance;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum ErpFinanceSourceTypeEnum implements ArrayValuable<Integer> {

    SOURCE_TYPE_0(0, "系统生成"),
    SOURCE_TYPE_1(1, "手动添加");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpFinanceSourceTypeEnum::getStatus).toArray(Integer[]::new);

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
