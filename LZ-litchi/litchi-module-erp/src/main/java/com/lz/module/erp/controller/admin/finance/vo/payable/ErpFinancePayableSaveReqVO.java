package com.lz.module.erp.controller.admin.finance.vo.payable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;

import java.math.BigDecimal;

/**
 * 应付单新增/修改 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 应付单新增/修改 Request VO")
@Data
public class ErpFinancePayableSaveReqVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "21825")
    private Long id;

    /**
     * 应付单号
     *
     * <p>由系统自动生成，前端无需传递
     */
    @Schema(description = "应付单号")
    private String no;

    /**
     * 付款单号
     *
     * <p>付款单核销时由系统回填，前端无需传递
     */
    @Schema(description = "付款单号", example = "16600")
    private Long paymentId;

    /**
     * 供应商编号
     */
    @Schema(description = "供应商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5640")
    @I18nNotNull(i18nKey = "erp.financePayable.back.supplierId.notNull", message = "供应商编号不能为空")
    private Long supplierId;

    /**
     * 业务类型
     *
     * <p>不填表示该应付单尚未绑定具体业务单据
     */
    @Schema(description = "业务类型", example = "11")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", example = "8676")
    private Long bizId;

    /**
     * 业务单号
     */
    @Schema(description = "业务单号", example = "CGRK20240213000001")
    private String bizNo;

    /**
     * 来源
     *
     * <p>0=系统生成 1=手动添加，由后端根据场景自动设置，前端无需传递
     */
    @Schema(description = "来源", example = "1")
    private Integer sourceType;

    /**
     * 应付类型
     */
    @Schema(description = "应付类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "erp.financePayable.back.type.notNull", message = "应付类型不能为空")
    private Integer type;

    /**
     * 本次付款（应付金额），单位：元
     *
     * <p>手动新增应付单时，由用户填写的应付金额。
     * 实际应付金额（扣除定金抵扣后）由系统计算，前端无需传递。
     */
    @Schema(description = "本次付款", requiredMode = Schema.RequiredMode.REQUIRED, example = "30152")
    @I18nNotNull(i18nKey = "erp.financePayable.back.paymentPrice.notNull", message = "应付金额不能为空")
    private BigDecimal paymentPrice;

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
