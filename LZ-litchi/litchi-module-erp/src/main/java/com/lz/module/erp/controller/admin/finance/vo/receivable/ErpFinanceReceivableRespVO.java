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
     * 是否核销
     */
    @Schema(description = "是否核销", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer isVerification;

    /**
     * 审批状态
     */
    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4587")
    private Long customerId;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23333")
    private Long bizId;

    /**
     * 来源
     */
    @Schema(description = "来源", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer sourceType;

    /**
     * 收款类型
     */
    @Schema(description = "收款类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    /**
     * 应收总额
     */
    @Schema(description = "应收总额", requiredMode = Schema.RequiredMode.REQUIRED, example = "30517")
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
