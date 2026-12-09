package com.lz.module.erp.api.sale;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.erp.sale.ErpSaleOrderCommonApi;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderSaveCommonDTO;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.erp.service.sale.ErpSaleOrderItemsService;
import com.lz.module.erp.service.sale.ErpSaleOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;
import static com.lz.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * ERP 销售订单通用接口实现类
 *
 * @author YY
 */
@Service
public class ErpSaleOrderCommonApiImpl implements ErpSaleOrderCommonApi {

    @Resource
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpSaleOrderItemsService saleOrderItemsService;
    @Resource
    private ErpProductService productService;

    @Override
    public Long createSaleOrder(ErpSaleOrderSaveCommonDTO createReqDTO) {
        return saleOrderService.createSaleOrder(convertToSaveReqVO(createReqDTO));
    }

    @Override
    public void updateSaleOrder(ErpSaleOrderSaveCommonDTO updateReqDTO) {
        saleOrderService.updateSaleOrder(convertToSaveReqVO(updateReqDTO));
    }

    @Override
    public ErpSaleOrderCommonVO getSaleOrder(Long id) {
        ErpSaleOrderCommonVO saleOrder = BeanUtils.toBean(saleOrderService.getSaleOrder(id), ErpSaleOrderCommonVO.class);
        if (saleOrder == null) {
            return null;
        }
        saleOrder.setItems(buildItemVOList(saleOrderItemsService.getSaleOrderItemsListByOrderId(id)));
        return saleOrder;
    }

    @Override
    public List<ErpSaleOrderCommonVO.Item> getSaleOrderItemListByOrderId(Long orderId) {
        return buildItemVOList(saleOrderItemsService.getSaleOrderItemsListByOrderId(orderId));
    }

    @Override
    public List<ErpSaleOrderCommonVO.Item> getSaleOrderItemListByContractId(Long crmContractId) {
        if (crmContractId == null) {
            return Collections.emptyList();
        }
        // 1. 找到该合同关联的销售订单
        ErpSaleOrderCommonVO saleOrder = getSaleOrderByContractId(crmContractId);
        if (saleOrder == null) {
            return Collections.emptyList();
        }
        // 2. 返回订单项
        return saleOrder.getItems();
    }

    @Override
    public ErpSaleOrderCommonVO getSaleOrderByContractId(Long crmContractId) {
        if (crmContractId == null) {
            return null;
        }
        // 1. 查询该合同关联的销售订单
        List<ErpSaleOrderItemsDO> items = saleOrderItemsService.getSaleOrderItemsListByContractId(crmContractId);
        if (CollUtil.isEmpty(items)) {
            return null;
        }
        Long orderId = items.getFirst().getOrderId();
        if (orderId == null) {
            return null;
        }
        // 2. 组装销售订单
        ErpSaleOrderCommonVO saleOrder = BeanUtils.toBean(saleOrderService.getSaleOrder(orderId), ErpSaleOrderCommonVO.class);
        if (saleOrder == null) {
            return null;
        }
        saleOrder.setItems(buildItemVOList(saleOrderItemsService.getSaleOrderItemsListByOrderId(orderId)));
        return saleOrder;
    }

    @Override
    public List<ErpSaleOrderCommonVO> getSaleOrderListByContractId(Long crmContractId) {
        if (crmContractId == null) {
            return Collections.emptyList();
        }
        // 1. 找到该合同关联的销售订单
        ErpSaleOrderCommonVO saleOrder = getSaleOrderByContractId(crmContractId);
        if (saleOrder == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(saleOrder);
    }

    @Override
    public void validateSaleOrderCanCancelAuditByContractId(Long crmContractId) {
        List<ErpSaleOrderCommonVO> saleOrderList = getSaleOrderListByContractId(crmContractId);
        if (CollUtil.isEmpty(saleOrderList)) {
            return;
        }
        saleOrderService.validateSaleOrderCanCancelAudit(saleOrderList.getFirst().getId());
    }

    @Override
    public void updateSaleOrderAuditStatusByContractId(Long crmContractId, Integer auditStatus,
                                                      String processInstanceId, String processInstanceRecords) {
        // 1. 找到该合同关联的销售订单
        List<ErpSaleOrderCommonVO> saleOrderList = getSaleOrderListByContractId(crmContractId);
        if (CollUtil.isEmpty(saleOrderList)) {
            return;
        }
        // 2. 同步销售订单的审批状态（合同与销售订单是同一个审批）
        saleOrderService.updateSaleOrderAuditStatus(saleOrderList.getFirst().getId(), auditStatus,
                processInstanceId, processInstanceRecords);
    }

    /**
     * 构建销售订单项 VO 列表，填充产品信息
     *
     * @param items 销售订单项 DO 列表
     * @return 销售订单项 VO 列表
     */
    private List<ErpSaleOrderCommonVO.Item> buildItemVOList(List<ErpSaleOrderItemsDO> items) {
        if (CollUtil.isEmpty(items)) {
            return Collections.emptyList();
        }
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(items, ErpSaleOrderItemsDO::getProductId));
        return BeanUtils.toBean(items, ErpSaleOrderCommonVO.Item.class, item -> {
            ErpProductRespVO product = productMap.get(item.getProductId());
            if (product != null) {
                item.setProductName(product.getName())
                        .setProductBarCode(product.getBarCode())
                        .setProductUnitName(product.getUnitName());
            }
        });
    }

    /**
     * 转换为 ERP 销售订单保存 Request VO
     *
     * @param dto DTO
     * @return Request VO
     */
    private ErpSaleOrderSaveReqVO convertToSaveReqVO(ErpSaleOrderSaveCommonDTO dto) {
        ErpSaleOrderSaveReqVO saveReqVO = BeanUtils.toBean(dto, ErpSaleOrderSaveReqVO.class);
        if (CollUtil.isNotEmpty(dto.getItems())) {
            saveReqVO.setItems(BeanUtils.toBean(dto.getItems(), ErpSaleOrderSaveReqVO.Item.class));
        }
        return saveReqVO;
    }



}
