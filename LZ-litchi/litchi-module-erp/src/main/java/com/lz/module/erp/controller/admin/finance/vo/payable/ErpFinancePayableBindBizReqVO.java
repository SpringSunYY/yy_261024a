package com.lz.module.erp.controller.admin.finance.vo.payable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 绑定业务单据到应付单 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 绑定业务单据到应付单 Request VO")
@Data
public class ErpFinancePayableBindBizReqVO {

    @Schema(description = "应付单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21825")
    @NotNull(message = "应付单编号不能为空")
    private Long id;

    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "11")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8676")
    @NotNull(message = "业务编号不能为空")
    private Long bizId;

    @Schema(description = "供应商编号", example = "5640")
    private Long supplierId;

}
