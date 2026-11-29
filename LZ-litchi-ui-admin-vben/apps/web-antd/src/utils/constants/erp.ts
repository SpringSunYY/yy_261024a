// ========== ERP - 企业资源计划 ==========

export const ErpBizType = {
  PURCHASE_ORDER: 10,
  PURCHASE_IN: 11,
  PURCHASE_RETURN: 12,
  SALE_ORDER: 20,
  SALE_OUT: 21,
  SALE_RETURN: 22,
};

/** 发货通知单状态*/
export const ErpSaleOrderItemsStatus = {
  /** 待出库 */
  STATUS_1: 1,

  /** 部分出库 */
  STATUS_2: 2,

  /** 完全出库 */
  STATUS_3: 3,

  /** 待入库 */
  STATUS_4: 4,

  /** 部分入库 */
  STATUS_5: 5,

  /** 完全入库 */
  STATUS_6: 6,
} as const;
