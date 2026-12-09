package com.lz.module.erp.enums;

/**
 * ERP 操作日志枚举
 * 目的：统一管理，也减少 Service 里各种“复杂”字符串
 *
 * @author 荔枝源码
 */
public interface LogRecordConstants {

    // ======================= ERP_FINANCE_PAYABLE 应付单 =======================

    String ERP_FINANCE_PAYABLE_TYPE = "ERP 应付单";
    String ERP_FINANCE_PAYABLE_CREATE_SUB_TYPE = "创建应付单";
    String ERP_FINANCE_PAYABLE_CREATE_SUCCESS = "创建了应付单【{{#payableNo}}】";
    String ERP_FINANCE_PAYABLE_UPDATE_SUB_TYPE = "更新应付单";
    String ERP_FINANCE_PAYABLE_UPDATE_SUCCESS = "更新了应付单【{{#payableNo}}】";
    String ERP_FINANCE_PAYABLE_DELETE_SUB_TYPE = "删除应付单";
    String ERP_FINANCE_PAYABLE_DELETE_SUCCESS = "删除了应付单【{{#payableNo}}】";
    String ERP_FINANCE_PAYABLE_DELETE_LIST_SUCCESS = "删除了应付单【{{#payableNos}}】";

    // ======================= ERP_FINANCE_RECEIVABLE 应收单 =======================

    String ERP_FINANCE_RECEIVABLE_TYPE = "ERP 应收单";
    String ERP_FINANCE_RECEIVABLE_CREATE_SUB_TYPE = "创建应收单";
    String ERP_FINANCE_RECEIVABLE_CREATE_SUCCESS = "创建了应收单【{{#receivableNo}}】";
    String ERP_FINANCE_RECEIVABLE_UPDATE_SUB_TYPE = "更新应收单";
    String ERP_FINANCE_RECEIVABLE_UPDATE_SUCCESS = "更新了应收单【{{#receivableNo}}】";
    String ERP_FINANCE_RECEIVABLE_DELETE_SUB_TYPE = "删除应收单";
    String ERP_FINANCE_RECEIVABLE_DELETE_SUCCESS = "删除了应收单【{{#receivableNo}}】";
    String ERP_FINANCE_RECEIVABLE_DELETE_LIST_SUCCESS = "删除了应收单【{{#receivableNos}}】";

}
