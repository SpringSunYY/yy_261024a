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
