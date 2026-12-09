package com.lz.module.erp.controller.admin.finance.vo.receivable;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 绑定业务单据到应收单 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 绑定业务单据到应收单 Request VO")
@Data
public class ErpFinanceReceivableBindBizReqVO {

    @Schema(description = "应收单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3790")
    @NotNull(message = "应收单编号不能为空")
    private Long id;

    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "21")
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;

    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23333")
    @NotNull(message = "业务编号不能为空")
    private Long bizId;

    @Schema(description = "客户编号", example = "4587")
    private Long customerId;

}
