package com.lz.module.erp.controller.admin.finance.vo.receivable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 应收单 Response VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单 Response VO")
@Data
public class ErpFinanceReceivableRespVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3790")
    private Long id;

    /**
     * 应收单号
     */
    @Schema(description = "应收单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String no;

    /**
     * 收款单编号
     */
    @Schema(description = "收款单编号", example = "4228")
    private Long receiptId;

    /**
     * 收款单编号（对应的收款单号）
     */
    @Schema(description = "对应的收款单号", example = "SKD20240213000001")
    private String receiptNo;

    /**
     * 是否绑定收款单
     */
    @Schema(description = "是否绑定收款单", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer isBind;

    /**
     * 是否核销
     */
    @Schema(description = "是否核销", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer isVerification;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    private Integer status;

    /**
     * 工作流编号
     */
    @Schema(description = "工作流编号", example = "1234")
    private String processInstanceId;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4587")
    private Long customerId;

    /**
     * 客户名称
     */
    @Schema(description = "客户名称", example = "小番茄公司")
    private String customerName;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", example = "21")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", example = "23333")
    private Long bizId;

    /**
     * 业务单号
     */
    @Schema(description = "业务单号", example = "XSCK20240213000001")
    private String bizNo;

    /**
     * 来源
     */
    @Schema(description = "来源", example = "1")
    private Integer sourceType;

    /**
     * 收款类型
     */
    @Schema(description = "收款类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    /**
     * 实际应收金额，单位：元
     *
     * <p>口径：实际应收金额 = 应收金额 - 已分摊抵扣的订单定金。
     */
    @Schema(description = "实际应收金额", example = "20517")
    private BigDecimal actualPrice;

    /**
     * 本次收款（应收金额），单位：元
     */
    @Schema(description = "本次收款", example = "2000")
    private BigDecimal receiptPrice;

    /**
     * 实际应收金额说明（系统自动生成）
     *
     * <p>说明本次为什么实际只收了这些金额，例如订单定金抵扣了多少。
     */
    @Schema(description = "实际应收金额说明", example = "随便")
    private String actualPriceRemark;

    /**
     * 附件
     */
    @Schema(description = "附件", example = "https://www.iocoder.cn")
    private String fileUrl;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "随便")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
