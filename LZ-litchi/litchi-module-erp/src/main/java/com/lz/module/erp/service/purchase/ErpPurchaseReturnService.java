package com.lz.module.erp.service.purchase;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnSaveReqVO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnItemDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * ERP 采购退货 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpPurchaseReturnService {

    /**
     * 创建采购退货
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPurchaseReturn(@Valid ErpPurchaseReturnSaveReqVO createReqVO);

    /**
     * 更新采购退货
     *
     * @param updateReqVO 更新信息
     */
    void updatePurchaseReturn(@Valid ErpPurchaseReturnSaveReqVO updateReqVO);

    /**
     * 更新采购退货的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交采购退货审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitPurchaseReturnAudit(Long id, Long userId);

    /**
     * 采购退货反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelPurchaseReturnAudit(Long id);

    /**
     * 更新采购退货的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updatePurchaseReturnAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updatePurchaseReturnStatus(Long id, Integer status);

    /**
     * 更新采购退货的退款金额
     *
     * @param id 编号
     * @param refundPrice 退款金额
     */
    void updatePurchaseReturnRefundPrice(Long id, BigDecimal refundPrice);

    /**
     * 删除采购退货
     *
     * @param ids 编号数组
     */
    void deletePurchaseReturn(List<Long> ids);

    /**
     * 获得采购退货
     *
     * @param id 编号
     * @return 采购退货
     */
    ErpPurchaseReturnDO getPurchaseReturn(Long id);

    /**
     * 获得指定采购订单下的采购退货单列表（统一 in 查询）
     *
     * @param orderIds 采购订单编号数组
     * @return 采购退货单列表
     */
    List<ErpPurchaseReturnDO> getPurchaseReturnListByOrderIds(Collection<Long> orderIds);

    /**
     * 获得采购退货单详情聚合信息
     *
     * <p>包含退货单本身（含退货项）及其关联的应付单列表。
     * 退货单未审批通过时，不查询其应付单，但退货单本身仍会返回。
     *
     * @param id 采购退货编号
     * @return 详情聚合信息
     */
    ErpPurchaseReturnDetailInfoRespVO getPurchaseReturnDetailInfo(Long id);

    /**
     * 校验采购退货，已经审核通过
     *
     * @param id 编号
     * @return 采购退货
     */
    ErpPurchaseReturnDO validatePurchaseReturn(Long id);

    /**
     * 获得采购退货分页
     *
     * @param pageReqVO 分页查询
     * @return 采购退货分页
     */
    PageResult<ErpPurchaseReturnDO> getPurchaseReturnPage(ErpPurchaseReturnPageReqVO pageReqVO);

    // ==================== 采购退货项 ====================

    /**
     * 获得采购退货项列表
     *
     * @param returnId 采购退货编号
     * @return 采购退货项列表
     */
    List<ErpPurchaseReturnItemDO> getPurchaseReturnItemListByReturnId(Long returnId);

    /**
     * 获得采购退货项 List
     *
     * @param returnIds 采购退货编号数组
     * @return 采购退货项 List
     */
    List<ErpPurchaseReturnItemDO> getPurchaseReturnItemListByReturnIds(Collection<Long> returnIds);

}
