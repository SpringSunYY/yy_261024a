package com.lz.module.erp.controller.admin.sale.vo.returns;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 销售退货单详情聚合 VO
 *
 * <p>包含退货单本身，以及该退货单关联的应收单列表。
 * 业务单据与应收单是一对多的关系，统一用列表展示。
 */
@Schema(description = "管理后台 - ERP 销售退货单详情聚合 VO")
@Data
public class ErpSaleReturnDetailInfoRespVO {

    @Schema(description = "销售退货单")
    private ErpSaleReturnRespVO saleReturn;

    @Schema(description = "关联的应收单列表")
    private List<ErpFinanceReceivableRespVO> receivableList;

}
