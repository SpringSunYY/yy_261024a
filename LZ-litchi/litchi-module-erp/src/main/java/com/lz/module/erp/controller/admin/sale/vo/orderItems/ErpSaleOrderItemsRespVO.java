package com.lz.module.erp.controller.admin.sale.vo.orderItems;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发货通知单 Response VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 发货通知单 Response VO")
@Data
public class ErpSaleOrderItemsRespVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3279")
    private Long id;

    /**
     * 状态
     *
     * <p>与所属销售订单的审核状态保持一致。
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer status;

    /**
     * 出库状态
     */
    @Schema(description = "出库状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer outStatus;

    /**
     * 退货状态
     */
    @Schema(description = "退货状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer returnStatus;

    /**
     * CRM 合同编号
     */
    @Schema(description = "CRM 合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4271")
    private Long crmContractId;

    /**
     * CRM 合同号
     */
    @Schema(description = "CRM 合同号", requiredMode = Schema.RequiredMode.REQUIRED, example = "HT202611260001")
    private String crmContractNo;

    /**
     * 销售订单编号
     */
    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31726")
    private Long orderId;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号", requiredMode = Schema.RequiredMode.REQUIRED, example = "XSDD20260520000001")
    private String orderNo;

    /**
     * 产品编号
     */
    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31410")
    private Long productId;

    /**
     * 产品名称
     */
    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    private String productName;

    /**
     * 产品条码
     */
    @Schema(description = "产品条码", requiredMode = Schema.RequiredMode.REQUIRED, example = "X110")
    private String productBarCode;

    /**
     * 产品单位单位
     */
    @Schema(description = "产品单位", requiredMode = Schema.RequiredMode.REQUIRED, example = "7918")
    private Long productUnitId;

    /**
     * 产品单位名称
     */
    @Schema(description = "产品单位", requiredMode = Schema.RequiredMode.REQUIRED, example = "个")
    private String productUnitName;

    /**
     * 数量
     */
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "27078")
    private BigDecimal count;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "你猜")
    private String remark;

    /**
     * 销售出库数量
     */
    @Schema(description = "销售出库数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "14009")
    private BigDecimal outCount;

    /**
     * 销售退货数量
     */
    @Schema(description = "销售退货数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "12901")
    private BigDecimal returnCount;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
