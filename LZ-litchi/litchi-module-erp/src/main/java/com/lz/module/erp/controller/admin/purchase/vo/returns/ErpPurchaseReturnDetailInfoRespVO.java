package com.lz.module.erp.controller.admin.purchase.vo.returns;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 采购退货单详情聚合 VO
 *
 * <p>包含退货单本身，以及该退货单关联的应付单列表。
 * 业务单据与应付单是一对多的关系，统一用列表展示。
 */
@Schema(description = "管理后台 - ERP 采购退货单详情聚合 VO")
@Data
public class ErpPurchaseReturnDetailInfoRespVO {

    @Schema(description = "采购退货单")
    private ErpPurchaseReturnRespVO purchaseReturn;

    @Schema(description = "关联的应付单列表")
    private List<ErpFinancePayableRespVO> payableList;

}
