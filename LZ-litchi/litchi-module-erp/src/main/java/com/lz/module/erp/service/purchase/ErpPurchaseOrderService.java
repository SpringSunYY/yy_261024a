package com.lz.module.erp.service.purchase;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderItemDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * ERP 采购订单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpPurchaseOrderService {

    /**
     * 创建采购订单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPurchaseOrder(@Valid ErpPurchaseOrderSaveReqVO createReqVO);

    /**
     * 更新采购订单
     *
     * @param updateReqVO 更新信息
     */
    void updatePurchaseOrder(@Valid ErpPurchaseOrderSaveReqVO updateReqVO);

    /**
     * 更新采购订单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交采购订单审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitPurchaseOrderAudit(Long id, Long userId);

    /**
     * 采购订单反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelPurchaseOrderAudit(Long id);

    /**
     * 更新采购订单的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updatePurchaseOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updatePurchaseOrderStatus(Long id, Integer status);

    /**
     * 更新采购订单的已付金额
     *
     * @param id           编号
     * @param paymentPrice 已付金额，单位：元
     */
    void updatePurchaseOrderPaymentPrice(Long id, BigDecimal paymentPrice);

    /**
     * 汇总采购订单的已付金额，并回写
     *
     * <p>口径说明（与采购入库单、采购退货单保持一致）：
     * <ul>
     *     <li>已付金额 = Σ（该订单下所有「已审核通过」的采购入库单的已付金额）
     *         - Σ（该订单下所有「已审核通过」的采购退货单的退款金额）
     *         + Σ（直接绑定在该订单上的应付单的已核销金额）；</li>
     *     <li>这样订单上的已付金额与入库单上的已付金额是同一口径，
     *         不会出现「订单显示未付、入库单显示已付全额」的对不上问题。</li>
     * </ul>
     *
     * @param id 采购订单编号
     */
    void refreshPurchaseOrderPaymentPrice(Long id);

    /**
     * 更新采购订单的入库数量
     *
     * @param id 编号
     * @param inCountMap 入库数量 Map：key 采购订单项编号；value 入库数量
     */
    void updatePurchaseOrderInCount(Long id, Map<Long, BigDecimal> inCountMap);

    /**
     * 更新采购订单的退货数量
     *
     * @param orderId 编号
     * @param returnCountMap 退货数量 Map：key 采购订单项编号；value 退货数量
     */
    void updatePurchaseOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap);

    /**
     * 删除采购订单
     *
     * @param ids 编号数组
     */
    void deletePurchaseOrder(List<Long> ids);

    /**
     * 获得采购订单
     *
     * @param id 编号
     * @return 采购订单
     */
    ErpPurchaseOrderDO getPurchaseOrder(Long id);

    /**
     * 获得采购订单详情聚合信息
     *
     * <p>包含采购订单、订单项、关联的入库单/退货单（及其应付单）、订单本身关联的应付单。
     * 订单未审批通过时，不查询其下游单据；入库单/退货单未审批通过时，不查询其应付单，
     * 但入库单/退货单本身仍会返回。
     *
     * @param id 采购订单编号
     * @return 详情聚合信息
     */
    ErpPurchaseOrderDetailInfoRespVO getPurchaseOrderDetailInfo(Long id);

    /**
     * 获得采购订单信息（含订单项），用于其他单据详情展示所属订单
     *
     * @param id 采购订单编号
     * @return 采购订单信息；不存在时返回 null
     */
    ErpPurchaseOrderRespVO getPurchaseOrderInfo(Long id);

    /**
     * 校验采购订单，已经审核通过
     *
     * @param id 编号
     * @return 采购订单
     */
    ErpPurchaseOrderDO validatePurchaseOrder(Long id);

    /**
     * 获得采购订单分页
     *
     * @param pageReqVO 分页查询
     * @return 采购订单分页
     */
    PageResult<ErpPurchaseOrderDO> getPurchaseOrderPage(ErpPurchaseOrderPageReqVO pageReqVO);

    // ==================== 采购订单项 ====================

    /**
     * 获得采购订单项列表
     *
     * @param orderId 采购订单编号
     * @return 采购订单项列表
     */
    List<ErpPurchaseOrderItemDO> getPurchaseOrderItemListByOrderId(Long orderId);

    /**
     * 获得采购订单项 List
     *
     * @param orderIds 采购订单编号数组
     * @return 采购订单项 List
     */
    List<ErpPurchaseOrderItemDO> getPurchaseOrderItemListByOrderIds(Collection<Long> orderIds);

}
