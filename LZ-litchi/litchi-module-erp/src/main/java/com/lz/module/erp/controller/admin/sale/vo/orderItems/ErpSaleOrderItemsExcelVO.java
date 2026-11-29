package com.lz.module.erp.controller.admin.sale.vo.orderItems;
import com.alibaba.excel.annotation.ExcelProperty;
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
 * 发货通知单 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 发货通知单Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class ErpSaleOrderItemsExcelVO {
    /**
     * 出库状态
     */
    @ExcelProperty(value = "出库状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = "erp_sale_order_items_status", i18n = true)
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.status")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.status.notNull", message = "出库状态不能为空")
    private Integer status;

    /**
    * CRM 合同编号
    */
    @ExcelProperty("CRM 合同编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.crmContractId")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.crmContractId.notNull", message = "CRM 合同编号不能为空")
    private Long crmContractId;

    /**
    * 销售订单编号
    */
    @ExcelProperty("销售订单编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.orderId")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.orderId.notNull", message = "销售订单编号不能为空")
    private Long orderId;

    /**
    * 产品编号
    */
    @ExcelProperty("产品编号")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.productId")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.productId.notNull", message = "产品编号不能为空")
    private Long productId;

    /**
    * 产品单位单位
    */
    @ExcelProperty("产品单位单位")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.productUnitId")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.productUnitId.notNull", message = "产品单位单位不能为空")
    private Long productUnitId;


    /**
    * 数量
    */
    @ExcelProperty("数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.count")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.count.notNull", message = "数量不能为空")
    private BigDecimal count;

    /**
    * 备注
    */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.remark")
    private String remark;

    /**
    * 销售出库数量
    */
    @ExcelProperty("销售出库数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.outCount")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.outCount.notNull", message = "销售出库数量不能为空")
    private BigDecimal outCount;

    /**
    * 销售退货数量
    */
    @ExcelProperty("销售退货数量")
    @ExcelI18n(i18nKey = "erp.saleOrderItems.field.returnCount")
    @I18nNotNull(i18nKey = "erp.saleOrderItems.back.returnCount.notNull", message = "销售退货数量不能为空")
    private BigDecimal returnCount;

}
