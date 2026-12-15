package com.lz.module.crm.controller.admin.ownerRecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * CRM 负责人流转记录 Response VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - CRM 负责人流转记录 Response VO")
@Data
public class CrmOwnerRecordRespVO {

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
    private Integer actionType;

    /**
     * 业务名称（根据 bizType + bizId 回显）
     */
    @Schema(description = "业务名称")
    private String bizName;

    /**
     * 分配类型
     */
    @Schema(description = "分配类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer assignType;

    /**
     * 老负责人
     */
    @Schema(description = "老负责人", example = "21724")
    private Long oldOwnerUserId;

    /**
     * 老负责人姓名（回显）
     */
    @Schema(description = "老负责人姓名")
    private String oldOwnerUserName;

    /**
     * 当前负责人
     */
    @Schema(description = "当前负责人", requiredMode = Schema.RequiredMode.REQUIRED, example = "29864")
    private Long currentOwnerUserId;

    /**
     * 当前负责人姓名（回显）
     */
    @Schema(description = "当前负责人姓名")
    private String currentOwnerUserName;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "你猜")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
