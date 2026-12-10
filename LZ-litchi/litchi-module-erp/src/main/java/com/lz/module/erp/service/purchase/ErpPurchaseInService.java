package com.lz.module.erp.service.purchase;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInSaveReqVO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInItemDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * ERP 采购入库 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpPurchaseInService {

    /**
     * 创建采购入库
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPurchaseIn(@Valid ErpPurchaseInSaveReqVO createReqVO);

    /**
     * 更新采购入库
     *
     * @param updateReqVO 更新信息
     */
    void updatePurchaseIn(@Valid ErpPurchaseInSaveReqVO updateReqVO);

    /**
     * 更新采购入库的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交采购入库审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitPurchaseInAudit(Long id, Long userId);

    /**
     * 采购入库反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelPurchaseInAudit(Long id);

    /**
     * 更新采购入库的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updatePurchaseInAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updatePurchaseInStatus(Long id, Integer status);

    /**
     * 更新采购入库的付款金额
     *
     * @param id 编号
     * @param paymentPrice 付款金额
     */
    void updatePurchaseInPaymentPrice(Long id, BigDecimal paymentPrice);

    /**
     * 删除采购入库
     *
     * @param ids 编号数组
     */
    void deletePurchaseIn(List<Long> ids);

    /**
     * 获得采购入库
     *
     * @param id 编号
     * @return 采购入库
     */
    ErpPurchaseInDO getPurchaseIn(Long id);

    /**
     * 获得指定采购订单下的采购入库单列表（统一 in 查询）
     *
     * @param orderIds 采购订单编号数组
     * @return 采购入库单列表
     */
    List<ErpPurchaseInDO> getPurchaseInListByOrderIds(Collection<Long> orderIds);

    /**
     * 获得采购入库单详情聚合信息
     *
     * <p>包含入库单本身（含入库项）及其关联的应付单列表。
     * 入库单未审批通过时，不查询其应付单，但入库单本身仍会返回。
     *
     * @param id 采购入库编号
     * @return 详情聚合信息
     */
    ErpPurchaseInDetailInfoRespVO getPurchaseInDetailInfo(Long id);

    /**
     * 校验采购入库，已经审核通过
     *
     * @param id 编号
     * @return 采购入库
     */
    ErpPurchaseInDO validatePurchaseIn(Long id);

    /**
     * 获得采购入库分页
     *
     * @param pageReqVO 分页查询
     * @return 采购入库分页
     */
    PageResult<ErpPurchaseInDO> getPurchaseInPage(ErpPurchaseInPageReqVO pageReqVO);

    // ==================== 采购入库项 ====================

    /**
     * 获得采购入库项列表
     *
     * @param inId 采购入库编号
     * @return 采购入库项列表
     */
    List<ErpPurchaseInItemDO> getPurchaseInItemListByInId(Long inId);

    /**
     * 获得采购入库项 List
     *
     * @param inIds 采购入库编号数组
     * @return 采购入库项 List
     */
    List<ErpPurchaseInItemDO> getPurchaseInItemListByInIds(Collection<Long> inIds);

}
