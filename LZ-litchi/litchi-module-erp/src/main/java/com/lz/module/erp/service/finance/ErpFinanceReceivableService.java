package com.lz.module.erp.service.finance;

import java.util.*;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
import jakarta.validation.*;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.framework.common.pojo.PageResult;

import java.math.BigDecimal;

/**
 * 应收单 Service 接口
 *
 * @author 荔枝软件
 */
public interface ErpFinanceReceivableService {

    /**
     * 创建应收单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinanceReceivable(@Valid ErpFinanceReceivableSaveReqVO createReqVO);

    /**
     * 更新应收单
     *
     * @param updateReqVO 更新信息
    */
    void updateFinanceReceivable(@Valid ErpFinanceReceivableSaveReqVO updateReqVO);

    /**
     * 删除应收单
     *
     * @param id 编号
     */
    void deleteFinanceReceivable(Long id);

    /**
     * 批量删除应收单
     *
     * @param ids 编号
    */
    void deleteFinanceReceivableListByIds(List<Long> ids);

    /**
     * 获得应收单
     *
     * @param id 编号
     * @return 应收单
    */
    ErpFinanceReceivableDO getFinanceReceivable(Long id);

    /**
     * 获得应收单详情聚合信息
     *
     * <p>包含应收单本身，以及其业务单据所属的销售订单信息。
     * 无论订单是否审批通过，都会返回订单信息。
     *
     * @param id 应收单编号
     * @return 详情聚合信息
     */
    ErpFinanceReceivableDetailInfoRespVO getFinanceReceivableDetailInfo(Long id);

    /**
     * 获得应收单分页
     *
     * @param pageReqVO 分页查询
    * @return 应收单分页
    */
    PageResult<ErpFinanceReceivableDO> getFinanceReceivablePage(ErpFinanceReceivablePageReqVO pageReqVO);

    /**
     * 获得指定业务单据对应的应收单列表
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 应收单列表
     */
    List<ErpFinanceReceivableDO> getReceivableListByBizTypeAndBizId(Integer bizType, Long bizId);

    /**
     * 获得指定业务类型下多个业务单据的应收单列表（统一 in 查询）
     *
     * @param bizType 业务类型
     * @param bizIds  业务编号集合
     * @return 应收单列表
     */
    List<ErpFinanceReceivableDO> getReceivableListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds);

    // ==================== 审批 ====================

    /**
     * 提交财务应收单审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitFinanceReceivableAudit(Long id, Long userId);

    /**
     * 财务应收单反审批
     *
     * <p>状态回退到「未提交」。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelFinanceReceivableAudit(Long id);

    /**
     * 更新财务应收单的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateFinanceReceivableAuditStatus(Long id, Integer auditStatus, String processInstanceId);

    /**
     * 更新财务应收单的状态
     *
     * @param id     编号
     * @param status 状态
     */
    void updateFinanceReceivableStatus(Long id, Integer status);

    // ==================== 系统生成 ====================

    /**
     * 根据销售订单创建「定金」应收单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被收款单核销。
     *
     * <p>金额 = 订单上的定金金额。该应收单是「定金」的债权载体，
     * 后续出库单生成的应收单会按出库顺序（FIFO）自动扣减它，避免重复计款。
     *
     * @param saleOrderId 销售订单编号
     * @return 应收单编号
     */
    Long createBySaleOrder(Long saleOrderId);

    /**
     * 根据销售出库单创建应收单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被收款单核销。
     *
     * <p>金额 = 出库单净额 - 该订单已分摊的定金。定金按出库顺序（FIFO）逐单抵扣，
     * 出库总价未达到定金的那几张，应收单金额为 0。
     *
     * @param saleOutId 销售出库单编号
     * @return 应收单编号
     */
    Long createBySaleOut(Long saleOutId);

    /**
     * 删除销售出库单自动生成的应收单
     *
     * <p>出库单反审批 / 删除时调用，回滚审批通过时生成的应收单。
     *
     * @param saleOutId 销售出库单编号
     */
    void deleteBySaleOut(Long saleOutId);

    /**
     * 刷新销售订单下所有出库单应收单的金额
     *
     * <p>按出库顺序（FIFO）重新分摊订单上的定金。
     * 用于出库单新增 / 反审批 / 删除后，保证各出库单应收金额之和守恒。
     *
     * @param orderId 销售订单编号
     */
    void refreshSaleOutReceivablePrice(Long orderId);

    /**
     * 删除销售订单自动生成的「定金」应收单
     *
     * @param saleOrderId 销售订单编号
     */
    void deleteBySaleOrder(Long saleOrderId);

    /**
     * 根据销售退货单创建应收单
     *
     * <p>系统生成，状态为「未提交」，需走 BPM 审批后才可被收款单核销。
     * <p>注意：退货单的金额为负数（退款），应收总额同样为负数。
     *
     * @param saleReturnId 销售退货单编号
     * @return 应收单编号
     */
    Long createBySaleReturn(Long saleReturnId);

    /**
     * 删除销售退货单自动生成的应收单
     *
     * <p>销售退货单反审批 / 删除时调用，回滚审批通过时生成的应收单。
     *
     * @param saleReturnId 销售退货单编号
     */
    void deleteBySaleReturn(Long saleReturnId);

    /**
     * 获得业务单据已核销的现金已收金额
     *
     * <p>口径：只统计已核销（is_verification = 1）应收单的实际应收金额，
     * 也就是真正收到的现金，不含订单定金抵扣的部分。
     *
     * @param bizType 业务类型
     * @param bizId   业务编号
     * @return 已核销的现金已收金额
     */
    BigDecimal getVerifiedCashReceived(Integer bizType, Long bizId);

    // ==================== 绑定 ====================

    /**
     * 绑定业务单据到应收单
     *
     * @param id         应收单编号
     * @param bizType    业务类型
     * @param bizId      业务编号
     * @param customerId 客户编号
     */
    void bindBiz(Long id, Integer bizType, Long bizId, Long customerId);

    /**
     * 解绑业务单据
     *
     * @param id 应收单编号
     */
    void unbindBiz(Long id);

    /**
     * 获得「未绑定业务」应收单列表
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @param excludeIds 需要排除的应收单编号
     * @return 应收单列表
     */
    List<ErpFinanceReceivableDO> getUnBindReceivableList(Long customerId, String no, List<Long> excludeIds);

    /**
     * 获得「可核销」应收单列表
     *
     * <p>可核销 = 已审核通过，且尚未被收款单核销。
     *
     * @param customerId 客户编号，可为空表示不限客户
     * @param no         应收单号，模糊查询，可为空
     * @param receiptId  已绑定的收款单编号，可为空。
     *                   不为空时，该收款单已绑定的应收单也会返回，
     *                   用于编辑收款单时回显勾选状态
     * @return 应收单列表
     */
    List<ErpFinanceReceivableDO> getVerificationReceivableList(Long customerId, String no, Long receiptId);

}
