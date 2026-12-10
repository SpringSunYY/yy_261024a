package com.lz.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.dal.mysql.finance.ErpFinancePayableMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseInMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinancePayableBizTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceSourceTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import com.lz.module.erp.service.purchase.ErpPurchaseInService;
import com.lz.module.erp.service.purchase.ErpPurchaseOrderService;
import com.lz.module.erp.service.purchase.ErpPurchaseReturnService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.convertList;
import static com.lz.framework.common.util.collection.CollectionUtils.convertSet;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;
import static com.lz.module.erp.enums.LogRecordConstants.*;

/**
 * 应付单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpFinancePayableServiceImpl implements ErpFinancePayableService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    /**
     * 「定金抵扣说明」的国际化键名
     */
    private static final String PAYABLE_DEPOSIT_REMARK_I18N_KEY =
            "erp.financePayable.back.depositRemark";
    /**
     * 「定金抵扣说明」的默认文案（翻译缺失时的兜底），使用 {} 占位符
     */
    private static final String PAYABLE_DEPOSIT_REMARK_DEFAULT =
            "本单应付 {} 元，已抵扣定金 {} 元，实际应付 {} 元";

    @Resource
    private ErpFinancePayableMapper financePayableMapper;
    @Resource
    private ErpPurchaseInMapper purchaseInMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpSupplierService supplierService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖（采购订单审核通过时会生成应付单）
    private ErpPurchaseOrderService purchaseOrderService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖（采购入库依赖采购订单，采购订单依赖应付单）
    private ErpPurchaseInService purchaseInService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpPurchaseReturnService purchaseReturnService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpFinancePaymentService financePaymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFinancePayable(ErpFinancePayableSaveReqVO createReqVO) {
        // 1.1 校验供应商
        if (createReqVO.getSupplierId() != null) {
            supplierService.validateSupplier(createReqVO.getSupplierId());
        }
        // 1.2 生成应付单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYABLE_NO_PREFIX);
        if (financePayableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_PAYABLE_NO_EXISTS);
        }
        // 1.4 业务单号由后端根据业务单据推导，避免前端传错
        if (createReqVO.getBizType() != null && createReqVO.getBizId() != null) {
            createReqVO.setBizNo(getBizNo(createReqVO.getBizType(), createReqVO.getBizId()));
        }
        // 1.6 校验本次付款不超过应付金额
        validatePaymentPrice(createReqVO.getPaymentPrice());

        //如果是退款，默认为负数
        if (createReqVO.getType().equals(ErpFinanceTypeEnum.TYPE_4.getStatus())) {
            createReqVO.setPaymentPrice(createReqVO.getPaymentPrice().negate());
        }

        // 2.1 插入应付单。来源为「手动添加」，状态为「未提交」，需走 BPM 审批
        //     注意：是否核销由后端强制置为「否」，只有付款单审批通过后才会核销
        ErpFinancePayableDO payable = BeanUtils.toBean(createReqVO, ErpFinancePayableDO.class, in -> in
                .setNo(no)
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_1.getStatus())
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus()));
        // 2.2 手动创建的应付单没有订单定金抵扣，实际应付金额 = 应付金额
        BigDecimal paymentPrice = payable.getPaymentPrice() == null
                ? BigDecimal.ZERO : payable.getPaymentPrice();
        payable.setActualPrice(paymentPrice);
        financePayableMapper.insert(payable);
        return payable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePayable(ErpFinancePayableSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpFinancePayableDO payable = validateFinancePayableExists(updateReqVO.getId());
        // 1.2 已审核的应付单不允许修改
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(payable.getStatus())) {
            throw exception(FINANCE_PAYABLE_UPDATE_FAIL_APPROVE, payable.getNo());
        }
        // 1.3 校验供应商
        if (updateReqVO.getSupplierId() != null) {
            supplierService.validateSupplier(updateReqVO.getSupplierId());
        }
        // 1.4 业务单号由后端根据业务单据推导
        if (updateReqVO.getBizType() != null && updateReqVO.getBizId() != null) {
            updateReqVO.setBizNo(getBizNo(updateReqVO.getBizType(), updateReqVO.getBizId()));
        }
        // 1.6 校验本次付款不超过应付金额
        validatePaymentPrice(updateReqVO.getPaymentPrice());

        //如果是退款，默认为负数
        if (updateReqVO.getType().equals(ErpFinanceTypeEnum.TYPE_4.getStatus())) {
            updateReqVO.setPaymentPrice(updateReqVO.getPaymentPrice().negate());
        }

        // 2.1 更新应付单（单号、来源、审批状态等由系统维护，不允许前端覆盖）
        ErpFinancePayableDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinancePayableDO.class);
        updateObj.setNo(null).setStatus(null).setProcessInstanceId(null).setProcessInstanceRecords(null)
                .setPaymentId(null).setIsBind(null).setIsVerification(null).setSourceType(null);
        // 2.2 实际金额由系统维护：手动修改的应付单没有订单定金抵扣，实际金额 = 应付金额
        BigDecimal paymentPrice = updateObj.getPaymentPrice() == null
                ? BigDecimal.ZERO : updateObj.getPaymentPrice();
        updateObj.setActualPrice(paymentPrice);
        financePayableMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = ERP_FINANCE_PAYABLE_TYPE, subType = ERP_FINANCE_PAYABLE_DELETE_SUB_TYPE,
            bizNo = "{{#id}}", success = ERP_FINANCE_PAYABLE_DELETE_SUCCESS)
    public void deleteFinancePayable(Long id) {
        // 1.1 校验存在
        ErpFinancePayableDO payable = validateFinancePayableExists(id);
        // 1.2 已审核的应付单不允许删除
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(payable.getStatus())) {
            throw exception(FINANCE_PAYABLE_DELETE_FAIL_APPROVE, payable.getNo());
        }
        // 2. 删除
        financePayableMapper.deleteById(id);
        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("payableNo", payable.getNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = ERP_FINANCE_PAYABLE_TYPE, subType = ERP_FINANCE_PAYABLE_DELETE_SUB_TYPE,
            bizNo = "{{#bizId}}", success = ERP_FINANCE_PAYABLE_DELETE_LIST_SUCCESS)
    public void deleteFinancePayableListByIds(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpFinancePayableDO> payables = financePayableMapper.selectByIds(ids);
        if (CollUtil.isEmpty(payables)) {
            return;
        }
        payables.forEach(payable -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(payable.getStatus())) {
                throw exception(FINANCE_PAYABLE_DELETE_FAIL_APPROVE, payable.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        payables.forEach(payable -> {
            // 2.1 删除应付单
            financePayableMapper.deleteById(payable.getId());
        });
        // 2.2 记录操作日志上下文
        LogRecordContext.putVariable("bizId", payables.get(0).getId());
        LogRecordContext.putVariable("payableNos",
                payables.stream().map(ErpFinancePayableDO::getNo).collect(Collectors.joining("、")));
    }

    @Override
    public ErpFinancePayableDO getFinancePayable(Long id) {
        return financePayableMapper.selectById(id);
    }

    @Override
    public ErpFinancePayableDetailInfoRespVO getFinancePayableDetailInfo(Long id) {
        ErpFinancePayableDetailInfoRespVO detailInfo = new ErpFinancePayableDetailInfoRespVO();
        ErpFinancePayableDO payable = financePayableMapper.selectById(id);
        if (payable == null) {
            return detailInfo;
        }
        // 1. 应付单本身，补充供应商名称、付款单号
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                convertSet(Collections.singletonList(payable), ErpFinancePayableDO::getSupplierId));
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(Collections.singletonList(payable), ErpFinancePayableDO::getPaymentId));
        detailInfo.setPayable(BeanUtils.toBean(payable, ErpFinancePayableRespVO.class, vo -> {
            MapUtils.findAndThen(supplierMap, vo.getSupplierId(), supplier -> vo.setSupplierName(supplier.getName()));
            vo.setPaymentNo(paymentNoMap.get(vo.getPaymentId()));
        }));
        // 2. 根据业务类型推导所属采购订单编号，无论订单是否审批通过都返回；无采购订单查询权限时不加载
        if (!securityFrameworkService.hasPermission(ErpPermissionConstants.PURCHASE_ORDER_QUERY)) {
            return detailInfo;
        }
        Long orderId = getPurchaseOrderIdByBiz(payable.getBizType(), payable.getBizId());
        if (orderId != null) {
            detailInfo.setOrder(purchaseOrderService.getPurchaseOrderInfo(orderId));
        }
        return detailInfo;
    }

    /**
     * 根据应付单的业务类型与业务编号，推导所属采购订单编号
     *
     * <p>业务类型：1 采购订单、2 采购入库、3 采购退货。
     */
    private Long getPurchaseOrderIdByBiz(Integer bizType, Long bizId) {
        if (bizId == null || bizType == null) {
            return null;
        }
        if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus().equals(bizType)) {
            return bizId;
        }
        if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus().equals(bizType)) {
            ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(bizId);
            return purchaseIn != null ? purchaseIn.getOrderId() : null;
        }
        if (ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus().equals(bizType)) {
            ErpPurchaseReturnDO purchaseReturn = purchaseReturnService.getPurchaseReturn(bizId);
            return purchaseReturn != null ? purchaseReturn.getOrderId() : null;
        }
        return null;
    }

    @Override
    public List<ErpFinancePayableDO> getPayableListByBizTypeAndBizId(Integer bizType, Long bizId) {
        return financePayableMapper.selectListByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    public List<ErpFinancePayableDO> getPayableListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds) {
        return financePayableMapper.selectListByBizTypeAndBizIds(bizType, bizIds);
    }

    @Override
    public PageResult<ErpFinancePayableDO> getFinancePayablePage(ErpFinancePayablePageReqVO pageReqVO) {
        return financePayableMapper.selectPage(pageReqVO);
    }

    // ==================== 审批 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFinancePayableAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpFinancePayableDO biz = validateFinancePayableExists(id);
        // 1.2 只有未提交、审核不通过的状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.FINANCE_PAYABLE, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.FINANCE_PAYABLE);
        financePayableMapper.updateById(new ErpFinancePayableDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelFinancePayableAudit(Long id) {
        // 1.1 校验存在
        ErpFinancePayableDO biz = validateFinancePayableExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」
        updateFinancePayableStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePayableAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpFinancePayableDO biz = validateFinancePayableExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：更新状态
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateFinancePayableStatus(id, auditStatus);
            financePayableMapper.updateById(new ErpFinancePayableDO().setId(id)
                    .setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 「定金」应付单审批通过：此时它才计入订单的定金池，
            //        需要重新分摊订单下的定金，并回写入库单的已付金额
            refreshDepositAllocation(biz);
            return;
        }
        // 1.4 其他结果：仅更新状态
        financePayableMapper.updateById(new ErpFinancePayableDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
        // 1.5 反审批：如果它是「定金」应付单，则从定金池中移除，需要重新分摊
        refreshDepositAllocation(biz);
    }

    /**
     * 刷新订单的定金分摊
     *
     * <p>仅当该应付单是「定金」类型（{@code type = TYPE_2}）且绑定在采购订单上时才需要刷新。
     *
     * @param payable 应付单
     */
    private void refreshDepositAllocation(ErpFinancePayableDO payable) {
        if (!ErpFinanceTypeEnum.TYPE_2.getStatus().equals(payable.getType())
                || !ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus().equals(payable.getBizType())
                || payable.getBizId() == null) {
            return;
        }
        refreshPurchaseInPayablePrice(payable.getBizId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinancePayableStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpFinancePayableDO payable = validateFinancePayableExists(id);
        // 1.2 校验状态
        if (payable.getStatus().equals(status)) {
            throw exception(approve ? FINANCE_PAYABLE_APPROVE_FAIL : FINANCE_PAYABLE_PROCESS_FAIL);
        }
        // 2. 更新状态
        int updateCount = financePayableMapper.updateByIdAndStatus(id, payable.getStatus(),
                new ErpFinancePayableDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? FINANCE_PAYABLE_APPROVE_FAIL : FINANCE_PAYABLE_PROCESS_FAIL);
        }
    }

    // ==================== 系统生成 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createByPurchaseOrder(Long purchaseOrderId) {
        // 1.1 校验采购订单存在
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderService.getPurchaseOrder(purchaseOrderId);
        if (purchaseOrder == null) {
            throw exception(FINANCE_PAYABLE_NOT_EXISTS);
        }
        // 1.2 定金为 0 时，不需要生成应付单
        BigDecimal depositPrice = purchaseOrder.getDepositPrice() == null
                ? BigDecimal.ZERO : purchaseOrder.getDepositPrice();
        if (depositPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        // 1.3 幂等：如果已经存在该订单的「定金」应付单，则不再重复生成
        List<ErpFinancePayableDO> exists = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus(), purchaseOrderId);
        if (CollUtil.isNotEmpty(exists)) {
            return exists.get(0).getId();
        }
        // 1.4 生成应付单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYABLE_NO_PREFIX);
        if (financePayableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_PAYABLE_NO_EXISTS);
        }
        // 2. 插入应付单。类型为「定金」，业务类型为「采购订单」
        //     注意：定金本身就是「已经付过」的钱，
        //     所以它的实际应付金额 = 应付金额（没有被其他单据抵扣）
        ErpFinancePayableDO payable = new ErpFinancePayableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setSupplierId(purchaseOrder.getSupplierId())
                .setBizType(ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus())
                .setBizId(purchaseOrder.getId())
                .setBizNo(purchaseOrder.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_2.getStatus())
                .setPaymentPrice(depositPrice)
                .setActualPrice(depositPrice);
        financePayableMapper.insert(payable);
        return payable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createByPurchaseIn(Long purchaseInId) {
        // 1.1 校验采购入库单存在
        ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(purchaseInId);
        if (purchaseIn == null) {
            throw exception(FINANCE_PAYABLE_NOT_EXISTS);
        }
        // 1.2 生成应付单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYABLE_NO_PREFIX);
        if (financePayableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_PAYABLE_NO_EXISTS);
        }
        // 1.3 幂等：如果已经存在该入库单的应付单，则直接刷新它的金额，不重复生成
        List<ErpFinancePayableDO> exists = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), purchaseInId);
        if (CollUtil.isNotEmpty(exists)) {
            refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
            return exists.get(0).getId();
        }
        // 2. 计算应付金额 = 入库单净额（入库单只记录自己这一批的金额）
        //     实际应付金额 = 应付金额 - 该订单已分摊抵扣的定金
        //     注意：定金抵扣是在「应付单」层面做的，因为一张入库单可以绑定多张应付单
        BigDecimal paymentPrice = calculatePurchaseInPayablePrice(purchaseIn);
        // 3. 插入应付单。类型为「中期款」
        //     注意：实际应付金额稍后由 refreshPurchaseInPayablePrice 统一按 FIFO 分摊计算
        ErpFinancePayableDO payable = new ErpFinancePayableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setSupplierId(purchaseIn.getSupplierId())
                .setBizType(ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus())
                .setBizId(purchaseIn.getId())
                .setBizNo(purchaseIn.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_3.getStatus())
                .setPaymentPrice(paymentPrice)
                .setActualPrice(BigDecimal.ZERO);
        financePayableMapper.insert(payable);
        // 4. 重新分摊订单上的定金，把实际应付金额分配到各张应付单上
        refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
        return payable.getId();
    }

    /**
     * 计算采购入库单对应的应付金额
     *
     * <p>口径：应付金额 = 入库单净额。
     *
     * <p>注意：入库单只记录自己这一批货物的金额，不做定金抵扣。
     * 定金抵扣是在「应付单」层面完成的（因为一张入库单可以绑定多张应付单），
     * 由 {@link #refreshPurchaseInPayablePrice(Long)} 统一按 FIFO 分摊。
     *
     * @param purchaseIn 采购入库单
     * @return 应付金额
     */
    private BigDecimal calculatePurchaseInPayablePrice(ErpPurchaseInDO purchaseIn) {
        return purchaseIn.getTotalPrice() == null ? BigDecimal.ZERO : purchaseIn.getTotalPrice();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPurchaseIn(Long purchaseInId) {
        // 1. 获得该入库单自动生成的应付单
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), purchaseInId);
        if (CollUtil.isEmpty(payables)) {
            return;
        }
        // 2. 已核销的应付单不允许删除（说明已经付过款，需要先反审批付款单）
        payables.forEach(payable -> {
            if (payable.getPaymentId() != null) {
                throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应付单
        financePayableMapper.deleteByIds(convertList(payables, ErpFinancePayableDO::getId));
        // 4. 刷新同订单下其他入库单的定金分摊
        ErpPurchaseInDO purchaseIn = purchaseInService.getPurchaseIn(purchaseInId);
        if (purchaseIn != null && purchaseIn.getOrderId() != null) {
            refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshPurchaseInPayablePrice(Long orderId) {
        if (orderId == null) {
            return;
        }
        // 1. 获得该订单下、已审核通过的入库单，按创建顺序排列（FIFO）
        List<ErpPurchaseInDO> purchaseIns = purchaseInMapper.selectListByOrderIdAndStatus(orderId,
                CommonAuditStatusEnum.APPROVE.getStatus());
        purchaseIns.sort(Comparator.comparing(ErpPurchaseInDO::getId));
        if (CollUtil.isEmpty(purchaseIns)) {
            return;
        }
        // 2. 获得订单的定金池
        //    注意：只有「审核通过」的定金单才计入定金池，未审核通过的定金不算数；
        //         并且一个订单可能有多笔定金，需要全部累加
        BigDecimal remainDepositPrice = calculateOrderDepositPrice(orderId);
        // 3. 按 FIFO 依次分摊定金，并更新各应付单的「实际金额」与「实际金额说明」
        //    注意：定金抵扣是在「应付单」层面做的，因为一张入库单可以绑定多张应付单。
        //         顺序为：入库单（按创建顺序） → 应付单（按创建顺序）
        for (ErpPurchaseInDO purchaseIn : purchaseIns) {
            // 3.1 获得该入库单下的应付单，按创建顺序排列（FIFO）
            List<ErpFinancePayableDO> payables = financePayableMapper.selectListByBizTypeAndBizId(
                    ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), purchaseIn.getId());
            payables.sort(Comparator.comparing(ErpFinancePayableDO::getId));
            for (ErpFinancePayableDO payable : payables) {
                // 3.2 已核销（已付款）的应付单不允许修改金额，跳过它
                //     注意：它仍然会按 FIFO 占用定金（上面的累加已经处理了），
                //     否则会导致后续应付单的定金分摊总额对不上
                BigDecimal totalPrice = payable.getPaymentPrice() == null
                        ? BigDecimal.ZERO : payable.getPaymentPrice();
                BigDecimal actualPrice = payable.getActualPrice() == null
                        ? totalPrice : payable.getActualPrice();
                if (payable.getPaymentId() != null) {
                    // 已核销的应付单，其实际金额已被锁定，不再重新分摊定金。
                    // 但它仍然会占用 FIFO 顺序上的定金额度：
                    // 之前分摊给它的定金 = 应付金额 - 实际金额
                    remainDepositPrice = remainDepositPrice.subtract(
                            totalPrice.subtract(actualPrice).max(BigDecimal.ZERO));
                    continue;
                }
                // 3.3 计算该应付单的「应付金额 / 实际金额 / 已抵扣定金」
                ErpFinanceDepositUtil.AllocateResult result = ErpFinanceDepositUtil.allocate(
                        totalPrice, remainDepositPrice);
                remainDepositPrice = remainDepositPrice.subtract(result.depositPrice());
                // 3.4 更新实际金额，并把「定金抵扣说明」写入 actual_price_remark
                //     注意：用户自己填的备注（remark）不受影响
                //     注意：这里必须用 update + set 显式赋值，
                //          因为 updateById 会忽略 null 字段，
                //          导致「不再有定金抵扣」时残留上一次的说明
                String actualPriceRemark = ErpFinanceDepositUtil.buildDepositRemark(
                        PAYABLE_DEPOSIT_REMARK_I18N_KEY, PAYABLE_DEPOSIT_REMARK_DEFAULT,
                        result.totalPrice(), result.actualPrice());
                financePayableMapper.update(null, new LambdaUpdateWrapper<ErpFinancePayableDO>()
                        .eq(ErpFinancePayableDO::getId, payable.getId())
                        .set(ErpFinancePayableDO::getActualPrice, result.actualPrice())
                        .set(ErpFinancePayableDO::getActualPriceRemark, actualPriceRemark));
            }
        }
        // 4. 回写入库单的「已付金额」
        //    口径：已付金额 = Σ（该入库单下已核销应付单的「本次付款」）。
        //         注意：本次付款是应付单的整单金额，定金抵扣的部分也在里面，
        //         所以入库单不会因为定金抵扣而显示已付 0 元。
        //         未付金额 = 入库单总额 - 已付金额，同样基于这个口径。
        for (ErpPurchaseInDO purchaseIn : purchaseIns) {
            refreshPurchaseInPaymentPrice(purchaseIn);
        }
    }

    /**
     * 计算订单的定金池
     *
     * <p>口径：订单下所有「定金」应付单的 {@code actualPrice} 之和。
     *
     * <p>注意：
     * <ul>
     *     <li>只有审核通过的定金单才计入，未审核通过的定金不算数；</li>
     *     <li>一个订单可能存在多笔定金，需要全部累加。</li>
     * </ul>
     *
     * @param orderId 采购订单编号
     * @return 定金池金额
     */
    private BigDecimal calculateOrderDepositPrice(Long orderId) {
        BigDecimal depositPrice = BigDecimal.ZERO;
        for (ErpFinancePayableDO payable : financePayableMapper.selectListByOrderDeposit(orderId)) {
            depositPrice = depositPrice.add(
                    payable.getActualPrice() == null ? BigDecimal.ZERO : payable.getActualPrice());
        }
        return depositPrice;
    }

    /**
     * 回写采购入库单的「已付金额」
     *
     * <p>口径：已付金额 = Σ（该入库单下已核销应付单的「本次付款」{@code paymentPrice}）。
     *
     * <p>注意：出入库单的已付金额是按应付单的「本次付款」计算的，
     * 而不是「实际应付金额」（{@code actualPrice}）。
     * 因为「本次付款」是应付单的整单金额，包含了被订单定金抵扣的部分，
     * 所以入库单不会因为定金抵扣而显示已付 0 元。
     * 未付金额 = 入库单总额 - 已付金额，同样基于这个口径。
     *
     * @param purchaseIn 采购入库单
     */
    private void refreshPurchaseInPaymentPrice(ErpPurchaseInDO purchaseIn) {
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), purchaseIn.getId());
        BigDecimal paymentPrice = BigDecimal.ZERO;
        for (ErpFinancePayableDO payable : payables) {
            // 只统计已核销的应付单（付款单已审批通过）
            if (!CommonWhetherEnum.WHETHER_1.getStatus().equals(payable.getIsVerification())) {
                continue;
            }
            paymentPrice = paymentPrice.add(
                    payable.getPaymentPrice() == null ? BigDecimal.ZERO : payable.getPaymentPrice());
        }
        purchaseInMapper.updateById(new ErpPurchaseInDO().setId(purchaseIn.getId())
                .setPaymentPrice(paymentPrice)
                .setUnPaymentPrice(purchaseIn.getTotalPrice() == null
                        ? paymentPrice.negate() : purchaseIn.getTotalPrice().subtract(paymentPrice)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPurchaseOrder(Long purchaseOrderId) {
        // 1. 获得该订单自动生成的「定金」应付单
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus(), purchaseOrderId);
        if (CollUtil.isEmpty(payables)) {
            return;
        }
        // 2. 已核销的应付单不允许删除（说明定金已经付过款）
        payables.forEach(payable -> {
            if (payable.getPaymentId() != null) {
                throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应付单
        financePayableMapper.deleteByIds(convertList(payables, ErpFinancePayableDO::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createByPurchaseReturn(Long purchaseReturnId) {
        // 1.1 校验采购退货单存在
        ErpPurchaseReturnDO purchaseReturn = purchaseReturnService.getPurchaseReturn(purchaseReturnId);
        if (purchaseReturn == null) {
            throw exception(FINANCE_PAYABLE_NOT_EXISTS);
        }
        // 1.2 生成应付单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_PAYABLE_NO_PREFIX);
        if (financePayableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_PAYABLE_NO_EXISTS);
        }
        // 2. 插入应付单。类型为「退款」，金额为负数（退款）
        BigDecimal paymentPrice = purchaseReturn.getTotalPrice().negate();
        ErpFinancePayableDO payable = new ErpFinancePayableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setSupplierId(purchaseReturn.getSupplierId())
                .setBizType(ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus())
                .setBizId(purchaseReturn.getId())
                .setBizNo(purchaseReturn.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_4.getStatus())
                .setPaymentPrice(paymentPrice)
                // 实际应付金额 = 应付金额（退货单没有订单定金抵扣）
                .setActualPrice(paymentPrice);
        financePayableMapper.insert(payable);
        return payable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPurchaseReturn(Long purchaseReturnId) {
        // 1. 获得该退货单自动生成的应付单
        List<ErpFinancePayableDO> payables = financePayableMapper.selectListByBizTypeAndBizId(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus(), purchaseReturnId);
        if (CollUtil.isEmpty(payables)) {
            return;
        }
        // 2. 已核销的应付单不允许删除（说明已经付过款，需要先反审批付款单）
        payables.forEach(payable -> {
            if (payable.getPaymentId() != null) {
                throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应付单
        financePayableMapper.deleteByIds(convertList(payables, ErpFinancePayableDO::getId));
    }

    @Override
    public BigDecimal getVerifiedCashPaid(Integer bizType, Long bizId) {
        return financePayableMapper.selectActualPriceSumByBizTypeAndBizId(bizType, bizId);
    }

    // ==================== 绑定 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindBiz(Long id, Integer bizType, Long bizId, Long supplierId) {
        // 1.1 校验存在
        ErpFinancePayableDO payable = validateFinancePayableExists(id);
        // 1.2 只有已审核通过的应付单才允许绑定
        if (!CommonAuditStatusEnum.APPROVE.getStatus().equals(payable.getStatus())) {
            throw exception(FINANCE_PAYABLE_NOT_APPROVE);
        }
        // 1.3 已核销（已挂付款单）的应付单不允许再改绑
        if (payable.getPaymentId() != null) {
            throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
        }
        // 1.4 校验业务单据的供应商与应付单的供应商相同
        Long bizSupplierId = getBizSupplierId(bizType, bizId);
        if (bizSupplierId != null && !bizSupplierId.equals(payable.getSupplierId())) {
            throw exception(FINANCE_PAYABLE_SUPPLIER_DIFFERENT);
        }
        // 1.5 校验供应商
        if (supplierId != null) {
            supplierService.validateSupplier(supplierId);
        }

        // 2. 更新绑定关系
        ErpFinancePayableDO updateObj = new ErpFinancePayableDO()
                .setId(id)
                .setBizType(bizType)
                .setBizId(bizId)
                .setBizNo(getBizNo(bizType, bizId));
        financePayableMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindBiz(Long id) {
        // 1.1 校验存在
        ErpFinancePayableDO payable = validateFinancePayableExists(id);
        // 1.2 已核销的应付单不允许解绑
        if (payable.getPaymentId() != null) {
            throw exception(FINANCE_PAYABLE_PROCESS_FAIL);
        }
        // 2. 清空绑定关系
        financePayableMapper.unbindBiz(id);
    }

    @Override
    public List<ErpFinancePayableDO> getUnBindPayableList(Long supplierId, String no, List<Long> excludeIds) {
        return financePayableMapper.selectListBySupplierIdAndUnBind(supplierId, no,
                excludeIds != null ? excludeIds : List.of());
    }

    @Override
    public List<ErpFinancePayableDO> getVerificationPayableList(Long supplierId, String no, Long paymentId) {
        return financePayableMapper.selectListBySupplierIdAndUnVerification(supplierId, no, paymentId);
    }

    // ==================== 私有方法 ====================

    /**
     * 校验本次付款金额不为负数
     *
     * @param paymentPrice 本次付款（应付金额）
     */
    private void validatePaymentPrice(BigDecimal paymentPrice) {
        if (paymentPrice == null) {
            return;
        }
        if (paymentPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw exception(FINANCE_PAYABLE_PAYMENT_PRICE_EXCEED, paymentPrice, BigDecimal.ZERO);
        }
    }

    /**
     * 获得业务单据的供应商编号
     *
     * <p>注意：付款侧的业务单据都是采购类的（采购订单 / 采购入库 / 采购退货），
     * 往来单位统一为供应商。
     */
    private Long getBizSupplierId(Integer bizType, Long bizId) {
        if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus())) {
            return purchaseInService.validatePurchaseIn(bizId).getSupplierId();
        } else if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus())) {
            return purchaseReturnService.validatePurchaseReturn(bizId).getSupplierId();
        } else if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus())) {
            return purchaseOrderService.validatePurchaseOrder(bizId).getSupplierId();
        }
        throw exception(FINANCE_PAYABLE_BIZ_TYPE_INVALID, bizType);
    }

    /**
     * 获得业务单据的单号
     */
    private String getBizNo(Integer bizType, Long bizId) {
        if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus())) {
            return purchaseInService.validatePurchaseIn(bizId).getNo();
        } else if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus())) {
            return purchaseReturnService.validatePurchaseReturn(bizId).getNo();
        } else if (Objects.equals(bizType, ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus())) {
            return purchaseOrderService.validatePurchaseOrder(bizId).getNo();
        }
        throw exception(FINANCE_PAYABLE_BIZ_TYPE_INVALID, bizType);
    }

    private ErpFinancePayableDO validateFinancePayableExists(Long id) {
        ErpFinancePayableDO financePayable = financePayableMapper.selectById(id);
        if (financePayable == null) {
            throw exception(FINANCE_PAYABLE_NOT_EXISTS);
        }
        return financePayable;
    }

}
