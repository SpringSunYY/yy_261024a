package com.lz.module.erp.controller.admin.finance.vo.receivable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 应收单列表 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单列表 Request VO")
@Data
public class ErpFinanceReceivableListReqVO {

    /**
     * 应收单号，模糊查询
     */
    @Schema(description = "应收单号", example = "YSKD20240213000001")
    private String no;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号", example = "4587")
    private Long customerId;

    /**
     * 需要排除的应收单编号
     */
    @Schema(description = "需要排除的应收单编号", example = "[1024]")
    private List<Long> excludeIds;

    /**
     * 已绑定的收款单编号
     *
     * <p>用于「收款单选择应收单」场景：编辑收款单时，
     * 已绑定到该收款单的应收单也需要出现在列表中，否则无法回显勾选状态。
     */
    @Schema(description = "已绑定的收款单编号", example = "1024")
    private Long receiptId;

}
