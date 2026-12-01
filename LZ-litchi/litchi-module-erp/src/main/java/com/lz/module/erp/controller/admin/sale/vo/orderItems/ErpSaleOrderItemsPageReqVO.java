package com.lz.module.erp.controller.admin.sale.vo.orderItems;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.annotation.Sortable;
import com.lz.framework.common.validation.i18n.I18nSize;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.lz.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 发货通知单分页 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 发货通知单分页 Request VO")
@Data
public class ErpSaleOrderItemsPageReqVO extends PageParam {

    /**
     * 状态
     */
    @Schema(description = "状态", example = "2")
    private Integer status;

    /**
     * 出库状态
     */
    @Schema(description = "出库状态", example = "1,2")
    private List<Integer> outStatus;

    /**
     * 退货状态
     */
    @Schema(description = "退货状态", example = "1,2")
    private List<Integer> returnStatus;

    /**
    * CRM 合同编号
    */
    @Schema(description = "CRM 合同编号", example = "4271")
    private Long crmContractId;

    /**
    * 数量
    */
    @Sortable(value = "count")
    @I18nSize(i18nKey = "erp.saleOrderItems.back.count.size", min = 0, max = 2, message = "数量长度不能超过2")
    @Schema(description = "数量", example = "27078")
    private BigDecimal[] count;

    /**
    * 备注
    */
    @Schema(description = "备注", example = "你猜")
    private String remark;

    /**
    * 销售出库数量
    */
    @Sortable(value = "out_count")
    @I18nSize(i18nKey = "erp.saleOrderItems.back.outCount.size", min = 0, max = 2, message = "销售出库数量长度不能超过2")
    @Schema(description = "销售出库数量", example = "14009")
    private BigDecimal[] outCount;

    /**
    * 销售退货数量
    */
    @Sortable(value = "return_count")
    @I18nSize(i18nKey = "erp.saleOrderItems.back.returnCount.size", min = 0, max = 2, message = "销售退货数量长度不能超过2")
    @Schema(description = "销售退货数量", example = "12901")
    private BigDecimal[] returnCount;

    /**
    * 创建时间
    */
    @Sortable(value = "create_time")
    @I18nSize(i18nKey = "erp.saleOrderItems.back.createTime.size", min = 0, max = 2, message = "创建时间长度不能超过2")
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
