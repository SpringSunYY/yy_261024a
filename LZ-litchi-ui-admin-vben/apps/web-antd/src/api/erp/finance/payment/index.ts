import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace ErpFinancePaymentApi {
  /** 付款单绑定的应付单 */
  export interface FinancePaymentPayable {
    id: number; // 应付单编号
    no?: string; // 应付单号
    bizType?: number; // 业务类型（取应付单绑定的业务类型，未绑定时为空）
    bizNo?: string; // 业务单号
    bizTotalPrice?: number; // 应付单的应付金额（账单口径）
    totalPrice: number; // 本次付款金额 = 实际应付金额（不可修改）
    actualPrice?: number; // 实际应付金额（应付金额 - 已抵扣定金）
    verificationRemark?: string; // 实际应付金额说明（系统自动生成，如定金抵扣说明）
    remark?: string; // 应付单自己备注（用户填写的）
    type?: number; // 应付类型
    paymentPrice?: number; // 应付金额（账单口径）
    paymentNo?: string; // 对应的付款单号
    isBind?: number; // 是否绑定付款单
    isVerification?: number; // 是否核销
    status?: number; // 审批状态
  }

  /** 付款单信息 */
  export interface FinancePayment {
    id?: number; // 付款单编号
    no: string; // 付款单号
    supplierId?: number; // 供应商编号
    supplierName?: string; // 供应商名称
    paymentTime?: Date; // 付款时间
    totalPrice: number; // 合计金额，单位：元
    discountPrice: number; // 优惠金额
    paymentPrice: number; // 实际付款金额
    status: number; // 状态
    processInstanceId?: string; // 工作流编号
    remark: string; // 备注
    fileUrl?: string; // 附件
    accountId?: number; // 付款账户
    accountName?: string; // 账户名称
    financeUserId?: number; // 财务人员
    financeUserName?: string; // 财务人员姓名
    creator?: string; // 创建人
    creatorName?: string; // 创建人姓名
    payables?: FinancePaymentPayable[]; // 绑定的应付单列表
    bizNo?: string; // 业务单号
  }
}

/** 查询付款单分页 */
export function getFinancePaymentPage(params: PageParam) {
  return requestClient.get<PageResult<ErpFinancePaymentApi.FinancePayment>>(
    '/erp/finance-payment/page',
    {
      params,
    },
  );
}

/** 查询付款单详情 */
export function getFinancePayment(id: number) {
  return requestClient.get<ErpFinancePaymentApi.FinancePayment>(
    `/erp/finance-payment/get?id=${id}`,
  );
}

/** 新增付款单 */
export function createFinancePayment(
  data: ErpFinancePaymentApi.FinancePayment,
) {
  return requestClient.post('/erp/finance-payment/create', data);
}

/** 修改付款单 */
export function updateFinancePayment(
  data: ErpFinancePaymentApi.FinancePayment,
) {
  return requestClient.put('/erp/finance-payment/update', data);
}

/** 更新付款单的状态 */
export function updateFinancePaymentStatus(id: number, status: number) {
  return requestClient.put('/erp/finance-payment/update-status', null, {
    params: { id, status },
  });
}

/** 提交FinancePayment审批 */
export function submitFinancePaymentAudit(id: number) {
  return requestClient.put('/erp/finance-payment/submit', null, {
    params: { id },
  });
}

/** 财务付款反审批 */
export function cancelFinancePaymentAudit(id: number) {
  return requestClient.put('/erp/finance-payment/cancel-audit', null, {
    params: { id },
  });
}

/** 删除付款单 */
export function deleteFinancePayment(ids: number[]) {
  return requestClient.delete('/erp/finance-payment/delete', {
    params: {
      ids: ids.join(','),
    },
  });
}

/** 导出付款单 Excel */
export function exportFinancePayment(params: any) {
  return requestClient.download('/erp/finance-payment/export-excel', {
    params,
  });
}
