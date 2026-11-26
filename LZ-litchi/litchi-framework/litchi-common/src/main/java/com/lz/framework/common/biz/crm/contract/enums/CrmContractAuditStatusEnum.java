package com.lz.framework.common.biz.crm.contract.enums;

import com.lz.framework.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * CRM 合同审批状态
 *
 * <p>放在 common 层，供 CRM、ERP 等模块共用
 * （合同与销售订单一体化，审批状态需要跨模块传递）。
 *
 * @author YY
 */
@Getter
@RequiredArgsConstructor
public enum CrmContractAuditStatusEnum implements ArrayValuable<Integer> {

    DRAFT(0, "未提交"),
    PROCESS(10, "审批中"),
    APPROVE(20, "审核通过"),
    REJECT(30, "审核不通过"),
    CANCEL(40, "已取消");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(CrmContractAuditStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态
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
