package com.lz.module.erp.enums;

/**
 * ERP 权限标识常量
 *
 * <p>详情页聚合查询（detail-info）按关联单据逐个校验 query 权限：
 * 无权限时不加载对应单据，避免越权返回关联数据。
 */
public interface ErpPermissionConstants {

    String SALE_ORDER_QUERY = "erp:sale-order:query";
    String SALE_OUT_QUERY = "erp:sale-out:query";
    String SALE_RETURN_QUERY = "erp:sale-return:query";
    String PURCHASE_ORDER_QUERY = "erp:purchase-order:query";
    String PURCHASE_IN_QUERY = "erp:purchase-in:query";
    String PURCHASE_RETURN_QUERY = "erp:purchase-return:query";
    String FINANCE_RECEIVABLE_QUERY = "erp:finance-receivable:query";
    String FINANCE_PAYABLE_QUERY = "erp:finance-payable:query";
    String CONTRACT_QUERY = "crm:contract:query";
}
