package com.lz.module.erp.controller.admin.purchase.vo.order;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnDetailInfoRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 采购订单详情聚合 VO
 *
 * <p>包含：采购订单、关联的采购入库单、采购退货单，
 * 以及订单本身关联的应付单。
 *
 * <p>采购订单与入库单、退货单是一对多关系；入库单、退货单与应付单同样是一对多关系。
 */
@Schema(description = "管理后台 - ERP 采购订单详情聚合 VO")
@Data
public class ErpPurchaseOrderDetailInfoRespVO {

    @Schema(description = "采购订单")
    private ErpPurchaseOrderRespVO order;

    @Schema(description = "关联的采购入库单列表（含各自的应付单）")
    private List<ErpPurchaseInDetailInfoRespVO> inList;

    @Schema(description = "关联的采购退货单列表（含各自的应付单）")
    private List<ErpPurchaseReturnDetailInfoRespVO> returnList;

    @Schema(description = "订单本身关联的应付单列表")
    private List<ErpFinancePayableRespVO> payableList;

}
