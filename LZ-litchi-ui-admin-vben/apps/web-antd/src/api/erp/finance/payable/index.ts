import type { PageParam, PageResult } from '@vben/request';
import type { Dayjs } from 'dayjs';

import { requestClient } from '#/api/request';

export namespace FinancePayableApi {
  /** 应付单信息 */
  export interface FinancePayable {
    id: number; // 编号
    no?: string; // 应付单号
    paymentId: number; // 付款单号
    isVerification?: number; // 是否核销
    supplierId?: number; // 供应商编号
    bizType?: number; // 业务类型
    bizId?: number; // 业务编号
    type?: number; // 应付类型
    totalPrice?: number; // 应付总额
    fileUrl: string; // 附件
    remark: string; // 备注
  }
}

/** 查询应付单分页 */
export function getFinancePayablePage(params: PageParam) {
  return requestClient.get<PageResult<FinancePayableApi.FinancePayable>>('/erp/finance-payable/page', { params });
}

/** 查询应付单详情 */
export function getFinancePayable(id: number) {
  return requestClient.get<FinancePayableApi.FinancePayable>(`/erp/finance-payable/get?id=${id}`);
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
  return requestClient.delete(`/erp/finance-payable/delete-list?ids=${ids.join(',')}`)
}

/** 导出应付单 */
export function exportFinancePayable(params: FinancePayableApi.FinancePayable) {
  return requestClient.download('/erp/finance-payable/export-excel',
          {
            params,
            timeout:300_00
          });
}