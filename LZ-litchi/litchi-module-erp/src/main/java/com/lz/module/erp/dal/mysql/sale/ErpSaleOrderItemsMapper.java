package com.lz.module.erp.dal.mysql.sale;

import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 发货通知单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpSaleOrderItemsMapper extends BaseMapperX<ErpSaleOrderItemsDO> {

    default PageResult<ErpSaleOrderItemsDO> selectPage(ErpSaleOrderItemsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpSaleOrderItemsDO>()
                .eqIfPresent(ErpSaleOrderItemsDO::getOutStatus, reqVO.getOutStatus())
                .eqIfPresent(ErpSaleOrderItemsDO::getReturnStatus, reqVO.getReturnStatus())
                .eqIfPresent(ErpSaleOrderItemsDO::getCrmContractId, reqVO.getCrmContractId())
                .betweenIfPresent(ErpSaleOrderItemsDO::getCount, reqVO.getCount())
                .eqIfPresent(ErpSaleOrderItemsDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ErpSaleOrderItemsDO::getOutCount, reqVO.getOutCount())
                .betweenIfPresent(ErpSaleOrderItemsDO::getReturnCount, reqVO.getReturnCount())
                .betweenIfPresent(ErpSaleOrderItemsDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpSaleOrderItemsDO::getId));
    }

}
