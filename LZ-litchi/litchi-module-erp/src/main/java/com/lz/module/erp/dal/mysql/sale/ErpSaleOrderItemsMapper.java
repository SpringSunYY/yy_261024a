package com.lz.module.erp.dal.mysql.sale;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 发货通知单 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface ErpSaleOrderItemsMapper extends BaseMapperX<ErpSaleOrderItemsDO> {

    default PageResult<ErpSaleOrderItemsDO> selectPage(ErpSaleOrderItemsPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpSaleOrderItemsDO>()
                .eqIfPresent(ErpSaleOrderItemsDO::getStatus, reqVO.getStatus())
                .inIfPresent(ErpSaleOrderItemsDO::getOutStatus, reqVO.getOutStatus())
                .inIfPresent(ErpSaleOrderItemsDO::getReturnStatus, reqVO.getReturnStatus())
                .eqIfPresent(ErpSaleOrderItemsDO::getCrmContractId, reqVO.getCrmContractId())
                .betweenIfPresent(ErpSaleOrderItemsDO::getCount, reqVO.getCount())
                .eqIfPresent(ErpSaleOrderItemsDO::getRemark, reqVO.getRemark())
                .betweenIfPresent(ErpSaleOrderItemsDO::getOutCount, reqVO.getOutCount())
                .betweenIfPresent(ErpSaleOrderItemsDO::getReturnCount, reqVO.getReturnCount())
                .betweenIfPresent(ErpSaleOrderItemsDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, ErpSaleOrderItemsDO::getId));
    }


    default List<ErpSaleOrderItemsDO> selectListByOrderId(Long orderId) {
        return selectList(ErpSaleOrderItemsDO::getOrderId, orderId);
    }

    default List<ErpSaleOrderItemsDO> selectListByOrderIds(Collection<Long> orderIds) {
        return selectList(ErpSaleOrderItemsDO::getOrderId, orderIds);
    }

    default List<ErpSaleOrderItemsDO> selectListByContractId(Long crmContractId) {
        return selectList(ErpSaleOrderItemsDO::getCrmContractId, crmContractId);
    }

    default int deleteByOrderId(Long orderId) {
        return delete(ErpSaleOrderItemsDO::getOrderId, orderId);
    }

    /**
     * 更新销售订单项的状态
     *
     * <p>销售订单项的状态与所属销售订单的审核状态保持一致。
     *
     * @param orderId 销售订单编号
     * @param status  状态
     * @return 影响行数
     */
    default int updateStatusByOrderId(Long orderId, Integer status) {
        return update(new LambdaUpdateWrapper<ErpSaleOrderItemsDO>()
                .eq(ErpSaleOrderItemsDO::getOrderId, orderId)
                .set(ErpSaleOrderItemsDO::getStatus, status));
    }


}
