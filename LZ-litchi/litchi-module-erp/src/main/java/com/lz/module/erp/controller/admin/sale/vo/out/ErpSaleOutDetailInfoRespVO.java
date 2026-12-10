package com.lz.module.erp.controller.admin.sale.vo.out;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 销售出库单详情聚合 VO
 *
 * <p>包含出库单本身，以及该出库单关联的应收单列表。
 * 业务单据与应收单是一对多的关系，统一用列表展示。
 */
@Schema(description = "管理后台 - ERP 销售出库单详情聚合 VO")
@Data
public class ErpSaleOutDetailInfoRespVO {

    @Schema(description = "销售出库单")
    private ErpSaleOutRespVO out;

    @Schema(description = "关联的应收单列表")
    private List<ErpFinanceReceivableRespVO> receivableList;

}
