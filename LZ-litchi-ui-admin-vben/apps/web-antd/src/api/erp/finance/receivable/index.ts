import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace FinanceReceivableApi {
  /** 应收单信息 */
  export interface FinanceReceivable {
    id: number; // 编号
    no?: string; // 应收单号
    receiptId?: number; // 收款单编号
    receiptNo?: string; // 对应的收款单号
    isBind?: number; // 是否绑定收款单
    isVerification?: number; // 是否核销
    status?: number; // 审批状态
    processInstanceId?: string; // 工作流编号
    customerId?: number; // 客户编号
    customerName?: string; // 客户名称
    bizType?: number; // 业务类型
    bizId?: number; // 业务编号
    bizNo?: string; // 业务单号
    sourceType?: number; // 来源
    type?: number; // 收款类型
    actualPrice?: number; // 实际应收金额（应收金额 - 已抵扣定金），单位：元
    receiptPrice?: number; // 本次收款（应收金额），单位：元
    actualPriceRemark?: string; // 实际应收金额说明（系统自动生成，如定金抵扣说明）
    fileUrl: string; // 附件
    remark: string; // 备注
    createTime?: string; // 创建时间
  }

  /** 销售订单（简化） */
  export interface SaleOrderInfo {
    id?: number;
    no?: string;
    customerId?: number;
    customerName?: string;
    orderTime?: string;
    totalCount?: number;
    totalPrice?: number;
    receiptPrice?: number;
    unReceiptPrice?: number;
    status?: number;
    remark?: string;
    items?: any[];
  }

  /** 应收单详情聚合信息 */
  export interface FinanceReceivableDetailInfo {
    receivable?: FinanceReceivable;
    order?: SaleOrderInfo;
  }
}

/** 查询应收单分页 */
export function getFinanceReceivablePage(params: PageParam) {
  return requestClient.get<PageResult<FinanceReceivableApi.FinanceReceivable>>(
    '/erp/finance-receivable/page',
    { params },
  );
}

/** 查询应收单详情 */
export function getFinanceReceivable(id: number) {
  return requestClient.get<FinanceReceivableApi.FinanceReceivable>(
    `/erp/finance-receivable/get?id=${id}`,
  );
}

/** 应收单详情聚合信息（应收单 + 对应销售订单） */
export function getFinanceReceivableDetailInfo(id: number) {
  return requestClient.get<FinanceReceivableApi.FinanceReceivableDetailInfo>(
    `/erp/finance-receivable/detail-info?id=${id}`,
  );
}

/** 新增应收单 */
export function createFinanceReceivable(
  data: FinanceReceivableApi.FinanceReceivable,
) {
  return requestClient.post('/erp/finance-receivable/create', data);
}

/** 修改应收单 */
export function updateFinanceReceivable(
  data: FinanceReceivableApi.FinanceReceivable,
) {
  return requestClient.put('/erp/finance-receivable/update', data);
}

/** 删除应收单 */
export function deleteFinanceReceivable(id: number) {
  return requestClient.delete(`/erp/finance-receivable/delete?id=${id}`);
}

/** 批量删除应收单 */
export function deleteFinanceReceivableList(ids: number[]) {
  return requestClient.delete(
    `/erp/finance-receivable/delete-list?ids=${ids.join(',')}`,
  );
}

/** 导出应收单 */
export function exportFinanceReceivable(
  params: FinanceReceivableApi.FinanceReceivable,
) {
  return requestClient.download('/erp/finance-receivable/export-excel', {
    params,
    timeout: 30_000,
  });
}

/** 提交应收单审批 */
export function submitFinanceReceivableAudit(id: number) {
  return requestClient.post(`/erp/finance-receivable/submit-audit?id=${id}`);
}

/** 取消应收单审批 */
export function cancelFinanceReceivableAudit(id: number) {
  return requestClient.put(`/erp/finance-receivable/cancel-audit?id=${id}`);
}

/** 绑定业务单据到应收单 */
export function bindFinanceReceivableBiz(data: {
  bizId: number;
  bizType: number;
  customerId?: number;
  id: number;
}) {
  return requestClient.put('/erp/finance-receivable/bind-biz', data);
}

/** 解绑业务单据 */
export function unbindFinanceReceivableBiz(id: number) {
  return requestClient.put(`/erp/finance-receivable/unbind-biz?id=${id}`);
}

/** 获得未绑定业务的应收单列表 */
export function getFinanceReceivableUnBindList(params: {
  customerId?: number;
  excludeIds?: number[];
  no?: string;
}) {
  return requestClient.get<FinanceReceivableApi.FinanceReceivable[]>(
    '/erp/finance-receivable/unbind-list',
    { params },
  );
}

/** 获得可核销的应收单列表（不传客户编号时返回全部） */
export function getFinanceReceivableVerificationList(params: {
  customerId?: number;
  no?: string;
  receiptId?: number;
}) {
  return requestClient.get<FinanceReceivableApi.FinanceReceivable[]>(
    '/erp/finance-receivable/verification-list',
    { params },
  );
}
