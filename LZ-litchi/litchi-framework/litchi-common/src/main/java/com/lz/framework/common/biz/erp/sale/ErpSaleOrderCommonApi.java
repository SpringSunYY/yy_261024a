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

    /**
     * 校验销售订单是否可以反审批
     *
     * <p>销售订单与合同共用审批状态，合同反审批前必须校验关联的销售订单：
     * 已存在销售出库单或销售退货单时，不允许反审批。
     *
     * @param crmContractId CRM 合同编号
     */
    void validateSaleOrderCanCancelAuditByContractId(Long crmContractId);

    /**
     * 更新销售订单的审批状态（按 CRM 合同编号）
     *
     * <p>合同与销售订单一体化，合同审批结果需要同步到销售订单。
     *
     * @param crmContractId CRM 合同编号
     * @param auditStatus    审批状态，取值参考 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}
     * @param processInstanceId      流程实例编号；为 null 时表示不需要更新流程实例历史
     * @param processInstanceRecords 流程实例历史（JSON 数组）；为 null 时表示不需要更新
     */
    void updateSaleOrderAuditStatusByContractId(Long crmContractId, Integer auditStatus,
                                               String processInstanceId, String processInstanceRecords);

}
