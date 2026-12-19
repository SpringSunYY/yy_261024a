import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace ErpPurchaseOrderApi {
  /** 采购订单项信息 */
  export interface PurchaseOrderItem {
    id?: number; // 订单项编号
    seq?: number;
    orderId?: number; // 采购订单编号
    productId?: number; // 产品编号
    productName?: string; // 产品名称
    productBarCode?: string; // 产品条码
    productUnitId?: number; // 产品单位编号
    productUnitName?: string; // 产品单位名称
    productPrice?: number; // 产品单价，单位：元
    totalProductPrice?: number; // 产品总价，单位：元
    count?: number; // 数量
    totalPrice?: number; // 总价，单位：元
    taxPercent?: number; // 税率，百分比
    taxPrice?: number; // 税额，单位：元
    totalTaxPrice?: number; // 含税总价，单位：元
    remark?: string; // 备注
    stockCount?: number; // 库存数量（显示字段）
  }

  /** 采购订单信息 */
  export interface PurchaseOrder {
    id?: number; // 订单工单编号
    no?: string; // 采购订单号
    saleOrderId?: number; // 销售订单编号
    saleOrderNo?: string; // 销售订单号
    supplierId?: number; // 供应商编号
    supplierName?: string; // 供应商名称
    orderTime?: Date | string; // 订单时间
    totalCount?: number; // 合计数量
    totalPrice?: number; // 合计金额，单位：元
    totalProductPrice?: number; // 产品金额，单位：元
    discountPercent?: number; // 优惠率，百分比
    discountPrice?: number; // 优惠金额，单位：元
    depositPrice?: number; // 定金金额，单位：元
    paymentPrice?: number; // 累计已付金额，单位：元
    accountId?: number; // 结算账户编号
    status?: number; // 状态
    processInstanceId?: string; // 工作流编号
    remark?: string; // 备注
    fileUrl?: string; // 附件地址
    inCount?: number; // 采购入库数量
    count?: number; // 数量
    returnCount?: number; // 采购退货数量
    inStatus?: number; // 入库状态
    returnStatus?: number; // 退货状态
    productNames?: string; // 产品名称列表
    creatorName?: string; // 创建人名称
    createTime?: Date; // 创建时间
    items?: PurchaseOrderItem[]; // 订单项列表
  }

  /** 应付单（简化） */
  export interface Payable {
    id?: number;
    no?: string;
    supplierId?: number;
    supplierName?: string;
    bizType?: number;
    bizId?: number;
    bizNo?: string;
    type?: number;
    actualPrice?: number;
    paymentPrice?: number;
    paymentNo?: string;
    status?: number;
    remark?: string;
  }

  /** 入库单详情（含应付单） */
  export interface PurchaseInDetailInfo {
    in?: any;
    payableList?: Payable[];
  }

  /** 退货单详情（含应付单） */
  export interface PurchaseReturnDetailInfo {
    purchaseReturn?: any;
    payableList?: Payable[];
  }

  /** 采购订单详情聚合信息 */
  export interface PurchaseOrderDetailInfo {
    order?: PurchaseOrder;
    inList?: PurchaseInDetailInfo[];
    returnList?: PurchaseReturnDetailInfo[];
    payableList?: Payable[];
  }
}

/** 查询采购订单分页 */
export function getPurchaseOrderPage(params: PageParam) {
  return requestClient.get<PageResult<ErpPurchaseOrderApi.PurchaseOrder>>(
    '/erp/purchase-order/page',
    { params },
  );
}

/** 查询采购订单详情 */
export function getPurchaseOrder(id: number) {
  return requestClient.get<ErpPurchaseOrderApi.PurchaseOrder>(
    `/erp/purchase-order/get?id=${id}`,
  );
}

/** 采购订单详情聚合信息（订单、入库单、退货单、应付单） */
export function getPurchaseOrderDetailInfo(id: number) {
  return requestClient.get<ErpPurchaseOrderApi.PurchaseOrderDetailInfo>(
    `/erp/purchase-order/detail-info?id=${id}`,
  );
}

/** 新增采购订单 */
export function createPurchaseOrder(data: ErpPurchaseOrderApi.PurchaseOrder) {
  return requestClient.post('/erp/purchase-order/create', data);
}

/** 修改采购订单 */
export function updatePurchaseOrder(data: ErpPurchaseOrderApi.PurchaseOrder) {
  return requestClient.put('/erp/purchase-order/update', data);
}

/** 更新采购订单的状态 */
export function updatePurchaseOrderStatus(id: number, status: number) {
  return requestClient.put('/erp/purchase-order/update-status', null, {
    params: { id, status },
  });
}

/** 提交PurchaseOrder审批 */
export function submitPurchaseOrderAudit(id: number) {
  return requestClient.put('/erp/purchase-order/submit', null, {
    params: { id },
  });
}

/** 采购订单反审批 */
export function cancelPurchaseOrderAudit(id: number) {
  return requestClient.put('/erp/purchase-order/cancel-audit', null, {
    params: { id },
  });
}

/** 删除采购订单 */
export function deletePurchaseOrder(ids: number[]) {
  return requestClient.delete('/erp/purchase-order/delete', {
    params: { ids: ids.join(',') },
  });
}

/** 导出采购订单 Excel */
export function exportPurchaseOrder(params: any) {
  return requestClient.download('/erp/purchase-order/export-excel', { params });
}
