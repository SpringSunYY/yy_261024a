package com.lz.module.erp.dal.mysql.sale;

import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * ERP 销售订单明项目 Mapper
 *
 * @author 荔枝源码
 */
@Mapper
public interface ErpSaleOrderItemMapper extends BaseMapperX<ErpSaleOrderItemsDO> {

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

}
