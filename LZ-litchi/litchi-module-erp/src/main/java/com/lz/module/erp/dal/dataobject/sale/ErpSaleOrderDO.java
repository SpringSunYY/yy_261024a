package com.lz.module.erp.dal.dataobject.sale;

import com.lz.framework.mybatis.core.dataobject.BaseDO;
import com.lz.module.erp.dal.dataobject.finance.ErpAccountDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 销售订单 DO
 *
 * @author 荔枝源码
 */
@TableName(value = "erp_sale_order")
@KeySequence("erp_sale_order_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpSaleOrderDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * CRM 合同编号
     */
    private Long crmContractId;
    /**
     * 销售订单号
     */
    private String no;
    /**
     * 销售状态（审核状态）
     *
     * <p>合同与销售订单为一体化数据，销售订单的审核状态即 CRM 合同的审批状态，
     * 取值参考 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}。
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
     * {@link com.lz.module.bpm.api.audit.dto.AuditProcessInstanceRecord}。
     */
    private String processInstanceRecords;
    /**
     * 客户编号
     *
     * 关联 {@link com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO#getId()}
     */
    private Long customerId;
    /**
     * 结算账户编号
     *
     * 关联 {@link ErpAccountDO#getId()}
     */
    private Long accountId;
    /**
     * 销售员编号
     *
     * 关联 AdminUserDO 的 id 字段
     */
    private Long saleUserId;
    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 合计数量
     */
    private BigDecimal totalCount;
    /**
     * 最终合计价格，单位：元
     *
     * totalPrice = totalProductPrice + totalTaxPrice - discountPrice
     */
    private BigDecimal totalPrice;

    /**
     * 合计产品价格，单位：元
     */
    private BigDecimal totalProductPrice;
    /**
     * 合计税额，单位：元
     */
    private BigDecimal totalTaxPrice;
    /**
     * 优惠率，百分比
     */
    private BigDecimal discountPercent;
    /**
     * 优惠金额，单位：元
     *
     * discountPrice = (totalProductPrice + totalTaxPrice) * discountPercent
     */
    private BigDecimal discountPrice;
    /**
     * 定金金额，单位：元
     */
    private BigDecimal depositPrice;
    /**
     * 已收金额（定金已收金额），单位：元
     */
    private BigDecimal receiptPrice;
    /**
     * 未收金额，单位：元
     *
     * unReceiptPrice = totalPrice - receiptPrice
     */
    private BigDecimal unReceiptPrice;

    /**
     * 附件地址
     */
    private String fileUrl;
    /**
     * 备注
     */
    private String remark;

    // ========== 销售出库 ==========
    /**
     * 销售出库数量
     */
    private BigDecimal outCount;

    // ========== 销售退货（入库）） ==========
    /**
     * 销售退货数量
     */
    private BigDecimal returnCount;

}
