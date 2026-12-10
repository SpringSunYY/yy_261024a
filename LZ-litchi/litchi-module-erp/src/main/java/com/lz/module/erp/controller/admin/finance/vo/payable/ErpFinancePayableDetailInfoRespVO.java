package com.lz.module.erp.controller.admin.finance.vo.payable;

import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 应付单详情聚合 VO
 *
 * <p>包含应付单本身，以及其对应业务单据所属的采购订单信息。
 * 无论订单是否审批通过，都需要返回订单信息。
 */
@Schema(description = "管理后台 - ERP 应付单详情聚合 VO")
@Data
public class ErpFinancePayableDetailInfoRespVO {

    @Schema(description = "应付单")
    private ErpFinancePayableRespVO payable;

    @Schema(description = "对应的采购订单（含订单项）")
    private ErpPurchaseOrderRespVO order;

}
