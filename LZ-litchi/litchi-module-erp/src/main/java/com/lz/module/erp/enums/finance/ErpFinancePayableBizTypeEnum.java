package com.lz.module.erp.enums.finance;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * ERP 付款业务类型枚举
 *
 * <p>用于「付款侧」的单据：应付单、付款单。表示该单据对应的业务单据类型。
 *
 * <p>注意：与 {@link ErpFinanceReceivableBizTypeEnum} 是两套独立的取值，
 * 付款侧与收款侧不要混用，避免出现「销售退货到底该付款还是收款」的误判。
 *
 * @author 荔枝软件
 */
@Getter
@AllArgsConstructor
public enum ErpFinancePayableBizTypeEnum implements ArrayValuable<Integer> {

    /** 采购订单 */
    PAYABLE_BIZ_TYPE_1(1, "采购订单"),
    /** 采购入库 */
    PAYABLE_BIZ_TYPE_2(2, "采购入库"),
    /** 采购退货 */
    PAYABLE_BIZ_TYPE_3(3, "采购退货");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpFinancePayableBizTypeEnum::getStatus).toArray(Integer[]::new);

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
