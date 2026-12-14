package com.lz.module.crm.dal.dataobject.contract;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.lz.framework.mybatis.core.dataobject.BaseDO;
import com.lz.module.crm.dal.dataobject.business.CrmBusinessDO;
import com.lz.module.crm.dal.dataobject.contact.CrmContactDO;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 合同 DO
 *
 * @author dhb52
 */
@TableName("crm_contract")
@KeySequence("crm_contract_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmContractDO extends BaseDO {

    /**
     * 合同编号
     */
    @TableId
    private Long id;
    /**
     * 合同名称
     */
    private String name;
    /**
     * 合同编号
     */
    private String no;

    /**
     * ERP 销售订单
     */
    private Long erpSaleOrderId;
    /**
     * 客户编号
     * <p>
     * 关联 {@link CrmCustomerDO#getId()}
     */
    private Long customerId;
    /**
     * 商机编号，非必须
     * <p>
     * 关联 {@link CrmBusinessDO#getId()}
     */
    private Long businessId;

    /**
     * 最后跟进时间
     */
    private LocalDateTime contactLastTime;

    /**
     * 负责人的用户编号
     * <p>
     * 关联 AdminUserDO 的 id 字段
     */
    private Long ownerUserId;

    /**
     * 工作流编号
     * <p>
     * 关联 ProcessInstance 的 id 属性
     * <p>
     * 注意：这是当前生效的流程实例（最新提交的那一个）
     */
    private String processInstanceId;
    /**
     * 审批流程实例历史记录
     * <p>
     * 以 JSON 数组的形式保存历次提交的流程实例记录，结构参考
     * {@link com.lz.module.bpm.api.audit.dto.AuditProcessInstanceRecord}。
     * <p>
     * 说明：反审批不会删除历史记录，只是审批状态回退到「未提交」；
     * 反审批后再次提交审批，会创建新的流程实例并追加到数组末尾。
     */
    private String processInstanceRecords;
    /**
     * 审批状态
     * <p>
     * 枚举 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}
     */
    private Integer auditStatus;

    /**
     * 下单日期
     */
    private LocalDateTime orderDate;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 产品总金额，单位：元
     */
    private BigDecimal totalProductPrice;
    /**
     * 整单折扣
     */
    private BigDecimal discountPercent;
    /**
     * 合同总金额，单位：分
     */
    private BigDecimal totalPrice;
    /**
     * 已回款金额，单位：元
     *
     * <p>合同对应的销售订单已收到的款项合计（含定金预收款与出库单回款，减去退货退款）。
     * 由 ERP 侧在销售订单已收金额变化时同步更新。
     */
    private BigDecimal totalReceivablePrice;

    /**
     * 未回款金额，单位：元
     * <p>合同对应的销售订单未收到的款项合计（含定金预收款与出库单回款，减去退货退款）。
     * 由 ERP 侧在销售订单已收金额变化时同步更新。
     */
    private BigDecimal totalUnReceivablePrice;
    /**
     * 客户签约人，非必须
     * <p>
     * 关联 {@link CrmContactDO#getId()}
     */
    private Long signContactId;
    /**
     * 公司签约人，非必须
     * <p>
     * 关联 AdminUserDO 的 id 字段
     */
    private Long signUserId;
    /**
     * 备注
     */
    private String remark;

}
