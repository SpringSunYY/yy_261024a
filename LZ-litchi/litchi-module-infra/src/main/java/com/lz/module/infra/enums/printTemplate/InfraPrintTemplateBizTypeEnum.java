package com.lz.module.infra.enums.printTemplate;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 打印业务类型
 */
@Getter
@AllArgsConstructor
public enum InfraPrintTemplateBizTypeEnum implements ArrayValuable<Integer> {

    /**
     * ERP采购订单
     */
    BIZ_TYPE_1(1, "ERP采购订单");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateBizTypeEnum::getStatus).toArray(Integer[]::new);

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
