import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace ErpFinanceReceiptApi {
  /** 收款单绑定的应收单 */
  export interface FinanceReceiptReceivable {
    id: number; // 应收单编号
    no?: string; // 应收单号
    bizType?: number; // 业务类型（取应收单绑定的业务类型，未绑定时为空）
    bizNo?: string; // 业务单号
    receiptPrice?: number; // 应收单的应收金额（账单口径）
    totalPrice: number; // 本次收款金额 = 实际应收金额（不可修改）
    actualPrice?: number; // 实际应收金额（应收金额 - 已抵扣定金）
    verificationRemark?: string; // 实际应收金额说明（系统自动生成，如定金抵扣说明）
    remark?: string; // 应收单自己备注（用户填写的）
    type?: number; // 应收类型
    receiptNo?: string; // 对应的收款单号
    isBind?: number; // 是否绑定收款单
    isVerification?: number; // 是否核销
    status?: number; // 审批状态
  }

  /** 收款单信息 */
  export interface FinanceReceipt {
    id?: number; // 收款单编号
    no: string; // 收款单号
    customerId?: number; // 客户编号
    customerName?: string; // 客户名称
    receiptTime: Date; // 收款时间
    totalPrice: number; // 合计金额，单位：元
    discountPrice: number; // 优惠金额
    receiptPrice: number; // 实际收款金额
    status: number; // 状态
    processInstanceId?: string; // 工作流编号
    remark: string; // 备注
    fileUrl?: string; // 附件
    accountId?: number; // 收款账户
    accountName?: string; // 账户名称
    financeUserId?: number; // 财务人员
    financeUserName?: string; // 财务人员姓名
    creator?: string; // 创建人
    creatorName?: string; // 创建人姓名
    receivables?: FinanceReceiptReceivable[]; // 绑定的应收单列表
    bizNo?: string; // 业务单号
  }
}

/** 查询收款单分页 */
export function getFinanceReceiptPage(params: PageParam) {
  return requestClient.get<PageResult<ErpFinanceReceiptApi.FinanceReceipt>>(
    '/erp/finance-receipt/page',
    {
      params,
    },
  );
}

/** 查询收款单详情 */
export function getFinanceReceipt(id: number) {
  return requestClient.get<ErpFinanceReceiptApi.FinanceReceipt>(
    `/erp/finance-receipt/get?id=${id}`,
  );
}

/** 新增收款单 */
export function createFinanceReceipt(
  data: ErpFinanceReceiptApi.FinanceReceipt,
) {
  return requestClient.post('/erp/finance-receipt/create', data);
}

/** 修改收款单 */
export function updateFinanceReceipt(
  data: ErpFinanceReceiptApi.FinanceReceipt,
) {
  return requestClient.put('/erp/finance-receipt/update', data);
}

/** 更新收款单的状态 */
export function updateFinanceReceiptStatus(id: number, status: number) {
  return requestClient.put('/erp/finance-receipt/update-status', null, {
    params: { id, status },
  });
}

/** 提交FinanceReceipt审批 */
export function submitFinanceReceiptAudit(id: number) {
  return requestClient.put('/erp/finance-receipt/submit', null, {
    params: { id },
  });
}

/** 财务收款反审批 */
export function cancelFinanceReceiptAudit(id: number) {
  return requestClient.put('/erp/finance-receipt/cancel-audit', null, {
    params: { id },
  });
}

/** 删除收款单 */
export function deleteFinanceReceipt(ids: number[]) {
  return requestClient.delete('/erp/finance-receipt/delete', {
    params: {
      ids: ids.join(','),
    },
  });
}

/** 导出收款单 Excel */
export function exportFinanceReceipt(params: any) {
  return requestClient.download('/erp/finance-receipt/export-excel', {
    params,
  });
}
