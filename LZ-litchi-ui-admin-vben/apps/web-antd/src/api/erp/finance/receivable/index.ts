import type { PageParam, PageResult } from '@vben/request';
import type { Dayjs } from 'dayjs';

import { requestClient } from '#/api/request';

export namespace FinanceReceivableApi {
  /** 应收单信息 */
  export interface FinanceReceivable {
    id: number; // 编号
    no?: string; // 应收单号
    receiptId: number; // 收款单编号
    customerId?: number; // 客户编号
    bizType?: number; // 业务类型
    bizId?: number; // 业务编号
    sourceType?: number; // 来源
    type?: number; // 收款类型
    totalPrice?: number; // 应收总额
    fileUrl: string; // 附件
    remark: string; // 备注
  }
}

/** 查询应收单分页 */
export function getFinanceReceivablePage(params: PageParam) {
  return requestClient.get<PageResult<FinanceReceivableApi.FinanceReceivable>>('/erp/finance-receivable/page', { params });
}

/** 查询应收单详情 */
export function getFinanceReceivable(id: number) {
  return requestClient.get<FinanceReceivableApi.FinanceReceivable>(`/erp/finance-receivable/get?id=${id}`);
}

/** 新增应收单 */
export function createFinanceReceivable(data: FinanceReceivableApi.FinanceReceivable) {
  return requestClient.post('/erp/finance-receivable/create', data);
}

/** 修改应收单 */
export function updateFinanceReceivable(data: FinanceReceivableApi.FinanceReceivable) {
  return requestClient.put('/erp/finance-receivable/update', data);
}

/** 删除应收单 */
export function deleteFinanceReceivable(id: number) {
  return requestClient.delete(`/erp/finance-receivable/delete?id=${id}`);
}

/** 批量删除应收单 */
export function deleteFinanceReceivableList(ids: number[]) {
  return requestClient.delete(`/erp/finance-receivable/delete-list?ids=${ids.join(',')}`)
}

/** 导出应收单 */
export function exportFinanceReceivable(params: FinanceReceivableApi.FinanceReceivable) {
  return requestClient.download('/erp/finance-receivable/export-excel',
          {
            params,
            timeout:300_00
          });
}