package com.lz.module.crm.dal.dataobject.ownerRecord;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.lz.framework.mybatis.core.dataobject.BaseDO;

/**
 * CRM 负责人流转记录 DO
 *
 * @author 荔枝软件
 */
@TableName("crm_owner_record")
@KeySequence("crm_owner_record_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmOwnerRecordDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 业务类型
     *
     * 枚举 {@link com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordBizTypeEnum 对应的类}
     */
    private Integer bizType;
    /**
     * 业务编号
     */
    private Long bizId;
    /**
     * 动作类型
     *
     * 枚举 {@link com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordActionTypeEnum 对应的类}
     */
    private Integer actionType;
    /**
     * 分配类型
     *
     * 枚举 {@link com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordAssignTypeEnum 对应的类}
     */
    private Integer assignType;
    /**
     * 老负责人
     */
    private Long oldOwnerUserId;
    /**
     * 当前负责人
     */
    private Long currentOwnerUserId;
    /**
     * 备注
     */
    private String remark;


}
