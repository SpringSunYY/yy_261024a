package com.lz.module.crm.enums;

/**
 * CRM 权限标识常量
 */
public interface CrmPermissionConstants {

    /**
     * 业务管理员：业务管理员，可以管理客户下面的所有业务，不是团队成员也可以操作客户业务
     */
    String BUSINESS_ADMIN = "crm:business:admin";

    /**
     * 公海客户：仅可查看、操作自己负责的公海客户
     */
    String CUSTOMER_POOL_SELF = "crm:customer:pool:self";

    /**
     * 公海客户：可查看、操作全部公海客户
     */
    String CUSTOMER_POOL_ALL = "crm:customer:pool:all";
}
