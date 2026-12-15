package com.lz.module.crm.dal.mysql.ownerRecord;

import java.util.*;

import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.crm.dal.dataobject.ownerRecord.CrmOwnerRecordDO;
import org.apache.ibatis.annotations.Mapper;
import com.lz.module.crm.controller.admin.ownerRecord.vo.*;

/**
 * CRM 负责人流转记录 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface CrmOwnerRecordMapper extends BaseMapperX<CrmOwnerRecordDO> {

    default PageResult<CrmOwnerRecordDO> selectPage(CrmOwnerRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmOwnerRecordDO>()
                .eqIfPresent(CrmOwnerRecordDO::getBizType, reqVO.getBizType())
                .eqIfPresent(CrmOwnerRecordDO::getBizId, reqVO.getBizId())
                .eqIfPresent(CrmOwnerRecordDO::getActionType, reqVO.getActionType())
                .eqIfPresent(CrmOwnerRecordDO::getAssignType, reqVO.getAssignType())
                .betweenIfPresent(CrmOwnerRecordDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, CrmOwnerRecordDO::getId));
    }

}