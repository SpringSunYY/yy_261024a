package com.lz.module.erp.dal.mysql.finance;

import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应付单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpFinancePayableMapper extends BaseMapperX<ErpFinancePayableDO> {

    default PageResult<ErpFinancePayableDO> selectPage(ErpFinancePayablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpFinancePayableDO>()
                .eqIfPresent(ErpFinancePayableDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpFinancePayableDO::getPaymentId, reqVO.getPaymentId())
                .eqIfPresent(ErpFinancePayableDO::getIsVerification, reqVO.getIsVerification())
                .eqIfPresent(ErpFinancePayableDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpFinancePayableDO::getSupplierId, reqVO.getSupplierId())
                .eqIfPresent(ErpFinancePayableDO::getBizType, reqVO.getBizType())
                .eqIfPresent(ErpFinancePayableDO::getBizNo, reqVO.getBizNo())
                .eqIfPresent(ErpFinancePayableDO::getType, reqVO.getType())
                .betweenIfPresent(ErpFinancePayableDO::getTotalPrice, reqVO.getTotalPrice())
                .eqIfPresent(ErpFinancePayableDO::getFileUrl, reqVO.getFileUrl())
                .eqIfPresent(ErpFinancePayableDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ErpFinancePayableDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpFinancePayableDO::getId));
    }

}
