/**
 * 应付单 / 应收单的「业务单据」相关工具
 *
 * 业务类型分为两套独立的字典（与后端枚举保持一致）：
 * - 付款侧 `erp_finance_payment_biz_type`（ErpFinancePaymentBizTypeEnum）
 *   1 采购订单 / 2 采购入库 / 3 采购退货
 * - 收款侧 `erp_finance_receipt_biz_type`（ErpFinanceReceiptBizTypeEnum）
 *   1 销售订单 / 2 销售出库 / 3 销售退货
 *
 * 注意：两套取值都是 1/2/3，但语义不同，不要混用，
 * 否则会出现「销售退货到底该付款还是收款」的误判。
 */
import { getPurchaseIn } from '#/api/erp/purchase/in';
import { getPurchaseOrder } from '#/api/erp/purchase/order';
import { getPurchaseReturn } from '#/api/erp/purchase/return';
import { getSaleOrder } from '#/api/erp/sale/order';
import { getSaleOut } from '#/api/erp/sale/out';
import { getSaleReturn } from '#/api/erp/sale/return';
import {
  ErpFinancePaymentBizType,
  ErpFinanceReceiptBizType,
} from '#/utils/constants/erp';

/** 业务单据归一化后的信息 */
export interface BizDocInfo {
  /** 业务编号 */
  bizId?: number;
  /** 业务单号 */
  bizNo?: string;
  /** 总金额，单位：元 */
  totalPrice?: number;
  /** 本次付款金额，也是本次付款最大金额，单位：元 */
  paymentPrice?: number;
  /** 本次收款金额，也是本次收款最大金额，单位：元 */
  receiptPrice?: number;
  /**
   * 已付/已收金额，单位：元
   *
   * <p>口径：业务单据上已结算的金额。采购侧为订单 / 入库单的已支付金额、
   * 退货单的已退款金额；销售侧为订单 / 出库单的已收款金额、退货单的已退款金额。
   */
  paidPrice?: number;
  /** 供应商编号（采购侧） */
  supplierId?: number;
  /** 客户编号（销售侧） */
  customerId?: number;
}

/** 业务侧：付款侧 / 收款侧 */
export type BizSide = 'payment' | 'receipt';

/**
 * 归一化业务类型
 *
 * 表单里的 I18nSelect 回传的值可能是数字，也可能是字符串：
 * antd Select 的 value 是字符串，而 I18nSelect 在初始 modelValue 为空时
 * 会按 string 回传。若不归一化，switch 的严格比较会全部落空，
 * 导致查询走 default 分支返回空列表。
 *
 * @param bizType 业务类型（对应侧的字典值）
 * @returns 数字类型的业务类型；无效时返回 undefined
 */
export function normalizeBizType(
  bizType: null | number | string | undefined,
): number | undefined {
  if (bizType === undefined || bizType === null || bizType === '') {
    return undefined;
  }
  const value = Number(bizType);
  return Number.isFinite(value) ? value : undefined;
}

/**
 * 从业务单据中提取应付/应收信息
 *
 * @param side 业务侧：payment（采购类单据）/ receipt（销售类单据）
 * @param bizType 业务类型（对应侧的字典值）
 * @param row 业务单据数据
 */
export function extractBizDocInfo(
  side: BizSide,
  bizType: null | number | string | undefined,
  row: Record<string, any> | undefined,
): BizDocInfo {
  if (!row) {
    return {};
  }
  const type = normalizeBizType(bizType);
  const num = (value: any) => {
    const n = Number(value);
    return Number.isFinite(n) ? n : 0;
  };
  const base = {
    bizId: row.id,
    bizNo: row.no,
    totalPrice: num(row.totalPrice),
  };
  console.log('extractBizDocInfo', side, type, row);
  // 付款侧：1 采购订单、2 采购入库、3 采购退货
  if (side === 'payment') {
    switch (type) {
      // 采购订单：定金是订单层面的预付款
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_1: {
        return {
          ...base,
          supplierId: row.supplierId,
          paymentPrice: num(row.unPaymentPrice),
        };
      }
      // 采购入库：金额为入库单净额
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2: {
        return {
          ...base,
          supplierId: row.supplierId,
          paymentPrice: num(row.unPaymentPrice),
        };
      }
      // 采购退货：退款为负数
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3: {
        return {
          ...base,
          totalPrice: -num(row.totalPrice),
          supplierId: row.supplierId,
          paymentPrice: num(row.unRefundPrice),
        };
      }
      default: {
        return base;
      }
    }
  }
  // 收款侧：1 销售订单、2 销售出库、3 销售退货
  switch (type) {
    // 销售订单：定金是订单层面的预收款
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1: {
      return {
        ...base,
        customerId: row.customerId,
        receiptPrice: num(row.unReceiptPrice),
      };
    }
    // 销售出库：金额为出库单净额
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2: {
      console.log('extractBizDocInfo', side, type, row.unReceiptPrice);
      return {
        ...base,
        customerId: row.customerId,
        receiptPrice: num(row.unReceiptPrice),
      };
    }
    // 销售退货：退款为负数
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3: {
      return {
        ...base,
        totalPrice: -num(row.totalPrice),
        customerId: row.customerId,
        receiptPrice: num(row.unRefundPrice),
      };
    }
    default: {
      return base;
    }
  }
}

