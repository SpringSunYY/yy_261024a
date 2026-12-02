package com.lz.module.erp.dal.dataobject.finance;

import lombok.*;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import com.lz.framework.mybatis.core.dataobject.BaseDO;

/**
 * 应收单 DO
 *
 * @author 荔枝软件
 */
@TableName("erp_finance_receivable")
@KeySequence("erp_finance_receivable_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpFinanceReceivableDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 应收单号
     */
    private String no;
    /**
     * 收款单编号
     */
    private Long receiptId;
    /**
     * 是否核销
     *
     * 枚举 {@link TODO common_whether 对应的类}
     */
    private Integer isVerification;
    /**
     * 审批状态
     *
     * 枚举 {@link TODO common_audit_status 对应的类}
     */
    private Integer status;
    /**
     * 工作流实例号
     */
    private String processInstanceId;
    /**
     * 审批记录
     */
    private String processInstanceRecords;
    /**
     * 客户编号
     */
    private Long customerId;
    /**
     * 业务类型
     */
    private Integer bizType;
    /**
     * 业务编号
     */
    private Long bizId;
    /**
     * 业务单号
     */
    private String bizNo;
    /**
     * 来源
     *
     * 枚举 {@link TODO erp_finance_source_type 对应的类}
     */
    private Integer sourceType;
    /**
     * 收款类型
     *
     * 枚举 {@link TODO erp_finance_type 对应的类}
     */
    private Integer type;
    /**
     * 应收总额
     */
    private BigDecimal totalPrice;
    /**
     * 附件
     */
    private String fileUrl;
    /**
     * 备注
     */
    private String remark;


}
