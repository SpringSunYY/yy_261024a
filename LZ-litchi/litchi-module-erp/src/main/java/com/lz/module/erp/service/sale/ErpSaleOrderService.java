package com.lz.module.erp.service.sale;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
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
     * <p>同时同步销售订单的审批流程实例历史（与合同共用同一个审批流程）：
     * <ul>
     *     <li>{@code processInstanceId} 与 {@code processInstanceRecords} 不为 null 时，更新审批历史；</li>
     *     <li>审批通过且为首次审批通过时，自动生成「定金」应收单。</li>
     * </ul>
     *
     * @param id                    编号
     * @param auditStatus           审批状态
     * @param processInstanceId     流程实例编号；为 null 时不更新审批历史
     * @param processInstanceRecords 流程实例历史（JSON 数组）；为 null 时不更新
     */
    void updateSaleOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId,
                                    String processInstanceRecords);

    /**
     * 更新销售订单的已收金额
     *
     * @param id          编号
     * @param receiptPrice 已收金额，单位：元
     */
    void updateSaleOrderReceiptPrice(Long id, BigDecimal receiptPrice);

    /**
     * 汇总销售订单的已收金额，并回写
     *
     * <p>口径说明（与销售出库单、销售退货单保持一致）：
     * <ul>
     *     <li>已收金额 = Σ（该订单下所有「已审核通过」的销售出库单的已收金额）
     *         - Σ（该订单下所有「已审核通过」的销售退货单的退款金额）
     *         + Σ（直接绑定在该订单上的应收单的已核销金额）；</li>
     *     <li>这样订单上的已收金额与出库单上的已收金额是同一口径，
     *         不会出现「订单显示未收、出库单显示已收全额」的对不上问题。</li>
     * </ul>
     *
     * @param id 销售订单编号
     */
    void refreshSaleOrderReceiptPrice(Long id);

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
     * 获得销售订单详情聚合信息
     *
     * <p>包含销售订单、订单项、关联的出库单/退货单（及其应收单）、订单本身关联的应收单。
     * 订单未审批通过时，不查询其下游单据；出库单/退货单未审批通过时，不查询其应收单，
     * 但出库单/退货单本身仍会返回。
     *
     * @param id 销售订单编号
     * @return 详情聚合信息
     */
    ErpSaleOrderDetailInfoRespVO getSaleOrderDetailInfo(Long id);

    /**
     * 获得销售订单信息（含订单项），用于其他单据详情展示所属订单
     *
     * @param id 销售订单编号
     * @return 销售订单信息；不存在时返回 null
     */
    ErpSaleOrderRespVO getSaleOrderInfo(Long id);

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

    ErpSaleOrderDO getSaleOrderByContractId(Long crmContractId);
}
