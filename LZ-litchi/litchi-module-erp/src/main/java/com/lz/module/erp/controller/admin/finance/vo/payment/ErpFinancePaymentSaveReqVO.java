package com.lz.module.erp.controller.admin.finance.vo.payment;

import com.lz.framework.common.validation.i18n.I18nNotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 付款单新增/修改 Request VO")
@Data
public class ErpFinancePaymentSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23752")
    private Long id;

    @Schema(description = "付款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotNull(i18nKey = "erp.financePayment.back.paymentTime.notNull", message = "付款时间不能为空")
    private LocalDateTime paymentTime;

    @Schema(description = "财务人员编号", example = "19690")
    private Long financeUserId;

    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29399")
//    @I18nNotNull(i18nKey = "erp.financePayment.back.supplierId.notNull", message = "供应商编号不能为空")
    private Long supplierId;

    @Schema(description = "付款账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "28989")
    @I18nNotNull(i18nKey = "erp.financePayment.back.accountId.notNull", message = "付款账户编号不能为空")
    private Long accountId;

    @Schema(description = "合计金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "13100")
    @I18nNotNull(i18nKey = "erp.financePayment.back.totalPrice.notNull", message = "合计金额不能为空")
    private BigDecimal totalPrice;

    @Schema(description = "优惠金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "11600")
    @I18nNotNull(i18nKey = "erp.financePayment.back.discountPrice.notNull", message = "优惠金额不能为空")
    private BigDecimal discountPrice;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "应付单列表")
    @Valid
    private List<Payable> payables;

    /**
     * 付款单绑定的应付单
     *
     * <p>说明：付款单与应付单是「一对多」关系，一张付款单可以绑定多张应付单。
     * 绑定关系记录在应付单的 {@code paymentId} 上，付款单本身不存储应付单编号。
     *
     * <p>注意：应付单列表允许为空。业务上存在「先付定金、后有入库单」的场景，
     * 此时采购先做付款单（不绑定应付单），等入库单生成应付单后，再通过「一键核销」
     * 进行匹配。
     */
    @Data
    public static class Payable {

        @Schema(description = "应付单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11756")
        @I18nNotNull(i18nKey = "erp.financePayment.back.payableId.notNull", message = "应付单编号不能为空")
        private Long id;

        @Schema(description = "备注", example = "随便")
        private String remark;

    }

}
