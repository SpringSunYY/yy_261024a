package com.lz.module.crm.controller.admin.contract.vo.contract;

import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.module.crm.framework.operatelog.core.CrmBusinessParseFunction;
import com.lz.module.crm.framework.operatelog.core.CrmContactParseFunction;
import com.lz.module.crm.framework.operatelog.core.CrmCustomerParseFunction;
import com.lz.module.crm.framework.operatelog.core.SysAdminUserParseFunction;
import com.mzt.logapi.starter.annotation.DiffLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static com.lz.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理后台 - CRM 合同 + ERP 销售订单 创建/更新 Request VO
 *
 * <p>合同与销售订单为「同时创建、同时修改」的一体化数据，因此合并为一个 Request VO。
 * 产品列表使用 ERP 产品，并共用 ERP 销售订单项（erp_sale_order_items）。
 */
@Schema(description = "管理后台 - CRM 合同 + ERP 销售订单 创建/更新 Request VO")
@Data
public class CrmContractSaveReqVO {

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10430")
    private Long id;

    @Schema(description = "ERP 销售订单编号", example = "14570")
    private Long erpSaleOrderId;

    @Schema(description = "合同名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @DiffLogField(name = "合同名称")
    @I18nNotNull(i18nKey = "crm.contract.back.name.notNull", message = "合同名称不能为空")
    private String name;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18336")
    @DiffLogField(name = "客户", function = CrmCustomerParseFunction.NAME)
    @I18nNotNull(i18nKey = "crm.contract.back.customerId.notNull", message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "商机编号", example = "10864")
    @DiffLogField(name = "商机", function = CrmBusinessParseFunction.NAME)
    private Long businessId;

    @Schema(description = "负责人的用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "17144")
    @DiffLogField(name = "负责人", function = SysAdminUserParseFunction.NAME)
    @I18nNotNull(i18nKey = "crm.contract.back.ownerUserId.notNull", message = "负责人不能为空")
    private Long ownerUserId;

    @Schema(description = "下单日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @DiffLogField(name = "下单日期")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @I18nNotNull(i18nKey = "crm.contract.back.orderDate.notNull", message = "下单日期不能为空")
    private LocalDateTime orderDate;

    @Schema(description = "开始时间")
    @DiffLogField(name = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @DiffLogField(name = "结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime endTime;

    @Schema(description = "整单折扣", requiredMode = Schema.RequiredMode.REQUIRED, example = "55.00")
    @DiffLogField(name = "整单折扣")
    @I18nNotNull(i18nKey = "crm.contract.back.discountPercent.notNull", message = "整单折扣不能为空")
    private BigDecimal discountPercent;

    @Schema(description = "合同金额", example = "5617")
    @DiffLogField(name = "合同金额")
    private BigDecimal totalPrice;

    @Schema(description = "客户签约人编号", example = "18546")
    @DiffLogField(name = "客户签约人", function = CrmContactParseFunction.NAME)
    private Long signContactId;

    @Schema(description = "公司签约人", example = "14036")
    @DiffLogField(name = "公司签约人", function = SysAdminUserParseFunction.NAME)
    private Long signUserId;

    @Schema(description = "备注", example = "你猜")
    @DiffLogField(name = "备注")
    private String remark;

    // ========== ERP 销售订单相关 ==========

    @Schema(description = "销售员编号", example = "1888")
    private Long saleUserId;

    @Schema(description = "结算账户编号", example = "31189")
    private Long accountId;

    @Schema(description = "定金金额，单位：元", example = "7127")
    private BigDecimal depositPrice;

    @Schema(description = "附件地址", example = "https://www.iocoder.cn")
    private String fileUrl;

    @Schema(description = "产品列表", requiredMode = Schema.RequiredMode.REQUIRED)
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

        @Schema(description = "销售订单项编号", example = "11756")
        private Long id;

        @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20529")
        @I18nNotNull(i18nKey = "crm.contractProduct.back.productId.notNull", message = "产品编号不能为空")
        private Long productId;

        @Schema(description = "产品单位编号", example = "3113")
        private Long productUnitId;

        @Schema(description = "产品单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "123.00")
        @I18nNotNull(i18nKey = "crm.contractProduct.back.productPrice.notNull", message = "产品单价不能为空")
        private BigDecimal productPrice;

        @Schema(description = "产品数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "8911")
        @I18nNotNull(i18nKey = "crm.contractProduct.back.count.notNull", message = "产品数量不能为空")
        private BigDecimal count;

        @Schema(description = "税率，百分比", example = "13.00")
        private BigDecimal taxPercent;

        @Schema(description = "备注", example = "随便")
        private String remark;

    }

}
