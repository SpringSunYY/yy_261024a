package com.lz.module.crm.enums.ownerRecord;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * ERP各业务负责人流转记录，有关代码，不可更改
 */
@Getter
@AllArgsConstructor
public enum CrmOwnerRecordBizTypeEnum implements ArrayValuable<Integer> {

    /**
     * 客户
     */
    BIZ_TYPE_1(1, "客户"),

    /**
     * 联系人
     */
    BIZ_TYPE_2(2, "联系人"),

    /**
     * 合同
     */
    BIZ_TYPE_3(3, "合同"),

    /**
     * 商机
     */
    BIZ_TYPE_4(4, "商机"),

    /**
     * 线索
     */
    BIZ_TYPE_5(5, "线索");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(CrmOwnerRecordBizTypeEnum::getStatus).toArray(Integer[]::new);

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
