package com.lz.module.erp.controller.admin.finance.vo.payable;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.common.enums.CommonDictTypeConstants;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.framework.excel.core.annotations.ExcelColumnSelect;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import com.lz.framework.excel.core.convert.DictConvert;
import com.lz.module.erp.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

import static com.lz.module.erp.enums.DictTypeConstants.ERP_FINANCE_PAYABLE_BIZ_TYPE;

/**
 * 应付单 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class ErpFinancePayableExcelVO {

    /**
    * 应付单号
    */
    @ExcelProperty("应付单号")
    @ExcelI18n(i18nKey = "erp.financePayable.field.no")
    @I18nNotEmpty(i18nKey = "erp.financePayable.back.no.notEmpty", message = "应付单号不能为空")
    private String no;

    /**
    * 付款单号
    */
    @ExcelProperty("付款单号")
    @ExcelI18n(i18nKey = "erp.financePayable.field.paymentId")
    private Long paymentId;

    /**
    * 是否核销
    */
    @ExcelProperty(value = "是否核销", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = CommonDictTypeConstants.COMMON_WHETHER, i18n = true)
    @ExcelI18n(i18nKey = "erp.financePayable.field.isVerification")
    @I18nNotNull(i18nKey = "erp.financePayable.back.isVerification.notNull", message = "是否核销不能为空")
    private Integer isVerification;

    /**
    * 审批状态
    */
    @ExcelProperty(value = "审批状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = "common_audit_status", i18n = true)
    @ExcelI18n(i18nKey = "erp.financePayable.field.status")
    @I18nNotNull(i18nKey = "erp.financePayable.back.status.notNull", message = "核销状态不能为空")
    private Integer status;

    /**
    * 供应商编号
    */
    @ExcelProperty("供应商编号")
    @ExcelI18n(i18nKey = "erp.financePayable.field.supplierId")
    @I18nNotNull(i18nKey = "erp.financePayable.back.supplierId.notNull", message = "供应商编号不能为空")
    private Long supplierId;

    /**
     * 供应商名称
     */
    @ExcelProperty("供应商名称")
    @ExcelI18n(i18nKey = "erp.financePayable.field.supplierName")
    private String supplierName;

    /**
     * 业务类型
     */
    @ExcelProperty("业务类型")
    @ExcelI18n(i18nKey = "erp.financePayable.field.bizType")
    @ExcelColumnSelect(dictType = DictTypeConstants.ERP_FINANCE_PAYABLE_BIZ_TYPE, i18n = true)
    private Integer bizType;

    /**
    * 业务编号
    */
    @ExcelProperty("业务编号")
    @ExcelI18n(i18nKey = "erp.financePayable.field.bizId")
    private Long bizId;

    /**
     * 业务单号
     */
    @ExcelProperty("业务单号")
    @ExcelI18n(i18nKey = "erp.financePayable.field.bizNo")
    private String bizNo;

    /**
     * 来源
     */
    @ExcelProperty(value = "来源", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.ERP_FINANCE_SOURCE_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "erp.financePayable.field.sourceType")
    private Integer sourceType;

    /**
    * 应付类型
    */
    @ExcelProperty(value = "应付类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.ERP_FINANCE_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "erp.financePayable.field.type")
    @I18nNotNull(i18nKey = "erp.financePayable.back.type.notNull", message = "应付类型不能为空")
    private Integer type;

    /**
     * 实际应付金额，单位：元
     */
    @ExcelProperty("实际应付金额")
    @ExcelI18n(i18nKey = "erp.financePayable.field.actualPrice")
    private BigDecimal actualPrice;

    /**
     * 本次付款（应付金额），单位：元
     */
    @ExcelProperty("应付金额")
    @ExcelI18n(i18nKey = "erp.financePayable.field.paymentPrice")
    private BigDecimal paymentPrice;

    /**
     * 附件
     */
    @ExcelProperty("附件")
    @ExcelI18n(i18nKey = "erp.financePayable.field.fileUrl")
    private String fileUrl;

    /**
    * 备注
    */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "erp.financePayable.field.remark")
    private String remark;

}
