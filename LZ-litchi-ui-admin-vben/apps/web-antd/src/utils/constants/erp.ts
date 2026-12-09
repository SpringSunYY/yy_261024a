// ========== ERP - 企业资源计划 ==========

export const ErpBizType = {
  PURCHASE_ORDER: 10,
  PURCHASE_IN: 11,
  PURCHASE_RETURN: 12,
  SALE_ORDER: 20,
  SALE_OUT: 21,
  SALE_RETURN: 22,
};

/** 发货通知单出库状态*/
export const ErpSaleOrderItemsOutStatus = {
  /** 待出库 */
  OUT_STATUS_1: 1,

  /** 部分出库 */
  OUT_STATUS_2: 2,

  /** 完全出库 */
  OUT_STATUS_3: 3,
} as const;

/** 发货通知单退货状态*/
export const ErpSaleOrderItemsReturnStatus = {
  /** 无 */
  RETURN_STATUS_1: 1,

  /** 部分入库 */
  RETURN_STATUS_2: 2,

  /** 完全入库 */
  RETURN_STATUS_3: 3,
} as const;

/**
 * ERP 付款业务类型（付款侧：应付单、付款单）
 *
 * 注意：与 ErpFinanceReceiptBizType 是两套独立的取值，不要混用。
 * - 1 采购订单
 * - 2 采购入库
 * - 3 采购退货
 */
export const ErpFinancePaymentBizType = {
  /** 采购订单 */
  PAYMENT_BIZ_TYPE_1: 1,

  /** 采购入库 */
  PAYMENT_BIZ_TYPE_2: 2,

  /** 采购退货 */
  PAYMENT_BIZ_TYPE_3: 3,
} as const;

/**
 * ERP 收款业务类型（收款侧：应收单、收款单）
 *
 * 注意：与 ErpFinancePaymentBizType 是两套独立的取值，不要混用。
 * - 1 销售订单
 * - 2 销售出库
 * - 3 销售退货
 */
export const ErpFinanceReceiptBizType = {
  /** 销售订单 */
  RECEIPT_BIZ_TYPE_1: 1,

  /** 销售出库 */
  RECEIPT_BIZ_TYPE_2: 2,

  /** 销售退货 */
  RECEIPT_BIZ_TYPE_3: 3,
} as const;

/**
 * 应付单应收单类型
 */
export const ErpFinanceType = {
  /** 其他 */
  OTHER_0: 0,

  /** 尾款 */
  TYPE_1: 1,

  /** 定金 */
  TYPE_2: 2,

  /** 中期款 */
  TYPE_3: 3,

  /** 退款 */
  TYPE_4: 4,
} as const;
