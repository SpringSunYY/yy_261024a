import type { PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace SaleOrderItemsApi {
  /** 发货通知单信息 */
  export interface SaleOrderItems {
    id: number; // 编号
    status?: number; // 状态（与销售订单审核状态一致）
    outStatus?: number; // 出库状态
    returnStatus?: number; // 退货状态
    crmContractId?: number; // CRM 合同编号
    crmContractNo?: string; // CRM 合同号
    orderId?: number; // 销售订单编号
    orderNo?: string; // 销售订单号
    productId?: number; // 产品编号
    productName?: string; // 产品名称
    productBarCode?: string; // 产品条码
    productUnitId?: number; // 产品单位单位
    productUnitName?: string; // 产品单位名称
    productPrice: number; // 产品单价
    count?: number; // 数量
    totalPrice: number; // 总价
    taxPercent: number; // 税率，百分比
    taxPrice: number; // 税额，单位：元
    remark: string; // 备注
    outCount?: number; // 销售出库数量
    returnCount?: number; // 销售退货数量
  }

  /** 发货通知单分页 Request */
  export interface SaleOrderItemsPageReq {
    pageNo?: number;
    pageSize?: number;
    status?: number;
    /** 出库状态（多选，IN 查询） */
    outStatus?: number[];
    /** 退货状态（多选，IN 查询） */
    returnStatus?: number[];
    crmContractId?: number;
    remark?: string;
    outCount?: number[];
    returnCount?: number[];
    createTime?: string[];
  }
}

/** 查询发货通知单分页 */
export function getSaleOrderItemsPage(
  params: SaleOrderItemsApi.SaleOrderItemsPageReq,
) {
  return requestClient.get<PageResult<SaleOrderItemsApi.SaleOrderItems>>(
    '/erp/sale-order-items/page',
    { params },
  );
}

/** 查询发货通知单详情 */
export function getSaleOrderItems(id: number) {
  return requestClient.get<SaleOrderItemsApi.SaleOrderItems>(
    `/erp/sale-order-items/get?id=${id}`,
  );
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
  return requestClient.delete(
    `/erp/sale-order-items/delete-list?ids=${ids.join(',')}`,
  );
}

/** 导出发货通知单 */
export function exportSaleOrderItems(
  params: SaleOrderItemsApi.SaleOrderItemsPageReq,
) {
  return requestClient.download('/erp/sale-order-items/export-excel', {
    params,
    timeout: 30_000,
  });
}

/** 按销售订单查询条件导出销售订单明细（在销售订单列表页使用） */
export function exportSaleOrderItemsBySaleOrder(params: any) {
  return requestClient.download('/erp/sale-order/export-items-excel', {
    params,
    timeout: 30_000,
  });
}
