package com.lz.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import com.lz.module.erp.dal.mysql.finance.ErpFinancePayableMapper;
import com.lz.module.erp.dal.mysql.finance.ErpFinancePaymentMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinancePayableBizTypeEnum;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.purchase.ErpPurchaseInService;
import com.lz.module.erp.service.purchase.ErpPurchaseOrderService;
import com.lz.module.erp.service.purchase.ErpPurchaseReturnService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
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
 * ERP 付款单 Service 实现类
 *
 * <p>付款单与应付单（{@link ErpFinancePayableDO}）是 1 对多关系：一张付款单可以绑定多张应付单。
 * 绑定关系记录在应付单的 {@code paymentId} 上，付款单本身不存储应付单编号。
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpFinancePaymentServiceImpl implements ErpFinancePaymentService {

    @Resource
    private ErpFinancePaymentMapper financePaymentMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpFinancePayableMapper financePayableMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpSupplierService supplierService;
    @Resource
    private ErpAccountService accountService;
    @Resource
    private ErpPurchaseOrderService purchaseOrderService;
    @Resource
    private ErpPurchaseInService purchaseInService;
    @Resource
    private ErpPurchaseReturnService purchaseReturnService;
    @Resource
    private ErpFinancePayableService financePayableService;

    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFinancePayment(ErpFinancePaymentSaveReqVO createReqVO) {
        // 1.1 校验供应商
        if (createReqVO.getSupplierId() != null) {
            supplierService.validateSupplier(createReqVO.getSupplierId());
        }
        // 1.2 校验结算账户
        accountService.validateAccount(createReqVO.getAccountId());
        // 1.3 校验财务人员
        if (createReqVO.getFinanceUserId() != null) {
            adminUserApi.validateUser(createReqVO.getFinanceUserId());
        }
        // 1.4 校验应付单的有效性，并返回校验通过的应付单
        List<ErpFinancePayableDO> payables = validateFinancePayables(
                createReqVO.getSupplierId(), createReqVO.getPayables(), null);
        // 1.5 生成付款单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYMENT_NO_PREFIX);
        if (financePaymentMapper.selectByNo(no) != null) {
            throw exception(FINANCE_PAYMENT_NO_EXISTS);
        }

        // 2.1 插入付款单
        ErpFinancePaymentDO payment = BeanUtils.toBean(createReqVO, ErpFinancePaymentDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()));
        calculateTotalPrice(payment, payables);
        financePaymentMapper.insert(payment);
        // 2.2 绑定应付单：更新应付单的付款单编号、应付金额、备注
        bindPayables(payment.getId(), payables, createReqVO.getPayables());

        // 注意：付款单为「未提交」状态，此时不核销应付单。
        //       只有付款单审批通过后，才会核销对应的应付单。
        return payment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePayment(ErpFinancePaymentSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpFinancePaymentDO payment = validateFinancePaymentExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(payment.getStatus())) {
            throw exception(FINANCE_PAYMENT_UPDATE_FAIL_APPROVE, payment.getNo());
        }
        // 1.2 校验供应商
        if (updateReqVO.getSupplierId() != null) {
            supplierService.validateSupplier(updateReqVO.getSupplierId());
        }
        // 1.3 校验结算账户
        accountService.validateAccount(updateReqVO.getAccountId());
        // 1.4 校验财务人员
        if (updateReqVO.getFinanceUserId() != null) {
            adminUserApi.validateUser(updateReqVO.getFinanceUserId());
        }
        // 1.5 校验应付单的有效性，并返回校验通过的应付单
        List<ErpFinancePayableDO> payables = validateFinancePayables(
                updateReqVO.getSupplierId(), updateReqVO.getPayables(), updateReqVO.getId());

        // 2.1 更新付款单
        ErpFinancePaymentDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinancePaymentDO.class);
        calculateTotalPrice(updateObj, payables);
        financePaymentMapper.updateById(updateObj);
        // 2.2 重新绑定应付单：先解绑原有应付单，再绑定新的应付单
        unbindPayables(payment.getId());
        bindPayables(payment.getId(), payables, updateReqVO.getPayables());
    }

    /**
     * 计算付款单的合计金额、实际付款金额
     *
     * <p>存在应付单时：合计金额 = 绑定应付单的「实际应付金额」之和；实际付款 = 合计金额 - 优惠金额。
     * <p>不存在应付单时：合计金额使用前端传入的金额；实际付款 = 传入合计金额 - 优惠金额。
     *
     * <p>说明：应付单的「实际应付金额」（{@code actualPrice}）已经是现金口径了。
     * 它在生成应付单时就已经扣除了订单定金抵扣的部分，
     * 所以用户看到的、本次需要付出去的钱，天然就是实际应付金额。
     */
    private void calculateTotalPrice(ErpFinancePaymentDO payment, List<ErpFinancePayableDO> payables) {
        BigDecimal totalPrice = payment.getTotalPrice() == null
                ? BigDecimal.ZERO : payment.getTotalPrice();
        if (CollUtil.isNotEmpty(payables)) {
            totalPrice = BigDecimal.ZERO;
            for (ErpFinancePayableDO payable : payables) {
                BigDecimal actualPrice = payable.getActualPrice() != null
                        ? payable.getActualPrice() : BigDecimal.ZERO;
                totalPrice = totalPrice.add(actualPrice);
            }
        }
        payment.setTotalPrice(totalPrice);
        BigDecimal discountPrice = payment.getDiscountPrice() == null
                ? BigDecimal.ZERO : payment.getDiscountPrice();
        payment.setPaymentPrice(totalPrice.subtract(discountPrice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFinancePaymentAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpFinancePaymentDO biz = validateFinancePaymentExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(FINANCE_PAYMENT_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.FINANCE_PAYMENT, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.FINANCE_PAYMENT);
        financePaymentMapper.updateById(new ErpFinancePaymentDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelFinancePaymentAudit(Long id) {
        // 1.1 校验存在
        ErpFinancePaymentDO biz = validateFinancePaymentExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(FINANCE_PAYMENT_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        updateFinancePaymentStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePaymentAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpFinancePaymentDO biz = validateFinancePaymentExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（核销应付单等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateFinancePaymentStatus(id, auditStatus);
            financePaymentMapper.updateById(new ErpFinancePaymentDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            return;
        }
        // 1.4 其他结果：仅更新状态
        financePaymentMapper.updateById(new ErpFinancePaymentDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePaymentStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpFinancePaymentDO payment = validateFinancePaymentExists(id);
        // 1.2 校验状态
        if (payment.getStatus().equals(status)) {
            throw exception(approve ? FINANCE_PAYMENT_APPROVE_FAIL : FINANCE_PAYMENT_PROCESS_FAIL);
        }

        // 2. 更新状态
        int updateCount = financePaymentMapper.updateByIdAndStatus(id, payment.getStatus(),
                new ErpFinancePaymentDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? FINANCE_PAYMENT_APPROVE_FAIL : FINANCE_PAYMENT_PROCESS_FAIL);
        }

        // 3. 审批通过：核销对应的应付单，并更新采购入库、退货的付款金额情况
        //    反审批（回到未提交）：取消核销，并回写付款金额
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByPaymentId(id);
        if (approve) {
            verificationPayable(payables);
        } else {
            unVerificationPayable(payables);
        }
        updatePurchasePrice(payables);

        // 4. 更新结算账户的支付金额与账户余额：
        //    审批通过：支付金额 +，账户余额 -；
        //    反审批：回滚，支付金额 -，账户余额 +
        BigDecimal paymentPrice = payment.getPaymentPrice() == null
                ? BigDecimal.ZERO : payment.getPaymentPrice();
        accountService.updatePaymentBalance(payment.getAccountId(),
                approve ? paymentPrice : paymentPrice.negate());
    }

    /**
     * 校验应付单的有效性
     *
     * <p>校验点：
     * <ol>
     *     <li>应付单存在；</li>
     *     <li>应付单已审核通过；</li>
     *     <li>应付单尚未被核销（{@code paymentId IS NULL}），
     *         或已被当前正在编辑的付款单绑定；</li>
     *     <li>应付单的供应商与付款单的供应商相同。</li>
     * </ol>
     *
     * @param supplierId       供应商编号
     * @param list             付款单绑定的应付单列表
     * @param currentPaymentId 当前付款单编号，为空表示新增
     * @return 校验通过的应付单列表
     */
    private List<ErpFinancePayableDO> validateFinancePayables(
            Long supplierId,
            List<ErpFinancePaymentSaveReqVO.Payable> list,
            Long currentPaymentId) {
        // 0. 应付单列表允许为空（先付定金、后有入库单的场景）
        if (CollUtil.isEmpty(list)) {
            return List.of();
        }
        // 1. 应付单编号不能重复
        List<Long> payableIds = convertList(list, ErpFinancePaymentSaveReqVO.Payable::getId);
        if (new HashSet<>(payableIds).size() != payableIds.size()) {
            throw exception(FINANCE_PAYMENT_PAYABLE_DUPLICATE);
        }
        // 2. 逐个校验应付单
        return convertList(list, o -> {
            ErpFinancePayableDO payable = financePayableMapper.selectById(o.getId());
            if (payable == null) {
                throw exception(FINANCE_PAYABLE_NOT_EXISTS);
            }
            if (!CommonAuditStatusEnum.APPROVE.getStatus().equals(payable.getStatus())) {
                throw exception(FINANCE_PAYABLE_NOT_APPROVE);
            }
            // 已绑定到其他付款单的应付单，不允许重复绑定；
            // 已绑定到当前付款单的应付单（编辑场景），允许继续保留
            if (payable.getPaymentId() != null
                    && !Objects.equals(payable.getPaymentId(), currentPaymentId)) {
                throw exception(FINANCE_PAYABLE_ALREADY_VERIFICATION, payable.getNo());
            }
            if (!Objects.equals(payable.getSupplierId(), supplierId)) {
                throw exception(FINANCE_PAYMENT_SUPPLIER_DIFFERENT, payable.getNo());
            }
            return payable;
        });
    }

    /**
     * 绑定应付单到付款单
     *
     * <p>绑定关系记录在应付单的 {@code paymentId} 上。
     *
     * <p>说明：明细行上的「本次付款」就是应付单的实际应付金额（{@code actualPrice}），
     * 由系统在生成应付单时算好，用户不可修改，所以这里不需要回写金额。
     * 明细行上的备注直接写入应付单自己的 {@code remark}（用户自己填的备注），
     * 与应付单的 {@code actualPriceRemark}（系统生成的实际金额说明）互不影响。
     *
     * @param paymentId 付款单编号
     * @param payables  应付单列表
     * @param reqList   前端提交的应付单明细（含备注）
     */
    private void bindPayables(Long paymentId, List<ErpFinancePayableDO> payables,
                              List<ErpFinancePaymentSaveReqVO.Payable> reqList) {
        Map<Long, ErpFinancePaymentSaveReqVO.Payable> reqMap = convertMap(reqList,
                ErpFinancePaymentSaveReqVO.Payable::getId);
        for (ErpFinancePayableDO payable : payables) {
            ErpFinancePaymentSaveReqVO.Payable req = reqMap.get(payable.getId());
            // 回写绑定关系、备注
            // 注意：这里用 update + set 显式赋值，因为 updateById 会忽略 null 字段，
            //      导致「清空备注」时不生效
            financePayableMapper.update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                    .eq(ErpFinancePayableDO::getId, payable.getId())
                    .set(ErpFinancePayableDO::getPaymentId, paymentId)
                    .set(ErpFinancePayableDO::getIsBind, CommonWhetherEnum.WHETHER_1.getStatus())
                    .set(ErpFinancePayableDO::getRemark, req != null ? req.getRemark() : null));
        }
    }

    /**
     * 解绑付款单上的所有应付单
     *
     * @param paymentId 付款单编号
     */
    private void unbindPayables(Long paymentId) {
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByPaymentId(paymentId);
        for (ErpFinancePayableDO payable : payables) {
            financePayableMapper.unbindPayment(payable.getId());
        }
    }

    /**
     * 核销应付单
     *
     * <p>核销是「全额」动作：应付单的实际应付金额（{@code actualPrice}）
     * 一次性计入业务单据的已付金额，所以只需要把「是否核销」置为「是」。
     */
    private void verificationPayable(List<ErpFinancePayableDO> payables) {
        for (ErpFinancePayableDO payable : payables) {
            financePayableMapper.verification(payable.getId());
        }
    }

    /**
     * 取消核销应付单
     *
     * <p>付款单反审批时调用。
     */
    private void unVerificationPayable(List<ErpFinancePayableDO> payables) {
        for (ErpFinancePayableDO payable : payables) {
            financePayableMapper.unVerification(payable.getId());
        }
    }

    /**
     * 回写业务单据的已付金额
     *
     * <p>口径：
     * <ul>
     *     <li>采购入库单：已付金额 = Σ（挂在它上面的应付单的已核销现金金额）
     *         + Σ（这些应付单被订单定金抵扣的金额）；</li>
     *     <li>采购退货单：退款金额 = Σ（挂在它上面的应付单的已核销金额，取负）；</li>
     *     <li>采购订单：汇总其下所有入库单的已付金额 - 退货单的退款金额。</li>
     * </ul>
     *
     * <p>注意：订单直绑的「定金」应付单不再单独累加到订单上，
     * 因为定金抵扣的部分已经体现在入库单的已付金额里了，再加一次会重复计算。
     */
    private void updatePurchasePrice(List<ErpFinancePayableDO> payables) {
        Set<Long> changedInIds = new HashSet<>();
        Set<Long> changedReturnIds = new HashSet<>();
        Set<Long> changedOrderIds = new HashSet<>();
        payables.forEach(payable -> {
            if (payable.getBizId() == null) {
                // 该应付单没有绑定业务单据，无需回写
                return;
            }
            if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus().equals(payable.getBizType())) {
                // 采购订单：汇总口径
                changedOrderIds.add(payable.getBizId());
            } else if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus().equals(payable.getBizType())) {
                changedInIds.add(payable.getBizId());
            } else if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus().equals(payable.getBizType())) {
                BigDecimal totalPaymentPrice = financePayableMapper.selectActualPriceSumByBizTypeAndBizId(
                        payable.getBizType(), payable.getBizId());
                purchaseReturnService.updatePurchaseReturnRefundPrice(payable.getBizId(), totalPaymentPrice.negate());
                changedReturnIds.add(payable.getBizId());
            }
        });
        // 刷新受影响的采购入库单的已付金额
        // 注意：入库单的已付金额需要按「已核销现金 + 定金抵扣」重新计算，
        //      所以统一走 refreshPurchaseInPayablePrice（它内部会回写入库单）
        changedInIds.forEach(inId -> {
            ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(inId);
            if (purchaseIn == null) {
                return;
            }
            if (purchaseIn.getOrderId() != null) {
                changedOrderIds.add(purchaseIn.getOrderId());
            }
            financePayableService.refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
        });
        changedReturnIds.forEach(returnId -> {
            ErpPurchaseReturnDO purchaseReturn = purchaseReturnService.getPurchaseReturn(returnId);
            if (purchaseReturn != null && purchaseReturn.getOrderId() != null) {
                changedOrderIds.add(purchaseReturn.getOrderId());
            }
        });
        changedOrderIds.forEach(purchaseOrderService::refreshPurchaseOrderPaymentPrice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFinancePayment(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpFinancePaymentDO> payments = financePaymentMapper.selectByIds(ids);
        if (CollUtil.isEmpty(payments)) {
            return;
        }
        payments.forEach(payment -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(payment.getStatus())) {
                throw exception(FINANCE_PAYMENT_DELETE_FAIL_APPROVE, payment.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        payments.forEach(payment -> {
            // 2.1 删除付款单
            financePaymentMapper.deleteById(payment.getId());
            // 2.2 取消核销应付单，并更新采购入库、退货的付款金额情况
            List<ErpFinancePayableDO> payables = financePayableMapper.selectListByPaymentId(payment.getId());
            unVerificationPayable(payables);
            unbindPayables(payment.getId());
            updatePurchasePrice(payables);
        });
    }

    private ErpFinancePaymentDO validateFinancePaymentExists(Long id) {
        ErpFinancePaymentDO payment = financePaymentMapper.selectById(id);
        if (payment == null) {
            throw exception(FINANCE_PAYMENT_NOT_EXISTS);
        }
        return payment;
    }

    @Override
    public ErpFinancePaymentDO getFinancePayment(Long id) {
        return financePaymentMapper.selectById(id);
    }

    @Override
    public PageResult<ErpFinancePaymentDO> getFinancePaymentPage(ErpFinancePaymentPageReqVO pageReqVO) {
        return financePaymentMapper.selectPage(pageReqVO);
    }

    // ==================== 应付单 ====================

    @Override
    public List<ErpFinancePayableDO> getFinancePayableListByPaymentId(Long paymentId) {
        return financePayableMapper.selectListByPaymentId(paymentId);
    }

    @Override
    public List<ErpFinancePayableDO> getFinancePayableListByPaymentIds(Collection<Long> paymentIds) {
        if (CollUtil.isEmpty(paymentIds)) {
            return Collections.emptyList();
        }
        return financePayableMapper.selectListByPaymentIds(paymentIds);
    }

    @Override
    public Map<Long, String> getFinancePaymentNoMap(Collection<Long> paymentIds) {
        if (CollUtil.isEmpty(paymentIds)) {
            return Collections.emptyMap();
        }
        List<ErpFinancePaymentDO> payments = financePaymentMapper.selectByIds(paymentIds);
        return convertMap(payments, ErpFinancePaymentDO::getId, ErpFinancePaymentDO::getNo);
    }

}