/**
 * 从业务单据中提取「应付/应收金额」与「已付/已收金额」
 *
 * <p>用于快捷绑定弹窗的只读展示：金额一律取业务单据自身的口径，
 * 退货单为退款场景，因此金额按正数展示（未退金额 = 合计金额 - 已退款金额）。
 *
 * @param side 业务侧：payment（采购类单据）/ receipt（销售类单据）
 * @param bizType 业务类型（对应侧的字典值）
 * @param row 业务单据数据
 */
export function extractBizDocAmounts(
  side: BizSide,
  bizType: null | number | string | undefined,
  row: Record<string, any> | undefined,
): { paidPrice: number; totalPrice: number } {
  if (!row) {
    return { paidPrice: 0, totalPrice: 0 };
  }
  const type = normalizeBizType(bizType);
  console.log('extractBizDocAmounts', side, type, row);
  const num = (value: any) => {
    const n = Number(value);
    return Number.isFinite(n) ? n : 0;
  };
  const totalPrice = num(row.totalPrice);
  // 付款侧：采购订单 / 采购入库 / 采购退货
  if (side === 'payment') {
    switch (type) {
      // 采购订单：已付金额 = 订单上的已付金额（定金已付金额）
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_1:
      // 采购入库：已付金额 = 入库单上的已支付金额
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2: {
        return { paidPrice: num(row.paymentPrice), totalPrice };
      }
      // 采购退货：已付金额 = 退货单上的已退款金额
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3: {
        return { paidPrice: num(row.refundPrice), totalPrice };
      }
      default: {
        return { paidPrice: 0, totalPrice };
      }
    }
  }
  // 收款侧：销售订单 / 销售出库 / 销售退货
  switch (type) {
    // 销售订单：已收金额 = 订单上的已收款金额
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1:
    // 销售出库：已收金额 = 出库单上的已收款金额
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2: {
      return { paidPrice: num(row.receiptPrice), totalPrice };
    }
    // 销售退货：已收金额 = 退货单上的已退款金额
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3: {
      return { paidPrice: num(row.refundPrice), totalPrice };
    }
    default: {
      return { paidPrice: 0, totalPrice };
    }
  }
}

/**
 * 回查业务单据详情（最新数据）
 *
 * <p>列表页拿到的数据可能已经过期（例如用户在别处修改过金额），
 * 因此快捷新增 / 快捷绑定时，必须按编号回查后端详情，保证写入的是最新金额。
 *
 * @param side 业务侧：payment（采购类单据）/ receipt（销售类单据）
 * @param bizType 业务类型（对应侧的字典值）
 * @param bizId 业务单据编号
 */
export async function fetchBizDocDetail(
  side: BizSide,
  bizType: null | number | string | undefined,
  bizId: number,
): Promise<Record<string, any> | undefined> {
  const type = normalizeBizType(bizType);
  if (!type || !bizId) {
    return undefined;
  }
  if (side === 'payment') {
    switch (type) {
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_1: {
        return await getPurchaseOrder(bizId);
      }
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2: {
        return await getPurchaseIn(bizId);
      }
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3: {
        return await getPurchaseReturn(bizId);
      }
      default: {
        return undefined;
      }
    }
  }
  switch (type) {
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1: {
      return await getSaleOrder(bizId);
    }
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2: {
      return await getSaleOut(bizId);
    }
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3: {
      return await getSaleReturn(bizId);
    }
    default: {
      return undefined;
    }
  }
}
