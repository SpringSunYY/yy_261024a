package com.lz.framework.common.biz.erp.sale;

import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderSaveCommonDTO;

import java.util.List;

/**
 * ERP 销售订单通用接口
 *
 * @author YY
 */
public interface ErpSaleOrderCommonApi {

    /**
     * 创建销售订单
     *
     * @param createReqDTO 创建信息
     * @return 销售订单编号
     */
    Long createSaleOrder(ErpSaleOrderSaveCommonDTO createReqDTO);

    /**
     * 更新销售订单
     *
     * @param updateReqDTO 更新信息
     */
    void updateSaleOrder(ErpSaleOrderSaveCommonDTO updateReqDTO);

    /**
     * 获得销售订单
     *
     * @param id 销售订单编号
     * @return 销售订单；不存在时返回 null
     */
    ErpSaleOrderCommonVO getSaleOrder(Long id);

    /**
     * 获得销售订单项列表
     *
     * @param orderId 销售订单编号
     * @return 销售订单项列表
     */
    List<ErpSaleOrderCommonVO.Item> getSaleOrderItemListByOrderId(Long orderId);

    /**
     * 获得销售订单项列表，基于 CRM 合同编号
     *
     * @param crmContractId CRM 合同编号
     * @return 销售订单项列表
     */
    List<ErpSaleOrderCommonVO.Item> getSaleOrderItemListByContractId(Long crmContractId);

    /**
     * 获得基于 CRM 合同编号的销售订单
     *
     * @param crmContractId CRM 合同编号
     * @return 销售订单；不存在时返回 null
     */
    ErpSaleOrderCommonVO getSaleOrderByContractId(Long crmContractId);

    /**
     * 获得基于 CRM 合同编号的销售订单列表
     *
     * <p>一个合同理论上只对应一个销售订单，但为了展示上的便利，这里返回列表。
     *
     * @param crmContractId CRM 合同编号
     * @return 销售订单列表
     */
    List<ErpSaleOrderCommonVO> getSaleOrderListByContractId(Long crmContractId);

}
