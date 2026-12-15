package com.lz.module.erp.controller.admin.finance.vo.account;

import com.lz.framework.common.annotation.Sortable;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.validation.i18n.I18nSize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@Schema(description = "管理后台 - ERP 结算账户分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpAccountPageReqVO extends PageParam {

    @Schema(description = "账户编号", example = "1024")
    private Long id;

    @Schema(description = "账户编码", example = "A88")
    private String no;

    @Schema(description = "账户名称", example = "张三")
    private String name;

    /**
     * 账户余额，单位：元
     */
    @Sortable(value = "account_balance")
    @I18nSize(i18nKey = "erp.account.back.accountBalance.size", min = 0, max = 2, message = "账户余额，单位：元长度不能超过2")
    @Schema(description = "账户余额，单位：元")
    private BigDecimal[] accountBalance;

    /**
     * 支付金额，单位：元
     */
    @Sortable(value = "payment_balance")
    @I18nSize(i18nKey = "erp.account.back.paymentBalance.size", min = 0, max = 2, message = "支付金额，单位：元长度不能超过2")
    @Schema(description = "支付金额，单位：元")
    private BigDecimal[] paymentBalance;

    /**
     * 收款金额，单位：元
     */
    @Sortable(value = "receipt_balance")
    @I18nSize(i18nKey = "erp.account.back.receiptBalance.size", min = 0, max = 2, message = "收款金额，单位：元长度不能超过2")
    @Schema(description = "收款金额，单位：元")
    private BigDecimal[] receiptBalance;


    @Schema(description = "备注", example = "随便")
    private String remark;

}
