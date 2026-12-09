package com.lz.module.erp.controller.admin.finance.vo.payable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 应付单列表 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单列表 Request VO")
@Data
public class ErpFinancePayableListReqVO {

    /**
     * 应付单号，模糊查询
     */
    @Schema(description = "应付单号", example = "YFD20240213000001")
    private String no;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号", example = "5640")
    private Long supplierId;

    /**
     * 需要排除的应付单编号
     */
    @Schema(description = "需要排除的应付单编号", example = "[1024]")
    private List<Long> excludeIds;

    /**
     * 已绑定的付款单编号
     *
     * <p>用于「付款单选择应付单」场景：编辑付款单时，
     * 已绑定到该付款单的应付单也需要出现在列表中，否则无法回显勾选状态。
     */
    @Schema(description = "已绑定的付款单编号", example = "1024")
    private Long paymentId;

}
