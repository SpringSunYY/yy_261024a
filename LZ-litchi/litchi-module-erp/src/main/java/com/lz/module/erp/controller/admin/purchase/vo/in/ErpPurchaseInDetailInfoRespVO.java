package com.lz.module.erp.controller.admin.purchase.vo.in;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 采购入库单详情聚合 VO
 *
 * <p>包含入库单本身，以及该入库单关联的应付单列表。
 * 业务单据与应付单是一对多的关系，统一用列表展示。
 */
@Schema(description = "管理后台 - ERP 采购入库单详情聚合 VO")
@Data
public class ErpPurchaseInDetailInfoRespVO {

    @Schema(description = "采购入库单")
    private ErpPurchaseInRespVO in;

    @Schema(description = "关联的应付单列表")
    private List<ErpFinancePayableRespVO> payableList;

}
