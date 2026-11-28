package com.lz.module.erp.service.sale;

import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;

import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.framework.common.pojo.PageResult;

import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderItemsMapper;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;

/**
 * 发货通知单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpSaleOrderItemsServiceImpl implements ErpSaleOrderItemsService {

    @Resource
    private ErpSaleOrderItemsMapper saleOrderItemsMapper;


    @Override
    public ErpSaleOrderItemsDO getSaleOrderItems(Long id) {
        return saleOrderItemsMapper.selectById(id);
    }

    @Override
    public PageResult<ErpSaleOrderItemsDO> getSaleOrderItemsPage(ErpSaleOrderItemsPageReqVO pageReqVO) {
        return saleOrderItemsMapper.selectPage(pageReqVO);
    }


}
