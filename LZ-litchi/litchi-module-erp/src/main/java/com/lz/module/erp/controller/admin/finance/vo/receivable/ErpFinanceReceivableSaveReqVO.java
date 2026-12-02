package com.lz.module.erp.controller.admin.finance.vo.receivable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;

import java.math.BigDecimal;

/**
 * 应收单新增/修改 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单新增/修改 Request VO")
@Data
public class ErpFinanceReceivableSaveReqVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3790")
    private Long id;

    /**
     * 应收单号
     */
    @Schema(description = "应收单号", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotEmpty(i18nKey = "erp.financeReceivable.back.no.notEmpty", message = "应收单号不能为空")
    private String no;

    /**
     * 收款单编号
     */
    @Schema(description = "收款单编号", example = "4228")
    private Long receiptId;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4587")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.customerId.notNull", message = "客户编号不能为空")
    private Long customerId;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.bizType.notNull", message = "业务类型不能为空")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23333")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.bizId.notNull", message = "业务编号不能为空")
    private Long bizId;

    /**
     * 来源
     */
    @Schema(description = "来源", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.sourceType.notNull", message = "来源不能为空")
    private Integer sourceType;

    /**
     * 收款类型
     */
    @Schema(description = "收款类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.type.notNull", message = "收款类型不能为空")
    private Integer type;

    /**
     * 应收总额
     */
    @Schema(description = "应收总额", requiredMode = Schema.RequiredMode.REQUIRED, example = "30517")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.totalPrice.notNull", message = "应收总额不能为空")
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
