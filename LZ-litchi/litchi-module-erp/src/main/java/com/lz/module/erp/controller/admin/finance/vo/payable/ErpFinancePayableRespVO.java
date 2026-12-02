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
     * 是否核销
     */
    @Schema(description = "是否核销", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer isVerification;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5640")
    private Long supplierId;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8676")
    private Long bizId;

    /**
     * 业务单号
     */
    @Schema(description = "业务单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String bizNo;

    /**
     * 应付类型
     */
    @Schema(description = "应付类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    /**
     * 应付总额
     */
    @Schema(description = "应付总额", requiredMode = Schema.RequiredMode.REQUIRED, example = "30152")
    private BigDecimal totalPrice;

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
