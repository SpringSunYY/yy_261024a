package com.lz.module.crm.controller.admin.ownerRecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import jakarta.validation.constraints.*;

/**
 * CRM 负责人流转记录新增/修改 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - CRM 负责人流转记录新增/修改 Request VO")
@Data
public class CrmOwnerRecordSaveReqVO {

    /**
     * 编号
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "14749")
    private Long id;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", example = "1")
    private Integer bizType;

    /**
     * 业务编号
     */
    @Schema(description = "业务编号", example = "13847")
    private Long bizId;

    /**
     * 动作类型
     */
    @Schema(description = "动作类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.actionType.notNull", message = "动作类型不能为空")
    private Integer actionType;

    /**
     * 分配类型
     */
    @Schema(description = "分配类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.assignType.notNull", message = "分配类型不能为空")
    private Integer assignType;

    /**
     * 老负责人
     */
    @Schema(description = "老负责人", example = "21724")
    private Long oldOwnerUserId;

    /**
     * 当前负责人
     */
    @Schema(description = "当前负责人", requiredMode = Schema.RequiredMode.REQUIRED, example = "29864")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.currentOwnerUserId.notNull", message = "当前负责人不能为空")
    private Long currentOwnerUserId;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "你猜")
    private String remark;

}