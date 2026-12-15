package com.lz.module.crm.controller.admin.ownerRecord.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.annotation.Sortable;
import com.lz.framework.common.validation.i18n.I18nSize;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static com.lz.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * CRM 负责人流转记录分页 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - CRM 负责人流转记录分页 Request VO")
@Data
public class CrmOwnerRecordPageReqVO extends PageParam {

    /**
    * 业务类型
    */
    @Schema(description = "业务类型", example = "1")
    private Integer bizType;

    /**
    * 业务编号
    */
    @Schema(description = "业务编号", example = "1")
    private Long bizId;

    /**
    * 动作类型
    */
    @Schema(description = "动作类型", example = "1")
    private Integer actionType;

    /**
    * 分配类型
    */
    @Schema(description = "分配类型", example = "1")
    private Integer assignType;

    /**
    * 创建时间
    */
    @Sortable(value = "create_time")
    @I18nSize(i18nKey = "crm.ownerRecord.back.createTime.size", min = 0, max = 2, message = "创建时间长度不能超过2")
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}