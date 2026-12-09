package com.lz.module.erp.controller.admin.finance.vo.payable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 应付单 Response VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单 Response VO")
@Data
public class ErpFinancePayableRespVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21825")
    private Long id;

    /**
     * 应付单号
     */
    @Schema(description = "应付单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String no;

    /**
     * 付款单号
     */
    @Schema(description = "付款单号", example = "16600")
    private Long paymentId;

    /**
     * 付款单编号（对应的付款单号）
     */
    @Schema(description = "对应的付款单号", example = "FKD20240213000001")
    private String paymentNo;

    /**
     * 是否绑定付款单
     */
    @Schema(description = "是否绑定付款单", requiredMode = Schema.RequiredMode.REQUIRED)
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
     * 供应商编号
     */
    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5640")
    private Long supplierId;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称", example = "小番茄公司")
    private String supplierName;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", example = "11")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", example = "8676")
    private Long bizId;

    /**
     * 业务单号
     */
    @Schema(description = "业务单号", example = "CGRK20240213000001")
    private String bizNo;

    /**
     * 来源
     */
    @Schema(description = "来源", example = "1")
    private Integer sourceType;

    /**
     * 应付类型
     */
    @Schema(description = "应付类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    /**
     * 实际应付金额，单位：元
     *
     * <p>口径：实际应付金额 = 应付金额 - 已分摊抵扣的订单定金。
     */
    @Schema(description = "实际应付金额", example = "20152")
    private BigDecimal actualPrice;

    /**
     * 本次付款（应付金额），单位：元
     */
    @Schema(description = "本次付款", example = "2000")
    private BigDecimal paymentPrice;

    /**
     * 实际应付金额说明（系统自动生成）
     *
     * <p>说明本次为什么实际只付了这些金额，例如订单定金抵扣了多少。
     */
    @Schema(description = "实际应付金额说明", example = "随便")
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
