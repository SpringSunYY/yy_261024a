package com.lz.module.erp.controller.admin.finance.vo.receivable;

import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 应收单详情聚合 VO
 *
 * <p>包含应收单本身，以及其对应业务单据所属的销售订单信息。
 * 无论订单是否审批通过，都需要返回订单信息。
 */
@Schema(description = "管理后台 - ERP 应收单详情聚合 VO")
@Data
public class ErpFinanceReceivableDetailInfoRespVO {

    @Schema(description = "应收单")
    private ErpFinanceReceivableRespVO receivable;

    @Schema(description = "对应的销售订单（含订单项）")
    private ErpSaleOrderRespVO order;

}
