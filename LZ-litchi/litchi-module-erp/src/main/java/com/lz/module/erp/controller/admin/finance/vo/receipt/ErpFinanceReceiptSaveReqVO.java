package com.lz.module.erp.controller.admin.finance.vo.receipt;

import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 收款单新增/修改 Request VO")
@Data
public class ErpFinanceReceiptSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23752")
    private Long id;

    @Schema(description = "收款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotNull(i18nKey = "erp.financeReceipt.back.receiptTime.notNull", message = "收款时间不能为空")
    private LocalDateTime receiptTime;

    @Schema(description = "财务人员编号", example = "19690")
    private Long financeUserId;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29399")
//    @I18nNotNull(i18nKey = "erp.financeReceipt.back.customerId.notNull", message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "收款账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "28989")
    @I18nNotNull(i18nKey = "erp.financeReceipt.back.accountId.notNull", message = "收款账户编号不能为空")
    private Long accountId;

    @Schema(description = "合计金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "13100")
    @I18nNotNull(i18nKey = "erp.financeReceipt.back.totalPrice.notNull", message = "合计金额不能为空")
    private BigDecimal totalPrice;

    @Schema(description = "优惠金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "11600")
    @I18nNotNull(i18nKey = "erp.financeReceipt.back.discountPrice.notNull", message = "优惠金额不能为空")
    private BigDecimal discountPrice;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "应收单列表")
    @Valid
    private List<Receivable> receivables;

    /**
     * 收款单绑定的应收单
     *
     * <p>说明：收款单与应收单是「一对多」关系，一张收款单可以绑定多张应收单。
     * 绑定关系记录在应收单的 {@code receiptId} 上，收款单本身不存储应收单编号。
     *
     * <p>注意：应收单列表允许为空。业务上存在「先收定金、后有出库单」的场景，
     * 此时财务先做收款单（不绑定应收单），等出库单生成应收单后，再通过「一键核销」
     * 进行匹配。
     */
    @Data
    public static class Receivable {

        @Schema(description = "应收单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11756")
        @I18nNotNull(i18nKey = "erp.financeReceipt.back.receivableId.notNull", message = "应收单编号不能为空")
        private Long id;

        @Schema(description = "备注", example = "随便")
        private String remark;

    }

}
