package com.lz.framework.common.biz.crm.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 客户 Response VO")
@Data
public class CrmCustomerCommonVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Long id;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private String name;

    @Schema(description = "跟进状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Boolean followUpStatus;

    /**
     * 初次成交时间
     */
    @Schema(description = "初次成交时间")
    private LocalDateTime firstTransactionTime;

    @Schema(description = "最后跟进时间")
    private LocalDateTime contactLastTime;

    @Schema(description = "最后跟进内容", example = "吃饭、睡觉、打逗逗")
    private String contactLastContent;

    @Schema(description = "下次联系时间")
    private LocalDateTime contactNextTime;

    @Schema(description = "负责人的用户编号", example = "25682")
    private Long ownerUserId;

    @Schema(description = "锁定状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Boolean lockStatus;

    @Schema(description = "成交状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Boolean dealStatus;

    @Schema(description = "手机", example = "25682")
    private String mobile;

    @Schema(description = "电话", example = "25682")
    private String telephone;

    @Schema(description = "QQ", example = "25682")
    private String qq;

    @Schema(description = "wechat", example = "25682")
    private String wechat;

    @Schema(description = "email", example = "25682")
    private String email;

    @Schema(description = "地区编号", example = "1024")
    private String areaCode;

    @Schema(description = "详细地址", example = "北京市成华大道")
    private String detailAddress;

    @Schema(description = "所属行业", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Long industryId;

    @Schema(description = "客户等级", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Long level;

    @Schema(description = "客户来源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13563")
    private Long source;

    @Schema(description = "客户来源名称", example = "官网/广告投放")
    // 导出时已由 source 列（客户来源路径）体现，此处不再重复导出，避免两列内容相同
    private String sourceName;

    @Schema(description = "备注", example = "25682")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

    @Schema(description = "创建人", example = "1024")
    private String creator;

    @Schema(description = "距离加入公海时间", example = "1")
    private Long poolDay;

}
