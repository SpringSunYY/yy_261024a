import type { PageParam, PageResult } from '@vben/request';

import type { CrmPermissionApi } from '#/api/crm/permission';

import { requestClient } from '#/api/request';

export namespace CrmContractApi {
  /**
   * 合同产品信息
   *
   * 合同与 ERP 销售订单项（erp_sale_order_items）共用，
   * 使用 ERP 产品（erp_product）。
   */
  export interface ContractProduct {
    id: number;
    productId: number;
    productName: string;
    productBarCode: string;
    productUnitId: number;
    productUnitName: string;
    productPrice: number;
    count: number;
    totalPrice: number;
    taxPercent: number;
    taxPrice: number;
    remark?: string;
    outCount?: number;
    returnCount?: number;
  }

  /** 合同信息 */
  export interface Contract {
    id: number;
    name: string;
    no: string;
    erpSaleOrderId?: number;
    customerId: number;
    customerName?: string;
    businessId: number;
    businessName: string;
    contactLastTime: Date;
    ownerUserId: number;
    ownerUserName?: string;
    ownerUserDeptName?: string;
    processInstanceId: number;
    auditStatus: number;
    orderDate: Date;
    startTime: Date;
    endTime: Date;
    totalProductPrice: number;
    discountPercent: number;
    totalPrice: number;
    totalReceivablePrice: number;
    totalUnReceivablePrice: number;
    signContactId: number;
    signContactName?: string;
    signUserId: number;
    signUserName: string;
    remark: string;
    createTime?: Date;
    creator: string;
    creatorName: string;
    updateTime?: Date;
    products?: ContractProduct[];
    contactName?: string;
    // ========== ERP 销售订单相关 ==========
    saleUserId?: number; // 销售员编号
    accountId?: number; // 结算账户编号
    depositPrice?: number; // 定金金额，单位：元
    fileUrl?: string; // 附件地址
    erpSaleOrderNo?: string; // ERP 销售订单号
  }

  /** 合同关联销售订单的订单项 */
  export interface ContractSaleOrderItem {
    id: number;
    orderId?: number;
    productId: number;
    productName?: string;
    productBarCode?: string;
    productUnitId?: number;
    productUnitName?: string;
    productPrice?: number;
    count?: number;
    totalPrice?: number;
    taxPercent?: number;
    taxPrice?: number;
    remark?: string;
    outCount?: number;
    returnCount?: number;
  }

  /**
   * 合同关联的 ERP 销售订单
   *
   * 合同与销售订单为一体化数据，一个合同对应一个 ERP 销售订单。
   */
  export interface ContractSaleOrder {
    id: number;
    no: string;
    crmContractId: number;
    customerId: number;
    customerName?: string;
    accountId?: number;
    saleUserId?: number;
    orderTime: Date;
    totalCount: number;
    totalProductPrice?: number;
    totalTaxPrice?: number;
    discountPercent?: number;
    discountPrice?: number;
    totalPrice?: number;
    depositPrice?: number;
    fileUrl?: string;
    remark?: string;
    outCount?: number;
    returnCount?: number;
    items?: ContractSaleOrderItem[];
  }
}

/** 查询合同列表 */
export function getContractPage(params: PageParam) {
  return requestClient.get<PageResult<CrmContractApi.Contract>>(
    '/crm/contract/page',
    { params },
  );
}

/** 查询合同列表，基于指定客户 */
export function getContractPageByCustomer(params: PageParam) {
  return requestClient.get<PageResult<CrmContractApi.Contract>>(
    '/crm/contract/page-by-customer',
    { params },
  );
}

/** 查询合同列表，基于指定商机 */
export function getContractPageByBusiness(params: PageParam) {
  return requestClient.get<PageResult<CrmContractApi.Contract>>(
    '/crm/contract/page-by-business',
    { params },
  );
}

/** 查询合同详情 */
export function getContract(id: number) {
  return requestClient.get<CrmContractApi.Contract>(
    `/crm/contract/get?id=${id}`,
  );
}

/**
 * 查询合同关联的 ERP 销售订单
 *
 * 合同与销售订单为一体化数据，一个合同对应一个 ERP 销售订单。
 */
export function getContractSaleOrder(id: number) {
  return requestClient.get<CrmContractApi.ContractSaleOrder>(
    `/crm/contract/sale-order?id=${id}`,
  );
}

/** 查询合同下拉列表 */
export function getContractSimpleList(customerId: number) {
  return requestClient.get<CrmContractApi.Contract[]>(
    `/crm/contract/simple-list?customerId=${customerId}`,
  );
}

/** 新增合同 */
export function createContract(data: CrmContractApi.Contract) {
  return requestClient.post('/crm/contract/create', data);
}

/** 修改合同 */
export function updateContract(data: CrmContractApi.Contract) {
  return requestClient.put('/crm/contract/update', data);
}

/** 删除合同 */
export function deleteContract(id: number) {
  return requestClient.delete(`/crm/contract/delete?id=${id}`);
}

/** 导出合同 */
export function exportContract(params: any) {
  return requestClient.download('/crm/contract/export-excel', params);
}

/** 提交审核 */
export function submitContract(id: number) {
  return requestClient.put(`/crm/contract/submit?id=${id}`);
}

/** 取消审核（反审批） */
export function cancelContractAudit(id: number) {
  return requestClient.put(`/crm/contract/cancel-audit?id=${id}`);
}

/** 合同转移 */
export function transferContract(data: CrmPermissionApi.TransferReq) {
  return requestClient.put('/crm/contract/transfer', data);
}

/** 获得待审核合同数量 */
export function getAuditContractCount() {
  return requestClient.get<number>('/crm/contract/audit-count');
}

/** 获得即将到期（提醒）的合同数量 */
export function getRemindContractCount() {
  return requestClient.get<number>('/crm/contract/remind-count');
}
