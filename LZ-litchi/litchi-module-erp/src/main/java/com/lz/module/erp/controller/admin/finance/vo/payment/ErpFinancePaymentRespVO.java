package com.lz.module.erp.controller.admin.finance.vo.payment;

import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 付款单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ErpFinancePaymentRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23752")
    private Long id;

    @Schema(description = "付款单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "FKD888")
    private String no;

    @Schema(description = "付款状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "工作流编号", example = "1234")
    private String processInstanceId;

    @Schema(description = "付款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime paymentTime;

    @Schema(description = "财务人员编号", example = "19690")
    private Long financeUserId;
    @Schema(description = "财务人员名称", example = "张三")
    private String financeUserName;

    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29399")
    private Long supplierId;
    @Schema(description = "供应商名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "小番茄公司")
    private String supplierName;

    @Schema(description = "付款账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "28989")
    private Long accountId;
    @Schema(description = "付款账户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String accountName;

    @Schema(description = "合计价格，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "13832")
    private BigDecimal totalPrice;

    @Schema(description = "优惠金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "11600")
    private BigDecimal discountPrice;

    @Schema(description = "实际价格，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
    private BigDecimal paymentPrice;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建人", example = "荔枝")
    private String creator;
    @Schema(description = "创建人名称", example = "荔枝")
    private String creatorName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    @ExcelI18n(i18nKey = "erp.financePayment.field.createTime")
    private LocalDateTime createTime;

    @Schema(description = "应付单列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Payable> payables;

    /**
     * 付款单绑定的应付单
     *
     * <p>说明：绑定关系记录在应付单的 {@code paymentId} 上，付款单本身不存储应付单编号。
     */
    @Data
    public static class Payable {

        @Schema(description = "应付单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11756")
        private Long id;

        @Schema(description = "应付单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "YFD20240213000001")
        private String no;

        @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer bizType;

        @Schema(description = "业务单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "CGRK20240213000001")
        private String bizNo;

        @Schema(description = "应付金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
        private BigDecimal totalPrice;

        @Schema(description = "应付单金额（应付金额），单位：元", example = "10000")
        private BigDecimal bizTotalPrice;

        @Schema(description = "实际应付金额，单位：元", example = "5000")
        private BigDecimal actualPrice;

        @Schema(description = "实际应付金额说明（系统自动生成）", example = "随便")
        private String verificationRemark;

        @Schema(description = "备注", example = "随便")
        private String remark;

        @Schema(description = "应付类型", example = "1")
        private Integer type;

        @Schema(description = "应付金额（账单口径），单位：元", example = "10000")
        private BigDecimal paymentPrice;

        @Schema(description = "对应的付款单号", example = "FKD20240213000001")
        private String paymentNo;

        @Schema(description = "是否绑定付款单", example = "1")
        private Integer isBind;

        @Schema(description = "是否核销", example = "1")
        private Integer isVerification;

        @Schema(description = "审批状态", example = "20")
        private Integer status;

    }

}
