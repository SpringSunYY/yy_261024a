import type { PageParam, PageResult } from '@vben/request';
import type { Dayjs } from 'dayjs';

import { requestClient } from '#/api/request';

export namespace SaleOrderItemsApi {
  /** 发货通知单信息 */
  export interface SaleOrderItems {
    id: number; // 编号
    status?: number; // 出库状态
    crmContractId?: number; // CRM 合同编号
    orderId?: number; // 销售订单编号
    productId?: number; // 产品编号
    productUnitId?: number; // 产品单位单位
    productPrice: number; // 产品单价
    count?: number; // 数量
    totalPrice: number; // 总价
    taxPercent: number; // 税率，百分比
    taxPrice: number; // 税额，单位：元
    remark: string; // 备注
    outCount?: number; // 销售出库数量
    returnCount?: number; // 销售退货数量
  }
}

/** 查询发货通知单分页 */
export function getSaleOrderItemsPage(params: PageParam) {
  return requestClient.get<PageResult<SaleOrderItemsApi.SaleOrderItems>>('/erp/sale-order-items/page', { params });
}

/** 查询发货通知单详情 */
export function getSaleOrderItems(id: number) {
  return requestClient.get<SaleOrderItemsApi.SaleOrderItems>(`/erp/sale-order-items/get?id=${id}`);
}

/** 新增发货通知单 */
export function createSaleOrderItems(data: SaleOrderItemsApi.SaleOrderItems) {
  return requestClient.post('/erp/sale-order-items/create', data);
}

/** 修改发货通知单 */
export function updateSaleOrderItems(data: SaleOrderItemsApi.SaleOrderItems) {
  return requestClient.put('/erp/sale-order-items/update', data);
}

/** 删除发货通知单 */
export function deleteSaleOrderItems(id: number) {
  return requestClient.delete(`/erp/sale-order-items/delete?id=${id}`);
}

/** 批量删除发货通知单 */
export function deleteSaleOrderItemsList(ids: number[]) {
  return requestClient.delete(`/erp/sale-order-items/delete-list?ids=${ids.join(',')}`)
}

/** 导出发货通知单 */
export function exportSaleOrderItems(params: SaleOrderItemsApi.SaleOrderItems) {
  return requestClient.download('/erp/sale-order-items/export-excel',
          {
            params,
            timeout:300_00
          });
}