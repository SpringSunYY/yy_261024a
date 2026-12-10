package com.lz.module.erp.service.finance;

import java.util.*;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
import jakarta.validation.*;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.framework.common.pojo.PageResult;

import java.math.BigDecimal;

/**
 * 应付单 Service 接口
 *
 * @author 荔枝软件
 */
public interface ErpFinancePayableService {

    /**
     * 创建应付单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinancePayable(@Valid ErpFinancePayableSaveReqVO createReqVO);

    /**
     * 更新应付单
     *
     * @param updateReqVO 更新信息
    */
    void updateFinancePayable(@Valid ErpFinancePayableSaveReqVO updateReqVO);

    /**
     * 删除应付单
     *
     * @param id 编号
     */
    void deleteFinancePayable(Long id);

    /**
     * 批量删除应付单
     *
     * @param ids 编号
    */
    void deleteFinancePayableListByIds(List<Long> ids);

    /**
     * 获得应付单
     *
     * @param id 编号
     * @return 应付单
     */
    ErpFinancePayableDO getFinancePayable(Long id);

    /**
     * 获得应付单详情聚合信息
     *
     * <p>包含应付单本身，以及其业务单据所属的采购订单信息。
     * 无论订单是否审批通过，都会返回订单信息。
     *
     * @param id 应付单编号
     * @return 详情聚合信息
     */
    ErpFinancePayableDetailInfoRespVO getFinancePayableDetailInfo(Long id);

    /**
     * 获得应付单分页
     *
     * @param pageReqVO 分页查询
    * @return 应付单分页
    */
    PageResult<ErpFinancePayableDO> getFinancePayablePage(ErpFinancePayablePageReqVO pageReqVO);

    /**
     * 获得指定业务单据对应的应付单列表
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 应付单列表
     */
    List<ErpFinancePayableDO> getPayableListByBizTypeAndBizId(Integer bizType, Long bizId);

    /**
     * 获得指定业务类型下多个业务单据的应付单列表（统一 in 查询）
     *
     * @param bizType 业务类型
     * @param bizIds  业务编号集合
     * @return 应付单列表
     */
    List<ErpFinancePayableDO> getPayableListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds);

    // ==================== 审批 ====================

    /**
     * 提交财务应付单审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitFinancePayableAudit(Long id, Long userId);

    /**
     * 财务应付单反审批
     *
     * <p>状态回退到「未提交」。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelFinancePayableAudit(Long id);

    /**
     * 更新财务应付单的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateFinancePayableAuditStatus(Long id, Integer auditStatus, String processInstanceId);

    /**
     * 更新财务应付单的状态
     *
     * @param id     编号
     * @param status 状态
     */
    void updateFinancePayableStatus(Long id, Integer status);

    // ==================== 系统生成 ====================

    /**
     * 根据采购订单创建「定金」应付单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被付款单核销。
     *
     * <p>金额 = 订单上的定金金额。该应付单是「定金」的债务载体，
     * 后续入库单生成的应付单会按入库顺序（FIFO）自动扣减它，避免重复计款。
     *
     * @param purchaseOrderId 采购订单编号
     * @return 应付单编号
     */
    Long createByPurchaseOrder(Long purchaseOrderId);

    /**
     * 根据采购入库单创建应付单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被付款单核销。
     *
     * <p>金额 = 入库单净额 - 该订单已分摊的定金。定金按入库顺序（FIFO）逐单抵扣，
     * 入库总价未达到定金的那几张，应付单金额为 0。
     *
     * @param purchaseInId 采购入库单编号
     * @return 应付单编号
     */
    Long createByPurchaseIn(Long purchaseInId);

    /**
     * 删除采购入库单自动生成的应付单
     *
     * <p>入库单反审批 / 删除时调用，回滚审批通过时生成的应付单。
     *
     * @param purchaseInId 采购入库单编号
     */
    void deleteByPurchaseIn(Long purchaseInId);

    /**
     * 刷新采购订单下所有入库单应付单的金额
     *
     * <p>按入库顺序（FIFO）重新分摊订单上的定金。
     * 用于入库单新增 / 反审批 / 删除后，保证各入库单应付金额之和守恒。
     *
     * @param orderId 采购订单编号
     */
    void refreshPurchaseInPayablePrice(Long orderId);

    /**
     * 删除采购订单自动生成的「定金」应付单
     *
     * @param purchaseOrderId 采购订单编号
     */
    void deleteByPurchaseOrder(Long purchaseOrderId);

    /**
     * 根据采购退货单创建应付单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被付款单核销。
     * <p>注意：退货单的金额为负数（退款），应付总额同样为负数。
     *
     * @param purchaseReturnId 采购退货单编号
     * @return 应付单编号
     */
    Long createByPurchaseReturn(Long purchaseReturnId);

    /**
     * 删除采购退货单自动生成的应付单
     *
     * <p>采购退货单反审批 / 删除时调用，回滚审批通过时生成的应付单。
     *
     * @param purchaseReturnId 采购退货单编号
     */
    void deleteByPurchaseReturn(Long purchaseReturnId);

    /**
     * 获得业务单据已核销的现金已付金额
     *
     * <p>口径：只统计已核销（is_verification = 1）应付单的实际应付金额，
     * 也就是真正付出去的现金，不含订单定金抵扣的部分。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 已核销的现金已付金额
     */
    BigDecimal getVerifiedCashPaid(Integer bizType, Long bizId);

    // ==================== 绑定 ====================

    /**
     * 绑定业务单据到应付单
     *
     * @param id         应付单编号
     * @param bizType    业务类型
     * @param bizId      业务编号
     * @param supplierId 供应商编号
     */
    void bindBiz(Long id, Integer bizType, Long bizId, Long supplierId);

    /**
     * 解绑业务单据
     *
     * @param id 应付单编号
     */
    void unbindBiz(Long id);

    /**
     * 获得「未绑定业务」应付单列表
     *
     * @param supplierId 供应商编号，可为空表示不限供应商
     * @param no         应付单号，模糊查询，可为空
     * @param excludeIds 需要排除的应付单编号
     * @return 应付单列表
     */
    List<ErpFinancePayableDO> getUnBindPayableList(Long supplierId, String no, List<Long> excludeIds);

    /**
     * 获得「可核销」应付单列表
     *
     * <p>可核销 = 已审核通过，且尚未被付款单核销。
     *
     * @param supplierId 供应商编号，可为空表示不限供应商
     * @param no         应付单号，模糊查询，可为空
     * @param paymentId  已绑定的付款单编号，可为空。
     *                   不为空时，该付款单已绑定的应付单也会返回，
     *                   用于编辑付款单时回显勾选状态
     * @return 应付单列表
     */
    List<ErpFinancePayableDO> getVerificationPayableList(Long supplierId, String no, Long paymentId);

}
