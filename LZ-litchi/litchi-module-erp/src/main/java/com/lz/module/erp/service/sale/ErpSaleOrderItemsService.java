package com.lz.module.erp.service.sale;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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

    // ==================== 发货通知单（销售订单项） ====================

    /**
     * 获得发货通知单列表，基于销售订单编号
     *
     * @param orderId 销售订单编号
     * @return 发货通知单列表
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemsListByOrderId(Long orderId);

    /**
     * 获得发货通知单列表，基于销售订单编号数组
     *
     * @param orderIds 销售订单编号数组
     * @return 发货通知单列表
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemsListByOrderIds(Collection<Long> orderIds);

    /**
     * 获得发货通知单列表，基于 CRM 合同编号
     *
     * @param crmContractId CRM 合同编号
     * @return 发货通知单列表
     */
    List<ErpSaleOrderItemsDO> getSaleOrderItemsListByContractId(Long crmContractId);

    /**
     * 校验产品存在，并构建发货通知单
     *
     * @param items 订单项列表
     * @return 发货通知单列表
     */
    List<ErpSaleOrderItemsDO> buildSaleOrderItems(List<ErpSaleOrderSaveReqVO.Item> items);

    /**
     * 创建发货通知单
     *
     * @param orderId 销售订单编号
     * @param items   发货通知单列表
     */
    void createSaleOrderItems(Long orderId, List<ErpSaleOrderItemsDO> items);

    /**
     * 更新发货通知单
     *
     * <p>注意：出库/退货的数量与状态，由出库单、退货单的审批流程维护，这里需要保留老数据。
     *
     * @param orderId 销售订单编号
     * @param items   发货通知单列表
     */
    void updateSaleOrderItems(Long orderId, List<ErpSaleOrderItemsDO> items);

    /**
     * 删除发货通知单，基于销售订单编号
     *
     * @param orderId 销售订单编号
     */
    void deleteSaleOrderItemsByOrderId(Long orderId);

    /**
     * 同步发货通知单的审核状态
     *
     * <p>发货通知单的审核状态与所属销售订单的审核状态保持一致。
     *
     * @param orderId 销售订单编号
     * @param status  审核状态
     */
    void updateSaleOrderItemsStatus(Long orderId, Integer status);

    /**
     * 更新发货通知单的出库数量与出库状态
     *
     * <p>出库状态：
     * <ul>
     *     <li>出库数量为 0：待出库；</li>
     *     <li>出库数量小于订单数量：部分出库；</li>
     *     <li>出库数量大于等于订单数量：完全出库。</li>
     * </ul>
     *
     * <p>注意：出库数量变化时，退货状态依赖出库数量，会一并重算，避免状态残留。
     *
     * @param orderId      销售订单编号
     * @param outCountMap  出库数量 Map：key 发货通知单编号；value 出库数量
     */
    void updateSaleOrderItemsOutCount(Long orderId, Map<Long, BigDecimal> outCountMap);

    /**
     * 更新发货通知单的退货数量与退货状态
     *
     * <p>退货状态：
     * <ul>
     *     <li>退货数量为 0：无；</li>
     *     <li>退货数量小于出库数量：部分入库；</li>
     *     <li>退货数量大于等于出库数量：完全入库。</li>
     * </ul>
     *
     * <p>注意：退货单新增（未审批）时不改变退货状态，只有审批通过后才计算，
     * 反审批后退货数量归零，状态自动回到「无」。
     *
     * @param orderId        销售订单编号
     * @param returnCountMap 退货数量 Map：key 发货通知单编号；value 退货数量
     */
    void updateSaleOrderItemsReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap);

}
