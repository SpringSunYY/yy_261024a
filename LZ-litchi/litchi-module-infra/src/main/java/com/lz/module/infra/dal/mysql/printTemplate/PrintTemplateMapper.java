package com.lz.module.infra.dal.mysql.printTemplate;

import java.util.*;

import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import org.apache.ibatis.annotations.Mapper;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;

/**
 * 打印模板 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface PrintTemplateMapper extends BaseMapperX<PrintTemplateDO> {

    default PageResult<PrintTemplateDO> selectPage(PrintTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PrintTemplateDO>()
                .eqIfPresent(PrintTemplateDO::getSystemModuleType, reqVO.getSystemModuleType())
                .likeIfPresent(PrintTemplateDO::getName, reqVO.getName())
                .likeIfPresent(PrintTemplateDO::getCode, reqVO.getCode())
                .eqIfPresent(PrintTemplateDO::getBizType, reqVO.getBizType())
                .eqIfPresent(PrintTemplateDO::getStatus, reqVO.getStatus())
                .eqIfPresent(PrintTemplateDO::getIsDefault, reqVO.getIsDefault())
                .betweenIfPresent(PrintTemplateDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, PrintTemplateDO::getId));
    }

}