package com.lz.module.crm.controller.admin.contract.vo.contract;

import com.lz.framework.common.validation.InEnum;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - CRM 合同转移 Request VO")
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class CrmContractTransferReqVO {

    @Schema(description = "合同编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10430")
    @I18nNotNull(i18nKey = "crm.contract.back.id.notNull", message = "联系人编号不能为空")
    private Long id;

    @Schema(description = "新负责人的用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10430")
    @I18nNotNull(i18nKey = "crm.contract.back.newOwnerUserId.notNull", message = "新负责人的用户编号不能为空")
    private Long newOwnerUserId;

    @Schema(description = "老负责人加入团队后的权限级别", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @InEnum(value = CrmPermissionLevelEnum.class)
    private Long oldOwnerPermissionLevel;

    /**
     * 分配类型（内部使用，非前端入参）：1手动分配 2自动分配。
     * 客户转移/自动流转连带转移关联业务时由客户侧回填，决定流转记录的分配类型；为空时按手动分配处理。
     */
    @io.swagger.v3.oas.annotations.media.Schema(hidden = true)
    private Integer assignType;

    public CrmContractTransferReqVO(Long id, Long newOwnerUserId, Long oldOwnerPermissionLevel) {
        this.id = id;
        this.newOwnerUserId = newOwnerUserId;
        this.oldOwnerPermissionLevel = oldOwnerPermissionLevel;
    }

}
