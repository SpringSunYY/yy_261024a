package com.lz.module.erp.enums.finance;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * ERP 收款业务类型枚举
 *
 * <p>用于「收款侧」的单据：应收单、收款单。表示该单据对应的业务单据类型。
 *
 * <p>注意：与 {@link ErpFinancePayableBizTypeEnum} 是两套独立的取值，
 * 收款侧与付款侧不要混用，避免出现「销售退货到底该付款还是收款」的误判。
 *
 * @author 荔枝软件
 */
@Getter
@AllArgsConstructor
public enum ErpFinanceReceivableBizTypeEnum implements ArrayValuable<Integer> {

    /** 销售订单 */
    RECEIVABLE_BIZ_TYPE_1(1, "销售订单"),
    /** 销售出库 */
    RECEIVABLE_BIZ_TYPE_2(2, "销售出库"),
    /** 销售退货 */
    RECEIVABLE_BIZ_TYPE_3(3, "销售退货");

    public static final Integer[] ARRAYS =
            Arrays.stream(values()).map(ErpFinanceReceivableBizTypeEnum::getStatus).toArray(Integer[]::new);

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
