package com.lz.module.erp.dal.dataobject.finance;

import lombok.*;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import com.lz.framework.mybatis.core.dataobject.BaseDO;

/**
 * 应付单 DO
 *
 * @author 荔枝软件
 */
@TableName("erp_finance_payable")
@KeySequence("erp_finance_payable_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpFinancePayableDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 应付单号
     */
    private String no;
    /**
     * 付款单号
     */
    private Long paymentId;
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
     * 供应商编号
     */
    private Long supplierId;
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
     * 应付类型
     *
     * 枚举 {@link TODO erp_finance_type 对应的类}
     */
    private Integer type;
    /**
     * 应付总额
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
