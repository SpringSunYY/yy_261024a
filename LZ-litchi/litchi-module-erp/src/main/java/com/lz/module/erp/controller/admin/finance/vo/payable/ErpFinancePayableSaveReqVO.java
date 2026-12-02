package com.lz.module.erp.controller.admin.finance.vo.payable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;

import java.math.BigDecimal;

/**
 * 应付单新增/修改 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单新增/修改 Request VO")
@Data
public class ErpFinancePayableSaveReqVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21825")
    private Long id;

    /**
     * 应付单号
     */
    @Schema(description = "应付单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotEmpty(i18nKey = "erp.financePayable.back.no.notEmpty", message = "应付单号不能为空")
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
    @I18nNotNull(i18nKey = "erp.financePayable.back.isVerification.notNull", message = "是否核销不能为空")
    private Integer isVerification;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5640")
    @I18nNotNull(i18nKey = "erp.financePayable.back.supplierId.notNull", message = "供应商编号不能为空")
    private Long supplierId;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financePayable.back.bizType.notNull", message = "业务类型不能为空")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8676")
    @I18nNotNull(i18nKey = "erp.financePayable.back.bizId.notNull", message = "业务编号不能为空")
    private Long bizId;

    /**
     * 应付类型
     */
    @Schema(description = "应付类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financePayable.back.type.notNull", message = "应付类型不能为空")
    private Integer type;

    /**
     * 应付总额
     */
    @Schema(description = "应付总额", requiredMode = Schema.RequiredMode.REQUIRED, example = "30152")
    @I18nNotNull(i18nKey = "erp.financePayable.back.totalPrice.notNull", message = "应付总额不能为空")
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

}
