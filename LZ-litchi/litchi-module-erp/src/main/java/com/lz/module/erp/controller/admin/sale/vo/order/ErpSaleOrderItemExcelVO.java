package com.lz.module.erp.controller.admin.sale.vo.order;

import com.alibaba.excel.annotation.ExcelProperty;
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
import java.time.LocalDateTime;

/**
 * 销售订单明细 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 销售订单明细Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class ErpSaleOrderItemExcelVO {

    /**
     * 编号
     */
    @ExcelProperty("编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.id")
    private Long id;

    /**
     * 状态（与销售订单审核状态一致）
     */
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = "common_audit_status", i18n = true)
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.status")
    private Integer status;

    /**
     * 出库状态
     */
    @ExcelProperty(value = "出库状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.ERP_SALE_ORDER_ITEMS_OUT_STATUS, i18n = true)
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.outStatus")    private Integer outStatus;

    /**
     * 退货状态
     */
    @ExcelProperty(value = "退货状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.ERP_SALE_ORDER_ITEMS_RETURN_STATUS, i18n = true)
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.returnStatus")
    private Integer returnStatus;

    /**
     * CRM 合同编号
     */
    @ExcelProperty("合同编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.crmContractId")
    private Long crmContractId;

    /**
     * CRM 合同号
     */
    @ExcelProperty("CRM 合同号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.crmContractNo")
    private String crmContractNo;

    /**
     * 销售订单编号
     */
    @ExcelProperty("销售订单编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.orderId")
    private Long orderId;

    /**
     * 销售订单号
     */
    @ExcelProperty("销售订单号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.orderNo")
    private String orderNo;

    /**
     * 产品编号
     */
    @ExcelProperty("产品编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productId")    private Long productId;

    /**
     * 产品名称
     */
    @ExcelProperty("产品名称")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productName")
    private String productName;

    /**
     * 产品条码
     */
    @ExcelProperty("产品条码")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productBarCode")
    private String productBarCode;

    /**
     * 产品单位单位
     */
    @ExcelProperty("产品单位单位")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productUnitId")    private Long productUnitId;

    /**
     * 产品单位名称
     */
    @ExcelProperty("产品单位")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productUnitName")
    private String productUnitName;

    /**
     * 产品单价
     */
    @ExcelProperty("产品单价")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.productPrice")
    private BigDecimal productPrice;

    /**
     * 数量
     */
    @ExcelProperty("数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.count")    private BigDecimal count;

    /**
     * 总价
     */
    @ExcelProperty("总价")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.totalPrice")
    private BigDecimal totalPrice;

    /**
     * 税率，百分比
     */
    @ExcelProperty("税率")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.taxPercent")
    private BigDecimal taxPercent;

    /**
     * 税额，单位：元
     */
    @ExcelProperty("税额")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.taxPrice")
    private BigDecimal taxPrice;

    /**
     * 备注
     */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.remark")
    private String remark;

    /**
     * 销售出库数量
     */
    @ExcelProperty("销售出库数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.outCount")    private BigDecimal outCount;

    /**
     * 销售退货数量
     */
    @ExcelProperty("销售退货数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.returnCount")    private BigDecimal returnCount;

    /**
     * 创建时间
     */
    @ExcelProperty("创建时间")
    @ExcelI18n(i18nKey = "erp.saleOrderItem.field.createTime")
    private LocalDateTime createTime;

}
