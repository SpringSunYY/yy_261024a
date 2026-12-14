package com.lz.module.crm.controller.admin.contract.vo.contract;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - CRM 合同 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CrmContractRespVO {

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10430")
    @ExcelProperty("合同编号")
    @ExcelI18n(i18nKey = "crm.contract.field.id")
    private Long id;

    @Schema(description = "合同名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("合同名称")
    @ExcelI18n(i18nKey = "crm.contract.field.name")
    private String name;

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20230101")
    @ExcelProperty("合同编号")
    @ExcelI18n(i18nKey = "crm.contract.field.no")
    private String no;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18336")
    @ExcelProperty("客户编号")
    @ExcelI18n(i18nKey = "crm.contract.field.customerId")
    private Long customerId;
    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "18336")
    @ExcelProperty("客户名称")
    @ExcelI18n(i18nKey = "crm.contract.field.customerName")
    private String customerName;

    /**
     * ERP 销售订单
     */
    @ExcelProperty("ERP 销售订单")
    @ExcelI18n(i18nKey = "crm.contract.field.erpSaleOrderId")
    private Long erpSaleOrderId;

    // ========== ERP 销售订单相关 ==========

    @Schema(description = "销售员编号", example = "1888")
    private Long saleUserId;

    @Schema(description = "结算账户编号", example = "31189")
    private Long accountId;

    @Schema(description = "定金金额，单位：元", example = "7127")
    private BigDecimal depositPrice;

    @Schema(description = "附件地址", example = "https://www.iocoder.cn")
    private String fileUrl;

    @Schema(description = "ERP 销售订单号", example = "SO202611260001")
    private String erpSaleOrderNo;

    @Schema(description = "商机编号", example = "10864")
    @ExcelProperty("商机编号")
    @ExcelI18n(i18nKey = "crm.contract.field.businessId")
    private Long businessId;
    @Schema(description = "商机名称", example = "10864")
    @ExcelProperty("商机名称")
    @ExcelI18n(i18nKey = "crm.contract.field.businessName")
    private String businessName;

    @Schema(description = "最后跟进时间")
    @ExcelProperty("最后跟进时间")
    @ExcelI18n(i18nKey = "crm.contract.field.contactLastTime")
    private LocalDateTime contactLastTime;

    @Schema(description = "负责人的用户编号", example = "25682")
    @ExcelProperty("负责人的用户编号")
    @ExcelI18n(i18nKey = "crm.contract.field.ownerUserId")
    private Long ownerUserId;
    @Schema(description = "负责人名字", example = "25682")
    @ExcelProperty("负责人名字")
    @ExcelI18n(i18nKey = "crm.contract.field.ownerUserName")
    private String ownerUserName;
    @Schema(description = "负责人部门")
    @ExcelProperty("负责人部门")
    @ExcelI18n(i18nKey = "crm.contract.field.ownerUserDeptName")
    private String ownerUserDeptName;

    @Schema(description = "工作流编号", example = "1043")
    @ExcelProperty("工作流编号")
    @ExcelI18n(i18nKey = "crm.contract.field.processInstanceId")
    private String processInstanceId;

    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("审批状态")
    @ExcelI18n(i18nKey = "crm.contract.field.auditStatus")
    private Integer auditStatus;

    @Schema(description = "下单日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("下单日期")
    @ExcelI18n(i18nKey = "crm.contract.field.orderDate")
    private LocalDateTime orderDate;

    @Schema(description = "开始时间")
    @ExcelProperty("开始时间")
    @ExcelI18n(i18nKey = "crm.contract.field.startTime")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @ExcelProperty("结束时间")
    @ExcelI18n(i18nKey = "crm.contract.field.endTime")
    private LocalDateTime endTime;

    @Schema(description = "产品总金额", example = "19510")
    @ExcelProperty("产品总金额")
    @ExcelI18n(i18nKey = "crm.contract.field.totalProductPrice")
    private BigDecimal totalProductPrice;

    @Schema(description = "整单折扣")
    @ExcelProperty("整单折扣")
    @ExcelI18n(i18nKey = "crm.contract.field.discountPercent")
    private BigDecimal discountPercent;

    @Schema(description = "合同金额", example = "5617")
    @ExcelProperty("合同金额")
    @ExcelI18n(i18nKey = "crm.contract.field.totalPrice")
    private BigDecimal totalPrice;

    @Schema(description = "已回款金额", example = "5617")
    @ExcelProperty("已回款金额")
    @ExcelI18n(i18nKey = "crm.contract.field.totalReceivablePrice")
    private BigDecimal totalReceivablePrice;

    @Schema(description = "未回款金额", example = "5617")
    @ExcelProperty("未回款金额")
    @ExcelI18n(i18nKey = "crm.contract.field.totalUnReceivablePrice")
    private BigDecimal totalUnReceivablePrice;

    @Schema(description = "客户签约人编号", example = "18546")
    private Long signContactId;
    @Schema(description = "客户签约人", example = "小豆")
    @ExcelProperty("客户签约人")
    @ExcelI18n(i18nKey = "crm.contract.field.signContactName")
    private String signContactName;

    @Schema(description = "公司签约人", example = "14036")
    private Long signUserId;
    @Schema(description = "公司签约人", example = "小明")
    @ExcelProperty("公司签约人")
    @ExcelI18n(i18nKey = "crm.contract.field.signUserName")
    private String signUserName;

    @Schema(description = "备注", example = "你猜")
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "crm.contract.field.remark")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    @ExcelI18n(i18nKey = "crm.contract.field.createTime")
    private LocalDateTime createTime;

    @Schema(description = "创建人", example = "25682")
    @ExcelProperty("创建人")
    @ExcelI18n(i18nKey = "crm.contract.field.creator")
    private String creator;

    @Schema(description = "创建人名字", example = "test")
    @ExcelProperty("创建人名字")
    @ExcelI18n(i18nKey = "crm.contract.field.creatorName")
    private String creatorName;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    @ExcelI18n(i18nKey = "crm.contract.field.updateTime")
    private LocalDateTime updateTime;

    @Schema(description = "产品列表")
    private List<Product> products;

    /**
     * 产品列表
     *
     * <p>使用 ERP 产品（erp_product），并共用 ERP 销售订单项（erp_sale_order_items）。
     */
    @Schema(description = "产品列表")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Product {

        @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "888")
        private Long id;

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20529")
        private Long productId;
        @Schema(description = "产品名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "李四")
        private String productName;
        @Schema(description = "产品条码", requiredMode = Schema.RequiredMode.REQUIRED, example = "A9985")
        private String productBarCode;
        @Schema(description = "产品单位编号", example = "3113")
        private Long productUnitId;
        @Schema(description = "产品单位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "盒")
        private String productUnitName;

        @Schema(description = "产品单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "123.00")
        private BigDecimal productPrice;

        @Schema(description = "产品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "8911")
        private BigDecimal count;

        @Schema(description = "总计价格", requiredMode = Schema.RequiredMode.REQUIRED, example = "123.00")
        private BigDecimal totalPrice;

        @Schema(description = "税率，百分比", example = "13.00")
        private BigDecimal taxPercent;

        @Schema(description = "税额，单位：元", example = "15.99")
        private BigDecimal taxPrice;

        @Schema(description = "备注", example = "随便")
        private String remark;

        // ========== 销售出库 ==========

        @Schema(description = "销售出库数量", example = "0.00")
        private BigDecimal outCount;

        // ========== 销售退货（入库）） ==========

        @Schema(description = "销售退货数量", example = "0.00")
        private BigDecimal returnCount;

    }

}
