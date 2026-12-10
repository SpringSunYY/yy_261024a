import type { PageParam, PageResult } from '@vben/request';

import { requestClient } from '#/api/request';

export namespace ErpSaleOrderApi {
  /** 销售订单项 */
  export interface SaleOrderItem {
    id?: number; // 订单项编号
    seq?: number;
    crmContractId?: number; // CRM 合同编号
    orderId?: number; // 销售订单编号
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
    outCount?: number; // 销售出库数量
    returnCount?: number; // 销售退货数量
  }

  /** 销售订单信息 */
  export interface SaleOrder {
    id?: number; // 订单工单编号
    no: string; // 销售订单号
    crmContractId?: number; // CRM 合同编号
    crmContractNo?: string; // CRM 合同号
    crmContractName?: string; // CRM 合同名称
    crmContractProcessInstanceId?: string; // CRM 合同工作流编号
    customerId: number; // 客户编号（CRM 客户）
    customerName?: string; // 客户名称
    accountId?: number; // 收款账户编号
    saleUserId?: number; // 销售员编号
    orderTime: Date; // 订单时间
    totalCount: number; // 合计数量
    totalPrice: number; // 合计金额，单位：元
    status: number; // 状态
    processInstanceId?: string; // 工作流编号
    remark: string; // 备注
    outCount: number; // 销售出库数量
    fileUrl?: string; // 附件地址
    inCount?: number; // 采购入库数量
    returnCount: number; // 销售退货数量
    totalProductPrice?: number; // 产品金额，单位：元
    discountPercent?: number; // 优惠率，百分比
    discountPrice?: number; // 优惠金额，单位：元
    depositPrice?: number; // 定金金额，单位：元
    receiptPrice?: number; // 累计已收金额，单位：元
    totalTaxPrice?: number; // 合计税额，单位：元
    creator?: string; // 创建人
    creatorName?: string; // 创建人名称
    items?: SaleOrderItem[]; // 销售订单产品明细列表
  }

  /** 应收单（简化） */
  export interface Receivable {
    id?: number;
    no?: string;
    customerId?: number;
    customerName?: string;
    bizType?: number;
    bizId?: number;
    bizNo?: string;
    type?: number;
    actualPrice?: number;
    receiptPrice?: number;
    receiptNo?: string;
    status?: number;
    remark?: string;
  }

  /** 出库单详情（含应收单） */
  export interface SaleOutDetailInfo {
    out?: any;
    receivableList?: Receivable[];
  }

  /** 退货单详情（含应收单） */
  export interface SaleReturnDetailInfo {
    saleReturn?: any;
    receivableList?: Receivable[];
  }

  /** 销售订单详情聚合信息 */
  export interface SaleOrderDetailInfo {
    order?: SaleOrder;
    items?: SaleOrderItem[];
    outList?: SaleOutDetailInfo[];
    returnList?: SaleReturnDetailInfo[];
    receivableList?: Receivable[];
  }
}

/** 查询销售订单分页 */
export function getSaleOrderPage(params: PageParam) {
  return requestClient.get<PageResult<ErpSaleOrderApi.SaleOrder>>(
    '/erp/sale-order/page',
    { params },
  );
}

/** 查询销售订单详情 */
export function getSaleOrder(id: number) {
  return requestClient.get<ErpSaleOrderApi.SaleOrder>(
    `/erp/sale-order/get?id=${id}`,
  );
}

/** 销售订单详情聚合信息（订单、订单项、出库单、退货单、应收单） */
export function getSaleOrderDetailInfo(id: number) {
  return requestClient.get<ErpSaleOrderApi.SaleOrderDetailInfo>(
    `/erp/sale-order/detail-info?id=${id}`,
  );
}

/** 查询销售订单项列表 */
export function getSaleOrderItemListByOrderId(orderId: number) {
  return requestClient.get<ErpSaleOrderApi.SaleOrderItem[]>(
    `/erp/sale-order/item/list-by-order-id?orderId=${orderId}`,
  );
}

/** 新增销售订单 */
export function createSaleOrder(data: ErpSaleOrderApi.SaleOrder) {
  return requestClient.post('/erp/sale-order/create', data);
}

/** 修改销售订单 */
export function updateSaleOrder(data: ErpSaleOrderApi.SaleOrder) {
  return requestClient.put('/erp/sale-order/update', data);
}

/**
 * 新增销售订单（同时创建 CRM 合同）
 *
 * 合同与销售订单为「同时创建、同时修改」的一体化数据，
 * 因此新增/修改销售订单时，会同时维护对应的 CRM 合同。
 */
export function createSaleOrderWithContract(data: ErpSaleOrderApi.SaleOrder) {
  return requestClient.post('/erp/sale-order/create-with-contract', data);
}

/** 修改销售订单（同时更新 CRM 合同） */
export function updateSaleOrderWithContract(data: ErpSaleOrderApi.SaleOrder) {
  return requestClient.put('/erp/sale-order/update-with-contract', data);
}

/**
 * 提交销售订单审批
 *
 * 销售订单与 CRM 合同共用同一套审批状态与流程：
 * 这里直接调用合同的提交审批接口，而不是销售订单自己的 BPM 流程。
 */
export function submitSaleOrder(row: ErpSaleOrderApi.SaleOrder) {
  if (!row.crmContractId) {
    throw new Error('销售订单未关联 CRM 合同，无法提交审批');
  }
  return requestClient.put(`/crm/contract/submit?id=${row.crmContractId}`);
}

/**
 * 销售订单反审批
 *
 * 直接调用合同反审批接口，合同侧会校验关联销售订单是否已出库/退货，
 * 反审批成功后同步销售订单状态回「未提交」。
 */
export function cancelSaleOrderAudit(row: ErpSaleOrderApi.SaleOrder) {
  if (!row.crmContractId) {
    throw new Error('销售订单未关联 CRM 合同，无法反审批');
  }
  return requestClient.put(
    `/crm/contract/cancel-audit?id=${row.crmContractId}`,
  );
}

/** 删除销售订单 */
export function deleteSaleOrder(ids: number[]) {
  return requestClient.delete('/erp/sale-order/delete', {
    params: { ids: ids.join(',') },
  });
}

/** 导出销售订单 Excel */
export function exportSaleOrder(params: any) {
  return requestClient.download('/erp/sale-order/export-excel', { params });
}
