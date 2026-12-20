package com.lz.module.crm.service.permission.bo;

import com.lz.framework.common.validation.InEnum;
import com.lz.module.crm.enums.common.CrmBizTypeEnum;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;

/**
 * 数据权限转移 Request BO
 *
 * @author HUIHUI
 */
@Data
@NoArgsConstructor
public class CrmPermissionTransferReqBO {

    /**
     * 当前登录用户编号
     */
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    /**
     * CRM 类型
     */
    @NotNull(message = "Crm 类型不能为空")
    @InEnum(CrmBizTypeEnum.class)
    private Integer bizType;
    /**
     * 数据编号
     */
    @NotNull(message = "CRM 数据编号不能为空")
    private Long bizId;

    /**
     * 新负责人的用户编号
     */
    @NotNull(message = "新负责人的用户编号不能为空")
    private Long newOwnerUserId;

    /**
     * 老负责人的用户编号
     *
     * <p>用于查询并降级 / 移除老负责人权限；必须传业务对象的原负责人，不一定等于当前登录用户。
     */
    @NotNull(message = "老负责人的用户编号不能为空")
    private Long oldOwnerUserId;

    /**
     * 老负责人加入团队后的权限级别。如果 null 说明移除
     *
     * 关联 {@link CrmPermissionLevelEnum}
     */
    private Long oldOwnerPermissionLevel;

    /**
     * 是否校验当前用户的转移权限。客户连带转移关联业务时为 false
     */
    private boolean validatePermission = true;

    public CrmPermissionTransferReqBO(Long userId, Long oldOwnerUserId, Integer bizType, Long bizId, Long newOwnerUserId,
                                      Long oldOwnerPermissionLevel) {
        this.userId = userId;
        this.oldOwnerUserId = oldOwnerUserId;
        this.bizType = bizType;
        this.bizId = bizId;
        this.newOwnerUserId = newOwnerUserId;
        this.oldOwnerPermissionLevel = oldOwnerPermissionLevel;
    }

}
