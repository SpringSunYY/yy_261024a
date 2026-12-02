package com.lz.module.erp.dal.mysql.finance;

import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应收单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpFinanceReceivableMapper extends BaseMapperX<ErpFinanceReceivableDO> {

    default PageResult<ErpFinanceReceivableDO> selectPage(ErpFinanceReceivablePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpFinanceReceivableDO>()
                .eqIfPresent(ErpFinanceReceivableDO::getNo, reqVO.getNo())
                .eqIfPresent(ErpFinanceReceivableDO::getReceiptId, reqVO.getReceiptId())
                .eqIfPresent(ErpFinanceReceivableDO::getIsVerification, reqVO.getIsVerification())
                .eqIfPresent(ErpFinanceReceivableDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ErpFinanceReceivableDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(ErpFinanceReceivableDO::getBizType, reqVO.getBizType())
                .eqIfPresent(ErpFinanceReceivableDO::getType, reqVO.getType())
                .betweenIfPresent(ErpFinanceReceivableDO::getTotalPrice, reqVO.getTotalPrice())
                .eqIfPresent(ErpFinanceReceivableDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ErpFinanceReceivableDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpFinanceReceivableDO::getId));
    }

}
