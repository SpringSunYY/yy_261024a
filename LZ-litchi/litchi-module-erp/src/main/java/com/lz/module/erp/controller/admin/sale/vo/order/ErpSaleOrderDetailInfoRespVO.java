package com.lz.module.erp.controller.admin.sale.vo.order;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnDetailInfoRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 销售订单详情聚合 VO
 *
 * <p>包含：销售订单、发货通知单（订单项）、关联的销售出库单、销售退货单，
 * 以及订单本身关联的应收单。
 *
 * <p>销售订单与出库单、退货单是一对多关系；出库单、退货单与应收单同样是一对多关系。
 */
@Schema(description = "管理后台 - ERP 销售订单详情聚合 VO")
@Data
public class ErpSaleOrderDetailInfoRespVO {

    @Schema(description = "销售订单")
    private ErpSaleOrderRespVO order;

    @Schema(description = "发货通知单（订单项）列表")
    private List<ErpSaleOrderItemsRespVO> items;

    @Schema(description = "关联的销售出库单列表（含各自的应收单）")
    private List<ErpSaleOutDetailInfoRespVO> outList;

    @Schema(description = "关联的销售退货单列表（含各自的应收单）")
    private List<ErpSaleReturnDetailInfoRespVO> returnList;

    @Schema(description = "订单本身关联的应收单列表")
    private List<ErpFinanceReceivableRespVO> receivableList;

}
