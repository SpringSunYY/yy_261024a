package com.lz.module.crm.controller.admin.ownerRecord.vo;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.framework.excel.core.annotations.ExcelColumnSelect;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import com.lz.framework.excel.core.convert.DictConvert;
import com.lz.module.crm.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * CRM 负责人流转记录 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - CRM 负责人流转记录Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class CrmOwnerRecordExcelVO {

    /**
    * 业务类型
    */
    @ExcelProperty(value = "业务类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.CRM_OWNER_RECORD_BIZ_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.bizType")
    private Integer bizType;

    /**
    * 业务编号
    */
    @ExcelProperty("业务编号")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.bizId")
    private Long bizId;

    /**
    * 业务名称（回显）
    */
    @ExcelProperty("业务名称")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.bizName")
    private String bizName;

    /**
    * 动作类型
    */
    @ExcelProperty(value = "动作类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.CRM_OWNER_RECORD_ACTION_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.actionType")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.actionType.notNull", message = "动作类型不能为空")
    private Integer actionType;

    /**
    * 分配类型
    */
    @ExcelProperty(value = "分配类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.CRM_OWNER_RECORD_ASSIGN_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.assignType")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.assignType.notNull", message = "分配类型不能为空")
    private Integer assignType;

    /**
    * 老负责人
    */
    @ExcelProperty("老负责人")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.oldOwnerUserId")
    private Long oldOwnerUserId;

    /**
    * 老负责人姓名（回显）
    */
    @ExcelProperty("老负责人姓名")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.oldOwnerUserName")
    private String oldOwnerUserName;


    /**
    * 当前负责人编号
    */
    @ExcelProperty("当前负责人")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.currentOwnerUserId")
    @I18nNotNull(i18nKey = "crm.ownerRecord.back.currentOwnerUserId.notNull", message = "当前负责人不能为空")
    private Long currentOwnerUserId;

    /**
     * 当前负责人
     */
    @ExcelProperty("当前负责人姓名")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.currentOwnerUserName")
    private String currentOwnerUserName;

    /**
    * 备注
    */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "crm.ownerRecord.field.remark")
    private String remark;

}
