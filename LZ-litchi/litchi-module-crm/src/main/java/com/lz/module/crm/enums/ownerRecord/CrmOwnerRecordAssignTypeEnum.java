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
public enum CrmOwnerRecordAssignTypeEnum implements ArrayValuable<Integer> {

    /**
     * 手动分配
     */
    ASSIGN_TYPE_1(1, "手动分配"),

    /**
     * 自动分配
     */
    ASSIGN_TYPE_2(2, "自动分配");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(CrmOwnerRecordAssignTypeEnum::getStatus).toArray(Integer[]::new);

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
