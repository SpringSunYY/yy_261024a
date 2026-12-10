import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace FinancePayableApi {
  /** 应付单信息 */
  export interface FinancePayable {
    id: number; // 编号
    no?: string; // 应付单号
    paymentId?: number; // 付款单号
    paymentNo?: string; // 对应的付款单号
    isBind?: number; // 是否绑定付款单
    isVerification?: number; // 是否核销
    status?: number; // 审批状态
    processInstanceId?: string; // 工作流编号
    supplierId?: number; // 供应商编号
    supplierName?: string; // 供应商名称
    bizType?: number; // 业务类型
    bizId?: number; // 业务编号
    bizNo?: string; // 业务单号
    sourceType?: number; // 来源
    type?: number; // 应付类型
    actualPrice?: number; // 实际应付金额（应付金额 - 已抵扣定金），单位：元
    paymentPrice?: number; // 本次付款（应付金额），单位：元
    actualPriceRemark?: string; // 实际应付金额说明（系统自动生成，如定金抵扣说明）
    fileUrl: string; // 附件
    remark: string; // 备注（用户自己填写的）
    createTime?: string; // 创建时间
  }

  /** 采购订单（简化） */
  export interface PurchaseOrderInfo {
    id?: number;
    no?: string;
    supplierId?: number;
    supplierName?: string;
    orderTime?: string;
    totalCount?: number;
    totalPrice?: number;
    paymentPrice?: number;
    unPaymentPrice?: number;
    status?: number;
    remark?: string;
    items?: any[];
  }

  /** 应付单详情聚合信息 */
  export interface FinancePayableDetailInfo {
    payable?: FinancePayable;
    order?: PurchaseOrderInfo;
  }
}

/** 查询应付单分页 */
export function getFinancePayablePage(params: PageParam) {
  return requestClient.get<PageResult<FinancePayableApi.FinancePayable>>(
    '/erp/finance-payable/page',
    { params },
  );
}

/** 查询应付单详情 */
export function getFinancePayable(id: number) {
  return requestClient.get<FinancePayableApi.FinancePayable>(
    `/erp/finance-payable/get?id=${id}`,
  );
}

/** 应付单详情聚合信息（应付单 + 对应采购订单） */
export function getFinancePayableDetailInfo(id: number) {
  return requestClient.get<FinancePayableApi.FinancePayableDetailInfo>(
    `/erp/finance-payable/detail-info?id=${id}`,
  );
}

/** 新增应付单 */
export function createFinancePayable(data: FinancePayableApi.FinancePayable) {
  return requestClient.post('/erp/finance-payable/create', data);
}

/** 修改应付单 */
export function updateFinancePayable(data: FinancePayableApi.FinancePayable) {
  return requestClient.put('/erp/finance-payable/update', data);
}

/** 删除应付单 */
export function deleteFinancePayable(id: number) {
  return requestClient.delete(`/erp/finance-payable/delete?id=${id}`);
}

/** 批量删除应付单 */
export function deleteFinancePayableList(ids: number[]) {
  return requestClient.delete(
    `/erp/finance-payable/delete-list?ids=${ids.join(',')}`,
  );
}

/** 导出应付单 */
export function exportFinancePayable(params: FinancePayableApi.FinancePayable) {
  return requestClient.download('/erp/finance-payable/export-excel', {
    params,
    timeout: 30_000,
  });
}

/** 提交应付单审批 */
export function submitFinancePayableAudit(id: number) {
  return requestClient.post(`/erp/finance-payable/submit-audit?id=${id}`);
}

/** 取消应付单审批 */
export function cancelFinancePayableAudit(id: number) {
  return requestClient.put(`/erp/finance-payable/cancel-audit?id=${id}`);
}

/** 绑定业务单据到应付单 */
export function bindFinancePayableBiz(data: {
  bizId: number;
  bizType: number;
  id: number;
  supplierId?: number;
}) {
  return requestClient.put('/erp/finance-payable/bind-biz', data);
}

/** 解绑业务单据 */
export function unbindFinancePayableBiz(id: number) {
  return requestClient.put(`/erp/finance-payable/unbind-biz?id=${id}`);
}

/** 获得未绑定业务的应付单列表 */
export function getFinancePayableUnBindList(params: {
  excludeIds?: number[];
  no?: string;
  supplierId?: number;
}) {
  return requestClient.get<FinancePayableApi.FinancePayable[]>(
    '/erp/finance-payable/unbind-list',
    { params },
  );
}

/** 获得可核销的应付单列表（不传供应商编号时返回全部） */
export function getFinancePayableVerificationList(params: {
  no?: string;
  paymentId?: number;
  supplierId?: number;
}) {
  return requestClient.get<FinancePayableApi.FinancePayable[]>(
    '/erp/finance-payable/verification-list',
    { params },
  );
}
