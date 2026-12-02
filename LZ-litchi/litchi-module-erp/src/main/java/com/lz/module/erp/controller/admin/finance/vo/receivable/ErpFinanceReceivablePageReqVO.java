package com.lz.module.erp.controller.admin.finance.vo.receivable;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.annotation.Sortable;
import com.lz.framework.common.validation.i18n.I18nSize;

import java.math.BigDecimal;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.lz.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 应收单分页 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单分页 Request VO")
@Data
public class ErpFinanceReceivablePageReqVO extends PageParam {

    /**
    * 应收单号
    */
    @Schema(description = "应收单号")
    private String no;

    /**
    * 收款单编号
    */
    @Schema(description = "收款单编号", example = "4228")
    private Long receiptId;

    /**
    * 是否核销
    */
    @Schema(description = "是否核销")
    private Integer isVerification;

    /**
    * 审批状态
    */
    @Schema(description = "审批状态", example = "1")
    private Integer status;

    /**
    * 客户编号
    */
    @Schema(description = "客户编号", example = "4587")
    private Long customerId;

    /**
    * 业务类型
    */
    @Schema(description = "业务类型", example = "1")
    private Integer bizType;

    /**
    * 收款类型
    */
    @Schema(description = "收款类型", example = "1")
    private Integer type;

    /**
    * 应收总额
    */
    @Sortable(value = "total_price")
    @I18nSize(i18nKey = "erp.financeReceivable.back.totalPrice.size", min = 0, max = 2, message = "应收总额长度不能超过2")
    @Schema(description = "应收总额", example = "30517")
    private BigDecimal[] totalPrice;


    /**
    * 创建时间
    */
    @Sortable(value = "create_time")
    @I18nSize(i18nKey = "erp.financeReceivable.back.createTime.size", min = 0, max = 2, message = "创建时间长度不能超过2")
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
