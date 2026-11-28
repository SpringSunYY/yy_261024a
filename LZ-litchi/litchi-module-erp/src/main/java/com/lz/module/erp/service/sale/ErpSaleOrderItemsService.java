package com.lz.module.erp.service.sale;

import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.framework.common.pojo.PageResult;

/**
 * 发货通知单 Service 接口
 *
 * @author 荔枝软件
 */
public interface ErpSaleOrderItemsService {


    /**
     * 获得发货通知单
     *
     * @param id 编号
     * @return 发货通知单
     */
    ErpSaleOrderItemsDO getSaleOrderItems(Long id);

    /**
     * 获得发货通知单分页
     *
     * @param pageReqVO 分页查询
     * @return 发货通知单分页
     */
    PageResult<ErpSaleOrderItemsDO> getSaleOrderItemsPage(ErpSaleOrderItemsPageReqVO pageReqVO);


}
