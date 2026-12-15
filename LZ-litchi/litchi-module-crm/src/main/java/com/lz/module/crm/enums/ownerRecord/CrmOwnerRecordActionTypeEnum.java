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
public enum CrmOwnerRecordActionTypeEnum implements ArrayValuable<Integer> {

    /**
     * 新增
     */
    ACTION_TYPE_1(1, "新增"),

    /**
     * 转移
     */
    ACTION_TYPE_2(2, "转移"),

    /**
     * 领取公海
     */
    ACTION_TYPE_3(3, "领取公海"),

    /**
     * 放入公海
     */
    ACTION_TYPE_4(4, "放入公海");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(CrmOwnerRecordActionTypeEnum::getStatus).toArray(Integer[]::new);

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
