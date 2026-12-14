package com.lz.framework.common.biz.crm.contract.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 合同 Response VO
 *
 * <p>供 ERP 侧等其它模块查询合同信息使用（例如 ERP 销售订单展示合同编号、审批状态）。
 *
 * @author YY
 */
@Schema(description = "CRM 合同 Response VO")
@Data
public class CrmContractCommonVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10430")
    private Long id;

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "HT202611260001")
    private String no;

    @Schema(description = "合同名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "年度采购合同")
    private String name;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18336")
    private Long customerId;

    @Schema(description = "ERP 销售订单编号", example = "17386")
    private Long erpSaleOrderId;

    @Schema(description = "商机编号", example = "10864")
    private Long businessId;

    @Schema(description = "负责人的用户编号", example = "25682")
    private Long ownerUserId;

    @Schema(description = "工作流编号", example = "1043")
    private String processInstanceId;

    @Schema(description = "审批状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer auditStatus;

    @Schema(description = "下单日期")
    private LocalDateTime orderDate;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "产品总金额，单位：元", example = "19510.00")
    private BigDecimal totalProductPrice;

    @Schema(description = "整单折扣", example = "10.00")
    private BigDecimal discountPercent;

    @Schema(description = "合同总金额，单位：元", example = "5617.00")
    private BigDecimal totalPrice;

    @Schema(description = "已回款金额，单位：元", example = "2000.00")
    private BigDecimal totalReceivablePrice;

    @Schema(description = "未回款金额，单位：元", example = "3617.00")
    private BigDecimal totalUnReceivablePrice;

    @Schema(description = "客户签约人编号", example = "18546")
    private Long signContactId;

    @Schema(description = "公司签约人编号", example = "14036")
    private Long signUserId;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "创建人", example = "25682")
    private String creator;

}
