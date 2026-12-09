package com.lz.module.erp.controller.admin.finance.vo.payable;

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
 * 应付单分页 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单分页 Request VO")
@Data
public class ErpFinancePayablePageReqVO extends PageParam {

    /**
    * 应付单号
    */
    @Schema(description = "应付单号")
    private String no;

    /**
    * 付款单号
    */
    @Schema(description = "付款单号", example = "16600")
    private Long paymentId;

    /**
    * 是否核销
    */
    @Schema(description = "是否核销")
    private Integer isVerification;

    /**
    * 审批状态
    */
    @Schema(description = "审批状态", example = "2")
    private Integer status;

    /**
    * 供应商编号
    */
    @Schema(description = "供应商编号", example = "5640")
    private Long supplierId;

    /**
    * 业务类型
    */
    @Schema(description = "业务类型", example = "1")
    private Integer bizType;

    /**
    * 业务单号
    */
    @Schema(description = "业务单号")
    private String bizNo;

    /**
     * 应付类型
     */
    @Schema(description = "应付类型", example = "1")
    private Integer type;

    /**
     * 实际应付金额
     */
    @Sortable(value = "actual_price")
    @I18nSize(i18nKey = "erp.financePayable.back.actualPrice.size", min = 0, max = 2, message = "实际应付金额长度不能超过2")
    @Schema(description = "实际应付金额", example = "30152")
    private BigDecimal[] actualPrice;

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

    /**
    * 创建时间
    */
    @Sortable(value = "create_time")
    @I18nSize(i18nKey = "erp.financePayable.back.createTime.size", min = 0, max = 2, message = "创建时间长度不能超过2")
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
