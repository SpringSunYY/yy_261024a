package com.lz.module.erp.enums;

/**
 * ERP 审批流程定义 Key 常量
 *
 * <p>每个单据类型对应一个 BPM 流程定义，审批人在 BPM 流程模型中配置。
 *
 * @author YY
 */
public interface ErpAuditConstants {

    /**
     * erp  草稿
     */
    Integer DRAFT = 0;

    /**
     * erp 审批 BPM 审批
     */
    Integer PROCESS = 1; // 审批中
    Integer APPROVE = 2; // 审核通过
    Integer REJECT = 3; // 审核不通过
    Integer CANCEL = 4; // 已取消
    Integer RETURN = 5; // 退回

    /**
     * 销售订单审批流程
     *
     * <p>注意：销售订单与合同一体化，其审批统一走 CRM 合同的审批流程
     * （{@code crm-contract-audit}），因此本常量仅作预留，
     * 当前不会创建该流程的流程实例。
     */
    String SALE_ORDER = "erp-sale-order-audit";

    /**
     * 销售出库审批流程
     */
    String SALE_OUT = "erp-sale-out-audit";

    /**
     * 销售退货审批流程
     */
    String SALE_RETURN = "erp-sale-return-audit";

    /**
     * 采购订单审批流程
     */
    String PURCHASE_ORDER = "erp-purchase-order-audit";

    /**
     * 采购入库审批流程
     */
    String PURCHASE_IN = "erp-purchase-in-audit";

    /**
     * 采购退货审批流程
     */
    String PURCHASE_RETURN = "erp-purchase-return-audit";

    /**
     * 库存入库审批流程
     */
    String STOCK_IN = "erp-stock-in-audit";

    /**
     * 库存出库审批流程
     */
    String STOCK_OUT = "erp-stock-out-audit";

    /**
     * 库存调拨审批流程
     */
    String STOCK_MOVE = "erp-stock-move-audit";

    /**
     * 库存盘点审批流程
     */
    String STOCK_CHECK = "erp-stock-check-audit";

    /**
     * 财务收款审批流程
     */
    String FINANCE_RECEIPT = "erp-finance-receipt-audit";

    /**
     * 财务付款审批流程
     */
    String FINANCE_PAYMENT = "erp-finance-payment-audit";

}
