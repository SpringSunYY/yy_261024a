package com.lz.module.erp.controller.admin.finance.vo.receivable;

import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.framework.excel.core.annotations.ExcelColumnSelect;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import com.lz.framework.excel.core.convert.DictConvert;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 应收单 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class ErpFinanceReceivableExcelVO {

    /**
     * 应收单号
     */
    @ExcelProperty("应收单号")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.no")
    @I18nNotEmpty(i18nKey = "erp.financeReceivable.back.no.notEmpty", message = "应收单号不能为空")
    private String no;

    /**
     * 收款单编号
     */
    @ExcelProperty("收款单编号")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.receiptId")
    private Long receiptId;

    /**
     * 是否核销
     */
    @ExcelProperty("是否核销")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.isVerification")
    @ExcelColumnSelect(dictType = "common_whether", i18n = true)
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.isVerification.notNull", message = "是否核销不能为空")
    private Integer isVerification;

    /**
     * 审批状态
     */
    @ExcelProperty("审批状态")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.status")
    @ExcelColumnSelect(dictType = "common_audit_status", i18n = true)
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.status.notNull", message = "审批状态不能为空")
    private Integer status;


    /**
     * 客户编号
     */
    @ExcelProperty("客户编号")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.customerId")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.customerId.notNull", message = "客户编号不能为空")
    private Long customerId;

    /**
     * 客户名称
     */
    @ExcelProperty("客户名称")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.customerName")
    private String customerName;

    /**
     * 业务类型
     */
    @ExcelProperty("业务类型")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.bizType")
    @ExcelColumnSelect(dictType = "erp_finance_receivable_biz_type", i18n = true)
    private Integer bizType;

    /**
     * 业务编号
     */
    @ExcelProperty("业务编号")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.bizId")
    private Long bizId;

    /**
     * 业务单号
     */
    @ExcelProperty("业务单号")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.bizNo")
    private String bizNo;

    /**
     * 来源
     */
    @ExcelProperty(value = "来源", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = "erp_finance_source_type", i18n = true)
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.sourceType")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.sourceType.notNull", message = "来源不能为空")
    private Integer sourceType;

    /**
     * 收款类型
     */
    @ExcelProperty(value = "收款类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = "erp_finance_type", i18n = true)
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.type")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.type.notNull", message = "收款类型不能为空")
    private Integer type;

    /**
     * 应收总额（应收金额），单位：元
     */
    @ExcelProperty("应收总额")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.totalPrice")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.totalPrice.notNull", message = "应收总额不能为空")
    private BigDecimal totalPrice;

    /**
     * 已收金额，单位：元
     */
    @ExcelProperty("已收金额")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.receiptedPrice")
    private BigDecimal receiptedPrice;

    /**
     * 本次收款，单位：元
     */
    @ExcelProperty("本次收款")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.receiptPrice")
    private BigDecimal receiptPrice;

    /**
     * 附件
     */
    @ExcelProperty("附件")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.fileUrl")
    private String fileUrl;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "erp.financeReceivable.field.remark")
    private String remark;

}
