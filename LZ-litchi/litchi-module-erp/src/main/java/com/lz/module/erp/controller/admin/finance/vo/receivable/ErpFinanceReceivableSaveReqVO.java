package com.lz.module.erp.controller.admin.finance.vo.receivable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.lz.framework.common.validation.i18n.I18nNotNull;

import java.math.BigDecimal;

/**
 * 应收单新增/修改 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应收单新增/修改 Request VO")
@Data
public class ErpFinanceReceivableSaveReqVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3790")
    private Long id;

    /**
     * 应收单号
     *
     * <p>由系统自动生成，前端无需传递
     */
    @Schema(description = "应收单号")
    private String no;

    /**
     * 收款单编号
     *
     * <p>收款单核销时由系统回填，前端无需传递
     */
    @Schema(description = "收款单编号", example = "4228")
    private Long receiptId;

    /**
     * 客户编号
     */
    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4587")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.customerId.notNull", message = "客户编号不能为空")
    private Long customerId;

    /**
     * 业务类型
     *
     * <p>不填表示该应收单尚未绑定具体业务单据
     */
    @Schema(description = "业务类型", example = "21")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", example = "23333")
    private Long bizId;

    /**
     * 业务单号
     */
    @Schema(description = "业务单号", example = "XSCK20240213000001")
    private String bizNo;

    /**
     * 来源
     *
     * <p>0=系统生成 1=手动添加，由后端根据场景自动设置，前端无需传递
     */
    @Schema(description = "来源", example = "1")
    private Integer sourceType;

    /**
     * 收款类型
     */
    @Schema(description = "收款类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.type.notNull", message = "收款类型不能为空")
    private Integer type;

    /**
     * 本次收款（应收金额），单位：元
     *
     * <p>手动新增应收单时，由用户填写的应收金额。
     * 实际应收金额（扣除定金抵扣后）由系统计算，前端无需传递。
     */
    @Schema(description = "本次收款", requiredMode = Schema.RequiredMode.REQUIRED, example = "30517")
    @I18nNotNull(i18nKey = "erp.financeReceivable.back.receiptPrice.notNull", message = "应收金额不能为空")
    private BigDecimal receiptPrice;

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

}
