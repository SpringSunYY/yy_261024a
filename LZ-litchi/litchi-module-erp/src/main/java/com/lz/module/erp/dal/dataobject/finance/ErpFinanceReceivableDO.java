package com.lz.module.erp.dal.dataobject.finance;

import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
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
     * 是否绑定收款单
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonWhetherEnum 对应的类}
     */
    private Integer isBind;
    /**
     * 是否核销
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonWhetherEnum 对应的类}
     */
    private Integer isVerification;
    /**
     * 审批状态
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonAuditStatusEnum 对应的类}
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
     *
     * 枚举 {@link ErpFinanceReceivableBizTypeEnum}：销售订单、销售出库、销售退货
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
     * 实际应收金额，单位：元
     *
     * <p>口径：实际应收金额 = 业务单据的应收金额 - 已分摊抵扣的订单定金。
     *
     * <p>例如：订单定金 10000，第一批出库 3000，这张出库单的应收金额为 3000，
     * 但定金已将其全额抵扣，所以实际应收金额为 0，本次收款为 0。
     *
     * <p>该字段由系统计算与维护：生成应收单时按出库顺序（FIFO）分摊定金得到。
     */
    private BigDecimal actualPrice;
    /**
     * 本次收款，单位：元
     *
     * <p>说明：手动新增应收单时，由用户填写的应收金额；
     * 系统生成的应收单（出库 / 退货），等于业务单据的金额。
     */
    private BigDecimal receiptPrice;
    /**
     * 实际应收金额说明（系统自动生成）
     *
     * <p>说明本次为什么实际只收了这些金额，例如订单定金抵扣了多少。
     * 与 {@link #remark}（用户自己填写的备注）完全无关，两者分开存放。
     */
    private String actualPriceRemark;
    /**
     * 附件
     */
    private String fileUrl;
    /**
     * 备注
     *
     * <p>用户自己填写的备注。与 {@link #actualPriceRemark}（系统自动生成的说明）无关。
     */
    private String remark;

}
