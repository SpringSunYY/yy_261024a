package com.lz.module.erp.service.sale;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * ERP 销售订单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpSaleOrderService {

    /**
     * 创建销售订单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSaleOrder(@Valid ErpSaleOrderSaveReqVO createReqVO);

    /**
     * 更新销售订单
     *
     * @param updateReqVO 更新信息
     */
    void updateSaleOrder(@Valid ErpSaleOrderSaveReqVO updateReqVO);

    /**
     * 更新销售订单的状态
     *
     * @param id 编号
     * @param status 状态
    */
    void updateSaleOrderStatus(Long id, Integer status);

    /**
     * 仅更新销售订单的状态，不同步合同的审批状态
     *
     * <p>用于提交审批时：合同审批流程本身会把合同状态改为审批中，
     * 这里只需要同步订单自身的状态。
     *
     * @param id 编号
     * @param status 状态
     */
    void updateSaleOrderStatusOnly(Long id, Integer status);

    /**
     * 校验销售订单是否可以反审批
     *
     * <p>存在销售出库单或销售退货单时，不允许反审批。
     * 合同反审批前会调用该方法进行校验，确保合同与销售订单状态一致。
     *
     * @param id 编号
     */
    void validateSaleOrderCanCancelAudit(Long id);

    /**
     * 更新销售订单的审批状态
     *
     * @param id                编号
     * @param auditStatus       审批状态
     * @param processInstanceId 流程实例编号
     */
    void updateSaleOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId);

    /**
     * 更新销售订单的出库数量
     *
     * <p>同时会重新计算销售订单项的「出库状态」：
     * <ul>
     *     <li>出库数量为 0：待出库；</li>
     *     <li>出库数量小于订单数量：部分出库；</li>
     *     <li>出库数量大于等于订单数量：完全出库。</li>
     * </ul>
     *
     * @param id 编号
     * @param outCountMap 出库数量 Map：key 销售订单项编号；value 出库数量
     */
    void updateSaleOrderOutCount(Long id, Map<Long, BigDecimal> outCountMap);

    /**
     * 更新销售订单的退货数量
     *
     * <p>同时会重新计算销售订单项的「退货状态」：
     * <ul>
     *     <li>退货数量为 0：无；</li>
     *     <li>退货数量小于出库数量：部分入库；</li>
     *     <li>退货数量大于等于出库数量：完全入库。</li>
     * </ul>
     *
     * <p>注意：退货单新增（未审批）时不改变退货状态，只有审批通过后才计算，
     * 反审批后退货数量归零，状态自动回到「无」。
     *
     * @param orderId 编号
     * @param returnCountMap 退货数量 Map：key 销售订单项编号；value 退货数量
     */
    void updateSaleOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap);

    /**
     * 删除销售订单
     *
     * @param ids 编号数组
     */
    void deleteSaleOrder(List<Long> ids);

    /**
     * 获得销售订单
     *
     * @param id 编号
     * @return 销售订单
     */
    ErpSaleOrderDO getSaleOrder(Long id);

    /**
     * 校验销售订单，已经审核通过
     *
     * @param id 编号
     * @return 销售订单
     */
    ErpSaleOrderDO validateSaleOrder(Long id);

    /**
     * 获得销售订单分页
     *
     * @param pageReqVO 分页查询
     * @return 销售订单分页
     */
    PageResult<ErpSaleOrderDO> getSaleOrderPage(ErpSaleOrderPageReqVO pageReqVO);

    // ==================== 销售订单项 ====================

    /**
     * 获得销售订单项列表
     *
     * @param orderId 销售订单编号
     * @return 销售订单项列表
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemListByOrderId(Long orderId);

    /**
     * 获得销售订单项 List
     *
     * @param orderIds 销售订单编号数组
     * @return 销售订单项 List
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemListByOrderIds(Collection<Long> orderIds);

    /**
     * 获得销售订单项 List，基于 CRM 合同编号
     *
     * @param crmContractId CRM 合同编号
     * @return 销售订单项 List
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemListByContractId(Long crmContractId);

}
