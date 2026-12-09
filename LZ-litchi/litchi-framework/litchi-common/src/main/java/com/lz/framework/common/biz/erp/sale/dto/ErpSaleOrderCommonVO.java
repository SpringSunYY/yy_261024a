package com.lz.framework.common.biz.erp.sale.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ERP 销售订单 Response DTO
 *
 * @author YY
 */
@Schema(description = "ERP 销售订单 Response DTO")
@Data
public class ErpSaleOrderCommonVO {

    @Schema(description = "销售订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "17386")
    private Long id;

    @Schema(description = "CRM 合同编号", example = "10430")
    private Long crmContractId;

    @Schema(description = "销售订单号", example = "SO202611260001")
    private String no;

    @Schema(description = "销售状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "客户编号（CRM 客户）", requiredMode = Schema.RequiredMode.REQUIRED, example = "18336")
    private Long customerId;

    @Schema(description = "结算账户编号", example = "31189")
    private Long accountId;

    @Schema(description = "销售员编号", example = "1888")
    private Long saleUserId;

    @Schema(description = "下单时间")
    private LocalDateTime orderTime;

    @Schema(description = "合计数量", example = "100.00")
    private BigDecimal totalCount;

    @Schema(description = "合计产品价格，单位：元", example = "1000.00")
    private BigDecimal totalProductPrice;

    @Schema(description = "合计税额，单位：元", example = "130.00")
    private BigDecimal totalTaxPrice;

    @Schema(description = "优惠率，百分比", example = "10.00")
    private BigDecimal discountPercent;

    @Schema(description = "优惠金额，单位：元", example = "113.00")
    private BigDecimal discountPrice;

    @Schema(description = "订单总金额，单位：元", example = "1017.00")
    private BigDecimal totalPrice;

    @Schema(description = "定金金额，单位：元", example = "7127")
    private BigDecimal depositPrice;

    @Schema(description = "已收金额，单位：元", example = "7127")
    private BigDecimal receiptPrice;

    @Schema(description = "附件地址")
    private String fileUrl;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "订单项列表")
    private List<Item> items;

    @Schema(description = "订单项")
    @Data
    public static class Item {

        @Schema(description = "订单项编号", example = "11756")
        private Long id;

        @Schema(description = "CRM 合同编号", example = "4271")
        private Long crmContractId;

        @Schema(description = "销售订单编号", example = "17386")
        private Long orderId;

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3113")
        private Long productId;

        @Schema(description = "产品名称", example = "李四")
        private String productName;

        @Schema(description = "产品条码", example = "307847551")
        private String productBarCode;

        @Schema(description = "产品单位编号", example = "3113")
        private Long productUnitId;

        @Schema(description = "产品单位名称", example = "个")
        private String productUnitName;

        @Schema(description = "产品单价", example = "100.00")
        private BigDecimal productPrice;

        @Schema(description = "产品数量", example = "100.00")
        private BigDecimal count;

        @Schema(description = "总价，单位：元", example = "10000.00")
        private BigDecimal totalPrice;

        @Schema(description = "税率，百分比", example = "13.00")
        private BigDecimal taxPercent;

        @Schema(description = "税额，单位：元", example = "1300.00")
        private BigDecimal taxPrice;

        @Schema(description = "备注")
        private String remark;

        @Schema(description = "销售出库数量", example = "0.00")
        private BigDecimal outCount;

        @Schema(description = "销售退货数量", example = "0.00")
        private BigDecimal returnCount;

    }

}
