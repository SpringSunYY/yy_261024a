package com.lz.module.erp.controller.admin.finance.vo.receipt;

import com.lz.framework.common.enums.CommonDictTypeConstants;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.excel.core.annotations.ExcelColumnSelect;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - ERP 收款单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ErpFinanceReceiptRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "23752")
    @ExcelProperty("编号")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.id")
    private Long id;

    @Schema(description = "收款单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "FKD888")
    @ExcelProperty("收款单号")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.no")
    private String no;

    @Schema(description = "收款状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("收款状态")
    @ExcelColumnSelect(dictType = CommonDictTypeConstants.COMMON_AUDIT_STATUS, i18n = true)
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.status")
    private Integer status;

    @Schema(description = "工作流编号", example = "1234")
    private String processInstanceId;

    @Schema(description = "收款时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("收款时间")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.receiptTime")
    private LocalDateTime receiptTime;

    @Schema(description = "财务人员编号", example = "19690")
    private Long financeUserId;
    @Schema(description = "财务人员名称", example = "张三")
    @ExcelProperty("财务人员名称")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.financeUserName")
    private String financeUserName;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "29399")
    private Long customerId;
    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "小番茄公司")
    @ExcelProperty("客户名称")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.customerName")
    private String customerName;

    @Schema(description = "收款账户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "28989")
    private Long accountId;
    @Schema(description = "收款账户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("收款账户名称")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.accountName")
    private String accountName;

    @Schema(description = "合计价格，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "13832")
    @ExcelProperty("合计价格")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.totalPrice")
    private BigDecimal totalPrice;

    @Schema(description = "优惠金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "11600")
    @ExcelProperty("优惠金额")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.discountPrice")
    private BigDecimal discountPrice;

    @Schema(description = "实际价格，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
    @ExcelProperty("实际价格")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.receiptPrice")
    private BigDecimal receiptPrice;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.remark")
    private String remark;

    @Schema(description = "创建人", example = "荔枝")
    private String creator;
    @Schema(description = "创建人名称", example = "荔枝")
    @ExcelProperty("创建人名称")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.creatorName")
    private String creatorName;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    @ExcelI18n(i18nKey = "erp.financeReceipt.field.createTime")
    private LocalDateTime createTime;

    @Schema(description = "应收单列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Receivable> receivables;

    /**
     * 收款单绑定的应收单
     *
     * <p>说明：绑定关系记录在应收单的 {@code receiptId} 上，收款单本身不存储应收单编号。
     */
    @Data
    public static class Receivable {

        @Schema(description = "应收单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11756")
        private Long id;

        @Schema(description = "应收单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "YSKD20240213000001")
        private String no;

        @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        private Integer bizType;

        @Schema(description = "业务单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "XSCK20240213000001")
        private String bizNo;

        @Schema(description = "应收金额，单位：元", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
        private BigDecimal totalPrice;

        @Schema(description = "应收单金额（应收金额），单位：元", example = "10000")
        private BigDecimal bizTotalPrice;

        @Schema(description = "实际应收金额，单位：元", example = "5000")
        private BigDecimal actualPrice;

        @Schema(description = "实际应收金额说明（系统自动生成）", example = "随便")
        private String verificationRemark;

        @Schema(description = "备注", example = "随便")
        private String remark;

        @Schema(description = "应收类型", example = "1")
        private Integer type;

        @Schema(description = "应收金额（账单口径），单位：元", example = "10000")
        private BigDecimal receiptPrice;

        @Schema(description = "对应的收款单号", example = "SKD20240213000001")
        private String receiptNo;

        @Schema(description = "是否绑定收款单", example = "1")
        private Integer isBind;

        @Schema(description = "是否核销", example = "1")
        private Integer isVerification;

        @Schema(description = "审批状态", example = "20")
        private Integer status;

    }

}
