package com.lz.module.erp.dal.dataobject.finance;

import com.lz.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 收款单 DO
 *
 * @author 荔枝源码
 */
@TableName("erp_finance_receipt")
@KeySequence("erp_finance_receipt_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpFinanceReceiptDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 收款单号
     */
    private String no;
    /**
     * 收款状态
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}
     */
    private Integer status;
    /**
     * 工作流编号
     * <p>
     * 当前生效的流程实例（最新提交的那一个）
     */
    private String processInstanceId;
    /**
     * 审批流程实例历史记录
     * <p>
     * 以 JSON 数组的形式保存历次提交的流程实例记录，结构参考
     * {@link com.lz.framework.common.biz.audit.dto.AuditProcessInstanceRecord}。
     */
    private String processInstanceRecords;
    /**
     * 收款时间
     */
    private LocalDateTime receiptTime;
    /**
     * 财务人员编号
     *
     * 关联 AdminUserDO 的 id 字段
     */
    private Long financeUserId;
    /**
     * 客户编号
     *
     * 关联 {@link com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO#getId()}
     */
    private Long customerId;
    /**
     * 收款账户编号
     *
     * 关联 {@link ErpAccountDO#getId()}
     */
    private Long accountId;

    /**
     * 合计价格，单位：元
     */
    private BigDecimal totalPrice;
    /**
     * 优惠金额，单位：元
     */
    private BigDecimal discountPrice;
    /**
     * 实付金额，单位：分
     *
     * receiptPrice = totalPrice - discountPrice
     */
    private BigDecimal receiptPrice;

    /**
     * 备注
     */
    private String remark;

}
