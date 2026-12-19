package com.lz.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import com.lz.module.erp.dal.mysql.finance.ErpFinanceReceiptMapper;
import com.lz.module.erp.dal.mysql.finance.ErpFinanceReceivableMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.sale.ErpSaleOrderService;
import com.lz.module.erp.service.sale.ErpSaleOutService;
import com.lz.module.erp.service.sale.ErpSaleReturnService;
import com.lz.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.*;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

// TODO YY：记录操作日志

/**
 * ERP 收款单 Service 实现类
 *
 * <p>收款单与应收单（{@link ErpFinanceReceivableDO}）是 1 对多关系：一张收款单可以绑定多张应收单。
 * 绑定关系记录在应收单的 {@code receiptId} 上，收款单本身不存储应收单编号。
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpFinanceReceiptServiceImpl implements ErpFinanceReceiptService {

    @Resource
    private ErpFinanceReceiptMapper financeReceiptMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpFinanceReceivableMapper financeReceivableMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpAccountService accountService;
    @Resource
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpSaleOutService saleOutService;
    @Resource
    private ErpSaleReturnService saleReturnService;
    @Resource
    private ErpFinanceReceivableService financeReceivableService;

    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFinanceReceipt(ErpFinanceReceiptSaveReqVO createReqVO) {
        // 1.1 校验客户
        if (createReqVO.getCustomerId() != null) {
            crmCustomerApi.validateCustomer(createReqVO.getCustomerId());
        }
        // 1.2 校验结算账户
        accountService.validateAccount(createReqVO.getAccountId());
        // 1.3 校验财务人员
        if (createReqVO.getFinanceUserId() != null) {
            adminUserApi.validateUser(createReqVO.getFinanceUserId());
        }
        // 1.4 校验应收单的有效性，并返回校验通过的应收单
        List<ErpFinanceReceivableDO> receivables = validateFinanceReceivables(
                createReqVO.getCustomerId(), createReqVO.getReceivables(), null);
        // 1.5 生成收款单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIPT_NO_PREFIX);
        if (financeReceiptMapper.selectByNo(no) != null) {
            throw exception(FINANCE_RECEIPT_NO_EXISTS);
        }

        // 2.1 插入收款单
        ErpFinanceReceiptDO receipt = BeanUtils.toBean(createReqVO, ErpFinanceReceiptDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()));
        calculateTotalPrice(receipt, receivables);
        financeReceiptMapper.insert(receipt);
        // 2.2 绑定应收单：更新应收单的收款单编号、应收金额、备注
        bindReceivables(receipt.getId(), receivables, createReqVO.getReceivables());

        // 注意：收款单为「未提交」状态，此时不核销应收单。
        //       只有收款单审批通过后，才会核销对应的应收单。
        return receipt.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceipt(ErpFinanceReceiptSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpFinanceReceiptDO receipt = validateFinanceReceiptExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(receipt.getStatus())) {
            throw exception(FINANCE_RECEIPT_UPDATE_FAIL_APPROVE, receipt.getNo());
        }
        // 1.2 校验客户
        if (updateReqVO.getCustomerId() != null) {
            crmCustomerApi.validateCustomer(updateReqVO.getCustomerId());
        }
        // 1.3 校验结算账户
        accountService.validateAccount(updateReqVO.getAccountId());
        // 1.4 校验财务人员
        if (updateReqVO.getFinanceUserId() != null) {
            adminUserApi.validateUser(updateReqVO.getFinanceUserId());
        }
        // 1.5 校验应收单的有效性，并返回校验通过的应收单
        List<ErpFinanceReceivableDO> receivables = validateFinanceReceivables(
                updateReqVO.getCustomerId(), updateReqVO.getReceivables(), updateReqVO.getId());

        // 2.1 更新收款单
        ErpFinanceReceiptDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinanceReceiptDO.class);
        calculateTotalPrice(updateObj, receivables);
        financeReceiptMapper.updateById(updateObj);
        // 2.2 重新绑定应收单：先解绑原有应收单，再绑定新的应收单
        unbindReceivables(receipt.getId());
        bindReceivables(receipt.getId(), receivables, updateReqVO.getReceivables());
    }

    /**
     * 计算收款单的合计金额、实际收款金额
     *
     * <p>口径：
     * <ul>
     *     <li>存在应收单时，合计金额 = 绑定应收单的「实际应收金额」之和；</li>
     *     <li>不存在应收单时，合计金额 = 前端传入的合计金额；</li>
     *     <li>实际收款 = 合计金额 - 优惠金额。</li>
     * </ul>
     *
     * <p>说明：应收单的「实际应收金额」（{@code actualPrice}）已经是现金口径了。
     * 它在生成应收单时就已经扣除了订单定金抵扣的部分，
     * 所以用户看到的、本次需要收到的钱，天然就是实际应收金额。
     */
    private void calculateTotalPrice(ErpFinanceReceiptDO receipt, List<ErpFinanceReceivableDO> receivables) {
        BigDecimal totalPrice = receipt.getTotalPrice() == null
                ? BigDecimal.ZERO : receipt.getTotalPrice();
        if (CollUtil.isNotEmpty(receivables)) {
            totalPrice = BigDecimal.ZERO;
            for (ErpFinanceReceivableDO receivable : receivables) {
                BigDecimal actualPrice = receivable.getActualPrice() != null
                        ? receivable.getActualPrice() : BigDecimal.ZERO;
                totalPrice = totalPrice.add(actualPrice);
            }
        }
        receipt.setTotalPrice(totalPrice);
        BigDecimal discountPrice = receipt.getDiscountPrice() == null
                ? BigDecimal.ZERO : receipt.getDiscountPrice();
        receipt.setReceiptPrice(totalPrice.subtract(discountPrice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFinanceReceiptAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpFinanceReceiptDO biz = validateFinanceReceiptExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(FINANCE_RECEIPT_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.FINANCE_RECEIPT, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.FINANCE_RECEIPT);
        financeReceiptMapper.updateById(new ErpFinanceReceiptDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelFinanceReceiptAudit(Long id) {
        // 1.1 校验存在
        ErpFinanceReceiptDO biz = validateFinanceReceiptExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(FINANCE_RECEIPT_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        updateFinanceReceiptStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceiptAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpFinanceReceiptDO biz = validateFinanceReceiptExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（核销应收单等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateFinanceReceiptStatus(id, auditStatus);
            financeReceiptMapper.updateById(new ErpFinanceReceiptDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            return;
        }
        // 1.4 其他结果：仅更新状态
        financeReceiptMapper.updateById(new ErpFinanceReceiptDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceiptStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpFinanceReceiptDO receipt = validateFinanceReceiptExists(id);
        // 1.2 校验状态
        if (receipt.getStatus().equals(status)) {
            throw exception(approve ? FINANCE_RECEIPT_APPROVE_FAIL : FINANCE_RECEIPT_PROCESS_FAIL);
        }

        // 2. 更新状态
        int updateCount = financeReceiptMapper.updateByIdAndStatus(id, receipt.getStatus(),
                new ErpFinanceReceiptDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? FINANCE_RECEIPT_APPROVE_FAIL : FINANCE_RECEIPT_PROCESS_FAIL);
        }

        // 3. 审批通过：核销对应的应收单，并更新销售出库、退货的收款金额情况
        //    反审批（回到未提交）：取消核销，并回写收款金额
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByReceiptId(id);
        if (approve) {
            verificationReceivable(receivables);
        } else {
            unVerificationReceivable(receivables);
        }
        updateSalePrice(receivables);

        // 4. 更新结算账户的收款金额与账户余额：
        //    审批通过：收款金额 +，账户余额 +；
        //    反审批：回滚，收款金额 -，账户余额 -
        BigDecimal receiptPrice = receipt.getReceiptPrice() == null
                ? BigDecimal.ZERO : receipt.getReceiptPrice();
        accountService.updateReceiptBalance(receipt.getAccountId(),
                approve ? receiptPrice : receiptPrice.negate());
    }

    /**
     * 校验应收单的有效性
     *
     * <p>校验点：
     * <ol>
     *     <li>应收单存在；</li>
     *     <li>应收单已审核通过；</li>
     *     <li>应收单尚未被核销（{@code receiptId IS NULL}），
     *         或已被当前正在编辑的收款单绑定；</li>
     *     <li>应收单的客户与收款单的客户相同。</li>
     * </ol>
     *
     * @param customerId       客户编号
     * @param list             收款单绑定的应收单列表
     * @param currentReceiptId 当前收款单编号，为空表示新增
     * @return 校验通过的应收单列表
     */
    private List<ErpFinanceReceivableDO> validateFinanceReceivables(
            Long customerId,
            List<ErpFinanceReceiptSaveReqVO.Receivable> list,
            Long currentReceiptId) {
        // 0. 应收单列表允许为空（先收款、后补应收单的场景）
        if (CollUtil.isEmpty(list)) {
            return List.of();
        }
        // 1. 应收单编号不能重复
        List<Long> receivableIds = convertList(list, ErpFinanceReceiptSaveReqVO.Receivable::getId);
        if (new HashSet<>(receivableIds).size() != receivableIds.size()) {
            throw exception(FINANCE_RECEIPT_RECEIVABLE_DUPLICATE);
        }
        // 2. 逐个校验应收单
        return convertList(list, o -> {
            ErpFinanceReceivableDO receivable = financeReceivableMapper.selectById(o.getId());
            if (receivable == null) {
                throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
            }
            if (!CommonAuditStatusEnum.APPROVE.getStatus().equals(receivable.getStatus())) {
                throw exception(FINANCE_RECEIVABLE_NOT_APPROVE);
            }
            // 已绑定到其他收款单的应收单，不允许重复绑定；
            // 已绑定到当前收款单的应收单（编辑场景），允许继续保留
            if (receivable.getReceiptId() != null
                    && !Objects.equals(receivable.getReceiptId(), currentReceiptId)) {
                throw exception(FINANCE_RECEIVABLE_ALREADY_VERIFICATION, receivable.getNo());
            }
            if (!Objects.equals(receivable.getCustomerId(), customerId)) {
                throw exception(FINANCE_RECEIPT_CUSTOMER_DIFFERENT, receivable.getNo());
            }
            return receivable;
        });
    }

    /**
     * 绑定应收单到收款单
     *
     * <p>绑定关系记录在应收单的 {@code receiptId} 上。
     *
     * <p>说明：明细行上的「本次收款」就是应收单的实际应收金额（{@code actualPrice}），
     * 由系统在生成应收单时算好，用户不可修改，所以这里不需要回写金额。
     * 明细行上的备注直接写入应收单自己的 {@code remark}（用户自己填的备注），
     * 与应收单的 {@code actualPriceRemark}（系统生成的实际金额说明）互不影响。
     *
     * @param receiptId   收款单编号
     * @param receivables 应收单列表
     * @param reqList     前端提交的应收单明细（含备注）
     */
    private void bindReceivables(Long receiptId, List<ErpFinanceReceivableDO> receivables,
                                 List<ErpFinanceReceiptSaveReqVO.Receivable> reqList) {
        Map<Long, ErpFinanceReceiptSaveReqVO.Receivable> reqMap = convertMap(reqList,
                ErpFinanceReceiptSaveReqVO.Receivable::getId);
        for (ErpFinanceReceivableDO receivable : receivables) {
            ErpFinanceReceiptSaveReqVO.Receivable req = reqMap.get(receivable.getId());
            // 回写绑定关系、备注
            // 注意：这里用 update + set 显式赋值，因为 updateById 会忽略 null 字段，
            //      导致「清空备注」时不生效
            financeReceivableMapper.update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                    .eq(ErpFinanceReceivableDO::getId, receivable.getId())
                    .set(ErpFinanceReceivableDO::getReceiptId, receiptId)
                    .set(ErpFinanceReceivableDO::getIsBind, CommonWhetherEnum.WHETHER_1.getStatus())
                    .set(ErpFinanceReceivableDO::getRemark, req != null ? req.getRemark() : null));
        }
    }

    /**
     * 解绑收款单上的所有应收单
     *
     * @param receiptId 收款单编号
     */
    private void unbindReceivables(Long receiptId) {
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByReceiptId(receiptId);
        for (ErpFinanceReceivableDO receivable : receivables) {
            financeReceivableMapper.unbindReceipt(receivable.getId());
        }
    }

    /**
     * 核销应收单
     *
     * <p>核销是「全额」动作：应收单的实际应收金额（{@code actualPrice}）
     * 一次性计入业务单据的已收金额，所以只需要把「是否核销」置为「是」。
     */
    private void verificationReceivable(List<ErpFinanceReceivableDO> receivables) {
        for (ErpFinanceReceivableDO receivable : receivables) {
            financeReceivableMapper.verification(receivable.getId());
        }
    }

    /**
     * 取消核销应收单
     *
     * <p>收款单反审批时调用。
     */
    private void unVerificationReceivable(List<ErpFinanceReceivableDO> receivables) {
        for (ErpFinanceReceivableDO receivable : receivables) {
            financeReceivableMapper.unVerification(receivable.getId());
        }
    }

    /**
     * 回写业务单据的已收金额
     *
     * <p>口径：
     * <ul>
     *     <li>销售出库单：已收金额 = Σ（挂在它上面的应收单的已核销现金金额）
     *         + Σ（这些应收单被订单定金抵扣的金额）；</li>
     *     <li>销售退货单：退款金额 = Σ（挂在它上面的应收单的已核销金额，取负）；</li>
     *     <li>销售订单：汇总其下所有出库单的已收金额 - 退货单的退款金额。</li>
     * </ul>
     *
     * <p>注意：订单直绑的「定金」应收单不再单独累加到订单上，
     * 因为定金抵扣的部分已经体现在出库单的已收金额里了，再加一次会重复计算。
     */
    private void updateSalePrice(List<ErpFinanceReceivableDO> receivables) {
        // 1. 先回写出库单、退货单的已收金额
        Set<Long> changedOutIds = new HashSet<>();
        Set<Long> changedReturnIds = new HashSet<>();
        Set<Long> changedOrderIds = new HashSet<>();
        receivables.forEach(receivable -> {
            if (receivable.getBizId() == null) {
                // 该应收单没有绑定业务单据，无需回写
                return;
            }
            if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus().equals(receivable.getBizType())) {
                // 销售订单：汇总口径
                changedOrderIds.add(receivable.getBizId());
            } else if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus().equals(receivable.getBizType())) {
                changedOutIds.add(receivable.getBizId());
            } else if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus().equals(receivable.getBizType())) {
                BigDecimal totalReceiptPrice = financeReceivableMapper.selectActualPriceSumByBizTypeAndBizId(
                        receivable.getBizType(), receivable.getBizId());
                saleReturnService.updateSaleReturnRefundPrice(receivable.getBizId(), totalReceiptPrice.negate());
                changedReturnIds.add(receivable.getBizId());
            }
        });
        // 2. 刷新受影响的销售出库单的已收金额
        //    注意：出库单的已收金额需要按「已核销现金 + 定金抵扣」重新计算，
        //         所以统一走 refreshSaleOutReceivablePrice（它内部会回写出库单）
        changedOutIds.forEach(outId -> {
            ErpSaleOutDO saleOut = saleOutService.getSaleOut(outId);
            if (saleOut == null) {
                return;
            }
            if (saleOut.getOrderId() != null) {
                changedOrderIds.add(saleOut.getOrderId());
            }
            financeReceivableService.refreshSaleOutReceivablePrice(saleOut.getOrderId());
        });
        // 3. 再刷新受影响的销售订单的已收金额
        //    注意：出库单 / 退货单上的 orderId 需要回查，因为订单的汇总依赖它们
        changedReturnIds.forEach(returnId -> {
            ErpSaleReturnDO saleReturn = saleReturnService.getSaleReturn(returnId);
            if (saleReturn != null && saleReturn.getOrderId() != null) {
                changedOrderIds.add(saleReturn.getOrderId());
            }
        });
        changedOrderIds.forEach(saleOrderService::refreshSaleOrderReceiptPrice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFinanceReceipt(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpFinanceReceiptDO> receipts = financeReceiptMapper.selectByIds(ids);
        if (CollUtil.isEmpty(receipts)) {
            return;
        }
        receipts.forEach(receipt -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(receipt.getStatus())) {
                throw exception(FINANCE_RECEIPT_DELETE_FAIL_APPROVE, receipt.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        receipts.forEach(receipt -> {
            // 2.1 删除收款单
            financeReceiptMapper.deleteById(receipt.getId());
            // 2.2 取消核销应收单，并更新销售出库、退货的收款金额情况
            List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByReceiptId(receipt.getId());
            unVerificationReceivable(receivables);
            unbindReceivables(receipt.getId());
            updateSalePrice(receivables);
        });
    }

    private ErpFinanceReceiptDO validateFinanceReceiptExists(Long id) {
        ErpFinanceReceiptDO receipt = financeReceiptMapper.selectById(id);
        if (receipt == null) {
            throw exception(FINANCE_RECEIPT_NOT_EXISTS);
        }
        return receipt;
    }

    @Override
    public ErpFinanceReceiptDO getFinanceReceipt(Long id) {
        return financeReceiptMapper.selectById(id);
    }

    @Override
    public PageResult<ErpFinanceReceiptDO> getFinanceReceiptPage(ErpFinanceReceiptPageReqVO pageReqVO) {
        return financeReceiptMapper.selectPage(pageReqVO);
    }

    // ==================== 应收单 ====================

    @Override
    public List<ErpFinanceReceivableDO> getFinanceReceivableListByReceiptId(Long receiptId) {
        return financeReceivableMapper.selectListByReceiptId(receiptId);
    }

    @Override
    public List<ErpFinanceReceivableDO> getFinanceReceivableListByReceiptIds(Collection<Long> receiptIds) {
        if (CollUtil.isEmpty(receiptIds)) {
            return Collections.emptyList();
        }
        return financeReceivableMapper.selectListByReceiptIds(receiptIds);
    }

    @Override
    public Map<Long, String> getFinanceReceiptNoMap(Collection<Long> receiptIds) {
        if (CollUtil.isEmpty(receiptIds)) {
            return Collections.emptyMap();
        }
        List<ErpFinanceReceiptDO> receipts = financeReceiptMapper.selectByIds(receiptIds);
        return convertMap(receipts, ErpFinanceReceiptDO::getId, ErpFinanceReceiptDO::getNo);
    }

}
