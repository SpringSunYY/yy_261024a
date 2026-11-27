package com.lz.framework.common.biz.erp.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * ERP 产品 Response VO
 *
 * @author YY
 */
@Schema(description = "ERP 产品 Response VO")
@Data
public class ErpProductCommonVO {

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20529")
    private Long id;

    @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
    private String name;

    @Schema(description = "产品条码", example = "307847551")
    private String barCode;

    @Schema(description = "产品分类编号", example = "1")
    private Long categoryId;

    @Schema(description = "单位编号", example = "1")
    private Long unitId;

    @Schema(description = "单位名称", example = "箱")
    private String unitName;

    @Schema(description = "产品状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "产品规格", example = "红色")
    private String standard;

    @Schema(description = "保质期天数", example = "365")
    private Integer expiryDay;

    @Schema(description = "基础重量（kg）", example = "1.00")
    private BigDecimal weight;

    @Schema(description = "采购价格，单位：元", example = "10.00")
    private BigDecimal purchasePrice;

    @Schema(description = "销售价格，单位：元", example = "20.00")
    private BigDecimal salePrice;

    @Schema(description = "最低价格，单位：元", example = "5.00")
    private BigDecimal minPrice;

}
