package com.lz.module.erp.service.finance;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableDetailInfoRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import com.lz.module.erp.dal.mysql.finance.ErpFinanceReceivableMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceSourceTypeEnum;
import com.lz.module.erp.enums.finance.ErpFinanceTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
import com.lz.module.erp.service.sale.ErpSaleOrderService;
import com.lz.module.erp.service.sale.ErpSaleOutService;
import com.lz.module.erp.service.sale.ErpSaleReturnService;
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
 * 应收单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpFinanceReceivableServiceImpl implements ErpFinanceReceivableService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    /**
     * 「定金抵扣说明」的国际化键名
     */
    private static final String RECEIVABLE_DEPOSIT_REMARK_I18N_KEY =
            "erp.financeReceivable.back.depositRemark";
    /**
     * 「定金抵扣说明」的默认文案（翻译缺失时的兜底），使用 {} 占位符
     */
    private static final String RECEIVABLE_DEPOSIT_REMARK_DEFAULT =
            "应收总额 {} 元，已抵扣订单定金 {} 元，实际应收 {} 元";

    @Resource
    private ErpFinanceReceivableMapper financeReceivableMapper;
    @Resource
    private ErpSaleOutMapper saleOutMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    @Lazy // 延迟加载，避免循环依赖（销售订单审核通过时会生成应收单）
    private ErpSaleOrderService saleOrderService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖（销售出库依赖销售订单，销售订单依赖应收单）
    private ErpSaleOutService saleOutService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpSaleReturnService saleReturnService;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpFinanceReceiptService financeReceiptService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFinanceReceivable(ErpFinanceReceivableSaveReqVO createReqVO) {
        // 1.1 生成应收单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIVABLE_NO_PREFIX);
        if (financeReceivableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_RECEIVABLE_NO_EXISTS);
        }
        // 1.2 业务单号由后端根据业务单据推导，避免前端传错
        if (createReqVO.getBizType() != null && createReqVO.getBizId() != null) {
            createReqVO.setBizNo(getBizNo(createReqVO.getBizType(), createReqVO.getBizId()));
        }
        // 1.4 校验本次收款金额不为负数
        validateReceiptPrice(createReqVO.getReceiptPrice());

        //如果是退款，默认为负数
        if (createReqVO.getType().equals(ErpFinanceTypeEnum.TYPE_4.getStatus())) {
            createReqVO.setReceiptPrice(createReqVO.getReceiptPrice().negate());
        }

        // 2.1 插入应收单。来源为「手动添加」，状态为「未提交」，需走 BPM 审批
        //     注意：是否核销由后端强制置为「否」，只有收款单审批通过后才会核销
        ErpFinanceReceivableDO receivable = BeanUtils.toBean(createReqVO, ErpFinanceReceivableDO.class, in -> in
                .setNo(no)
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_1.getStatus())
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus()));
        // 2.2 手动创建的应收单没有订单定金抵扣，实际应收金额 = 应收金额
        BigDecimal receiptPrice = receivable.getReceiptPrice() == null
                ? BigDecimal.ZERO : receivable.getReceiptPrice();
        receivable.setActualPrice(receiptPrice);
        financeReceivableMapper.insert(receivable);
        return receivable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceivable(ErpFinanceReceivableSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpFinanceReceivableDO receivable = validateFinanceReceivableExists(updateReqVO.getId());
        // 1.2 已审核的应收单不允许修改
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(receivable.getStatus())) {
            throw exception(FINANCE_RECEIVABLE_UPDATE_FAIL_APPROVE, receivable.getNo());
        }
        // 1.3 业务单号由后端根据业务单据推导
        if (updateReqVO.getBizType() != null && updateReqVO.getBizId() != null) {
            updateReqVO.setBizNo(getBizNo(updateReqVO.getBizType(), updateReqVO.getBizId()));
        }
        // 1.5 校验本次收款金额不为负数
        validateReceiptPrice(updateReqVO.getReceiptPrice());

        //如果为退款，默认为负数
        if (updateReqVO.getType().equals(ErpFinanceTypeEnum.TYPE_4.getStatus())) {
            updateReqVO.setReceiptPrice(updateReqVO.getReceiptPrice().negate());
        }
        // 2.1 更新应收单（单号、来源、审批状态等由系统维护，不允许前端覆盖）
        ErpFinanceReceivableDO updateObj = BeanUtils.toBean(updateReqVO, ErpFinanceReceivableDO.class);
        updateObj.setNo(null).setStatus(null).setProcessInstanceId(null).setProcessInstanceRecords(null)
                .setReceiptId(null).setIsBind(null).setIsVerification(null).setSourceType(null);
        // 2.2 实际金额由系统维护：手动修改的应收单没有订单定金抵扣，实际金额 = 应收金额
        BigDecimal receiptPrice = updateObj.getReceiptPrice() == null
                ? BigDecimal.ZERO : updateObj.getReceiptPrice();
        updateObj.setActualPrice(receiptPrice);
        financeReceivableMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = ERP_FINANCE_RECEIVABLE_TYPE, subType = ERP_FINANCE_RECEIVABLE_DELETE_SUB_TYPE,
            bizNo = "{{#id}}", success = ERP_FINANCE_RECEIVABLE_DELETE_SUCCESS)
    public void deleteFinanceReceivable(Long id) {
        // 1.1 校验存在
        ErpFinanceReceivableDO receivable = validateFinanceReceivableExists(id);
        // 1.2 已审核的应收单不允许删除
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(receivable.getStatus())) {
            throw exception(FINANCE_RECEIVABLE_DELETE_FAIL_APPROVE, receivable.getNo());
        }
        // 2. 删除
        financeReceivableMapper.deleteById(id);
        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("receivableNo", receivable.getNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = ERP_FINANCE_RECEIVABLE_TYPE, subType = ERP_FINANCE_RECEIVABLE_DELETE_SUB_TYPE,
            bizNo = "{{#bizId}}", success = ERP_FINANCE_RECEIVABLE_DELETE_LIST_SUCCESS)
    public void deleteFinanceReceivableListByIds(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectByIds(ids);
        if (CollUtil.isEmpty(receivables)) {
            return;
        }
        receivables.forEach(receivable -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(receivable.getStatus())) {
                throw exception(FINANCE_RECEIVABLE_DELETE_FAIL_APPROVE, receivable.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        receivables.forEach(receivable -> {
            // 2.1 删除应收单
            financeReceivableMapper.deleteById(receivable.getId());
        });
        // 2.2 记录操作日志上下文
        LogRecordContext.putVariable("bizId", receivables.get(0).getId());
        LogRecordContext.putVariable("receivableNos",
                receivables.stream().map(ErpFinanceReceivableDO::getNo).collect(Collectors.joining("、")));
    }

    @Override
    public ErpFinanceReceivableDO getFinanceReceivable(Long id) {
        return financeReceivableMapper.selectById(id);
    }

    @Override
    public ErpFinanceReceivableDetailInfoRespVO getFinanceReceivableDetailInfo(Long id) {
        ErpFinanceReceivableDetailInfoRespVO detailInfo = new ErpFinanceReceivableDetailInfoRespVO();
        ErpFinanceReceivableDO receivable = financeReceivableMapper.selectById(id);
        if (receivable == null) {
            return detailInfo;
        }
        // 1. 应收单本身，补充客户名称、收款单号
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                convertSet(Collections.singletonList(receivable), ErpFinanceReceivableDO::getCustomerId));
        Map<Long, String> receiptNoMap = financeReceiptService.getFinanceReceiptNoMap(
                convertSet(Collections.singletonList(receivable), ErpFinanceReceivableDO::getReceiptId));
        detailInfo.setReceivable(BeanUtils.toBean(receivable, ErpFinanceReceivableRespVO.class, vo -> {
            MapUtils.findAndThen(customerMap, vo.getCustomerId(), customer -> vo.setCustomerName(customer.getName()));
            vo.setReceiptNo(receiptNoMap.get(vo.getReceiptId()));
        }));
        // 2. 根据业务类型推导所属销售订单编号，无论订单是否审批通过都返回；无销售订单查询权限时不加载
        if (!securityFrameworkService.hasPermission(ErpPermissionConstants.SALE_ORDER_QUERY)) {
            return detailInfo;
        }
        Long orderId = getSaleOrderIdByBiz(receivable.getBizType(), receivable.getBizId());
        if (orderId != null) {
            detailInfo.setOrder(saleOrderService.getSaleOrderInfo(orderId));
        }
        return detailInfo;
    }

    /**
     * 根据应收单的业务类型与业务编号，推导所属销售订单编号
     *
     * <p>业务类型：1 销售订单、2 销售出库、3 销售退货。
     */
    private Long getSaleOrderIdByBiz(Integer bizType, Long bizId) {
        if (bizId == null || bizType == null) {
            return null;
        }
        if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus().equals(bizType)) {
            return bizId;
        }
        if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus().equals(bizType)) {
            ErpSaleOutDO saleOut = saleOutService.getSaleOut(bizId);
            return saleOut != null ? saleOut.getOrderId() : null;
        }
        if (ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus().equals(bizType)) {
            ErpSaleReturnDO saleReturn = saleReturnService.getSaleReturn(bizId);
            return saleReturn != null ? saleReturn.getOrderId() : null;
        }
        return null;
    }

    @Override
    public List<ErpFinanceReceivableDO> getReceivableListByBizTypeAndBizId(Integer bizType, Long bizId) {
        return financeReceivableMapper.selectListByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    public List<ErpFinanceReceivableDO> getReceivableListByBizTypeAndBizIds(Integer bizType, Collection<Long> bizIds) {
        return financeReceivableMapper.selectListByBizTypeAndBizIds(bizType, bizIds);
    }

    @Override
    public PageResult<ErpFinanceReceivableDO> getFinanceReceivablePage(ErpFinanceReceivablePageReqVO pageReqVO) {
        return financeReceivableMapper.selectPage(pageReqVO);
    }

    // ==================== 审批 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitFinanceReceivableAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpFinanceReceivableDO biz = validateFinanceReceivableExists(id);
        // 1.2 只有未提交、审核不通过的状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.FINANCE_RECEIVABLE, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.FINANCE_RECEIVABLE);
        financeReceivableMapper.updateById(new ErpFinanceReceivableDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelFinanceReceivableAudit(Long id) {
        // 1.1 校验存在
        ErpFinanceReceivableDO biz = validateFinanceReceivableExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」
        updateFinanceReceivableStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceivableAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpFinanceReceivableDO biz = validateFinanceReceivableExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：更新状态
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateFinanceReceivableStatus(id, auditStatus);
            financeReceivableMapper.updateById(new ErpFinanceReceivableDO().setId(id)
                    .setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 「定金」应收单审批通过：此时它才计入订单的定金池，
            //        需要重新分摊订单下的定金，并回写出库单的已收金额
            refreshDepositAllocation(biz);
            return;
        }
        // 1.4 其他结果：仅更新状态
        financeReceivableMapper.updateById(new ErpFinanceReceivableDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
        // 1.5 反审批：如果它是「定金」应收单，则从定金池中移除，需要重新分摊
        refreshDepositAllocation(biz);
    }

    /**
     * 刷新订单的定金分摊
     *
     * <p>仅当该应收单是「定金」类型（{@code type = TYPE_2}）且绑定在销售订单上时才需要刷新。
     *
     * @param receivable 应收单
     */
    private void refreshDepositAllocation(ErpFinanceReceivableDO receivable) {
        if (!ErpFinanceTypeEnum.TYPE_2.getStatus().equals(receivable.getType())
                || !ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus().equals(receivable.getBizType())
                || receivable.getBizId() == null) {
            return;
        }
        refreshSaleOutReceivablePrice(receivable.getBizId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFinanceReceivableStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpFinanceReceivableDO receivable = validateFinanceReceivableExists(id);
        // 1.2 校验状态
        if (receivable.getStatus().equals(status)) {
            throw exception(approve ? FINANCE_RECEIVABLE_APPROVE_FAIL : FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
        // 2. 更新状态
        int updateCount = financeReceivableMapper.updateByIdAndStatus(id, receivable.getStatus(),
                new ErpFinanceReceivableDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? FINANCE_RECEIVABLE_APPROVE_FAIL : FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
    }

    // ==================== 系统生成 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBySaleOrder(Long saleOrderId) {
        // 1.1 校验销售订单存在
        ErpSaleOrderDO saleOrder = saleOrderService.getSaleOrder(saleOrderId);
        if (saleOrder == null) {
            throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
        }
        // 1.2 定金为 0 时，不需要生成应收单
        BigDecimal depositPrice = saleOrder.getDepositPrice() == null
                ? BigDecimal.ZERO : saleOrder.getDepositPrice();
        if (depositPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        // 1.3 幂等：如果已经存在该订单的「定金」应收单，则不再重复生成
        List<ErpFinanceReceivableDO> exists = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus(), saleOrderId);
        if (CollUtil.isNotEmpty(exists)) {
            return exists.get(0).getId();
        }
        // 1.4 生成应收单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIVABLE_NO_PREFIX);
        if (financeReceivableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_RECEIVABLE_NO_EXISTS);
        }
        // 2. 插入应收单。类型为「定金」，业务类型为「销售订单」
        //     注意：这是「订单层面」的预收款债权，它不挂在任何一张出库单上。
        //     后续出库单生成的应收单会按出库顺序（FIFO）自动抵扣它，
        //     避免客户被重复计款（订单总额 = 定金 + Σ出库应收）
        ErpFinanceReceivableDO receivable = new ErpFinanceReceivableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setCustomerId(saleOrder.getCustomerId())
                .setBizType(ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus())
                .setBizId(saleOrder.getId())
                .setBizNo(saleOrder.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_2.getStatus())
                .setReceiptPrice(depositPrice)
                // 定金本身就是「已经收过」的钱，
                // 所以它的实际应收金额 = 应收金额（没有被其他单据抵扣）
                .setActualPrice(depositPrice);
        financeReceivableMapper.insert(receivable);
        return receivable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBySaleOut(Long saleOutId) {
        // 1.1 校验销售出库单存在
        ErpSaleOutDO saleOut = saleOutService.getSaleOut(saleOutId);
        if (saleOut == null) {
            throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
        }
        // 1.2 生成应收单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIVABLE_NO_PREFIX);
        if (financeReceivableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_RECEIVABLE_NO_EXISTS);
        }
        // 1.3 幂等：如果已经存在该出库单的应收单，则直接刷新它的金额，不重复生成
        List<ErpFinanceReceivableDO> exists = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), saleOutId);
        if (CollUtil.isNotEmpty(exists)) {
            refreshSaleOutReceivablePrice(saleOut.getOrderId());
            return exists.get(0).getId();
        }
        // 2. 插入应收单。类型为「中期款」
        //     注意：应收金额 = 出库单净额（出库单只记录自己这一批的金额）；
        //     实际应收金额 = 应收金额 - 该订单已分摊抵扣的定金
        ErpFinanceReceivableDO receivable = new ErpFinanceReceivableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setCustomerId(saleOut.getCustomerId())
                .setBizType(ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus())
                .setBizId(saleOut.getId())
                .setBizNo(saleOut.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_3.getStatus())
                .setReceiptPrice(saleOut.getTotalPrice() == null ? BigDecimal.ZERO : saleOut.getTotalPrice())
                // 实际应收金额，稍后由 refreshSaleOutReceivablePrice 统一按 FIFO 分摊计算
                .setActualPrice(BigDecimal.ZERO);
        financeReceivableMapper.insert(receivable);
        // 3. 重新分摊订单上的定金，把实际应收金额分配到各张应收单上
        refreshSaleOutReceivablePrice(saleOut.getOrderId());
        return receivable.getId();
    }

    /**
     * 计算销售出库单对应的应收金额
     *
     * <p>口径：应收金额 = 出库单净额。
     *
     * <p>注意：出库单只记录自己这一批货物的金额，不做定金抵扣。
     * 定金抵扣是在「应收单」层面完成的（因为一张出库单可以绑定多张应收单），
     * 由 {@link #refreshSaleOutReceivablePrice(Long)} 统一按 FIFO 分摊。
     *
     * @param saleOut 销售出库单
     * @return 应收金额
     */
    private BigDecimal calculateSaleOutReceivablePrice(ErpSaleOutDO saleOut) {
        return saleOut.getTotalPrice() == null ? BigDecimal.ZERO : saleOut.getTotalPrice();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBySaleOut(Long saleOutId) {
        // 1. 获得该出库单自动生成的应收单
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), saleOutId);
        if (CollUtil.isEmpty(receivables)) {
            return;
        }
        // 2. 已核销的应收单不允许删除（说明已经收过款，需要先反审批收款单）
        receivables.forEach(receivable -> {
            if (receivable.getReceiptId() != null) {
                throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应收单
        financeReceivableMapper.deleteByIds(convertList(receivables, ErpFinanceReceivableDO::getId));
        // 4. 刷新同订单下其他出库单的定金分摊
        ErpSaleOutDO saleOut = saleOutService.getSaleOut(saleOutId);
        if (saleOut != null && saleOut.getOrderId() != null) {
            refreshSaleOutReceivablePrice(saleOut.getOrderId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshSaleOutReceivablePrice(Long orderId) {
        if (orderId == null) {
            return;
        }
        // 1. 获得该订单下、已审核通过的出库单，按创建顺序排列（FIFO）
        List<ErpSaleOutDO> saleOuts = saleOutMapper.selectListByOrderIdAndStatus(orderId,
                CommonAuditStatusEnum.APPROVE.getStatus());
        saleOuts.sort(Comparator.comparing(ErpSaleOutDO::getId));
        if (CollUtil.isEmpty(saleOuts)) {
            return;
        }
        // 2. 获得订单的定金池
        //    注意：只有「审核通过」的定金单才计入定金池，未审核通过的定金不算数；
        //         并且一个订单可能有多笔定金，需要全部累加
        BigDecimal remainDepositPrice = calculateOrderDepositPrice(orderId);
        // 3. 按 FIFO 依次分摊定金，并更新各应收单的「实际金额」与「实际金额说明」
        //    注意：定金抵扣是在「应收单」层面做的，因为一张出库单可以绑定多张应收单。
        //         顺序为：出库单（按创建顺序） → 应收单（按创建顺序）
        for (ErpSaleOutDO saleOut : saleOuts) {
            // 3.1 获得该出库单下的应收单，按创建顺序排列（FIFO）
            List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByBizTypeAndBizId(
                    ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), saleOut.getId());
            receivables.sort(Comparator.comparing(ErpFinanceReceivableDO::getId));
            for (ErpFinanceReceivableDO receivable : receivables) {
                // 3.2 已核销（已收款）的应收单不允许修改金额，跳过它
                //     注意：它仍然会按 FIFO 占用定金（上面的累加已经处理了），
                //     否则会导致后续应收单的定金分摊总额对不上
                BigDecimal totalPrice = receivable.getReceiptPrice() == null
                        ? BigDecimal.ZERO : receivable.getReceiptPrice();
                BigDecimal actualPrice = receivable.getActualPrice() == null
                        ? totalPrice : receivable.getActualPrice();
                if (receivable.getReceiptId() != null) {
                    // 已核销的应收单，其实际金额已被锁定，不再重新分摊定金。
                    // 但它仍然会占用 FIFO 顺序上的定金额度：
                    // 之前分摊给它的定金 = 应收金额 - 实际金额
                    remainDepositPrice = remainDepositPrice.subtract(
                            totalPrice.subtract(actualPrice).max(BigDecimal.ZERO));
                    continue;
                }
                // 3.3 计算该应收单的「应收金额 / 实际金额 / 已抵扣定金」
                ErpFinanceDepositUtil.AllocateResult result = ErpFinanceDepositUtil.allocate(
                        totalPrice, remainDepositPrice);
                remainDepositPrice = remainDepositPrice.subtract(result.depositPrice());
                // 3.4 更新实际金额，并把「定金抵扣说明」写入 actual_price_remark
                //     注意：用户自己填的备注（remark）不受影响
                //     注意：这里必须用 update + set 显式赋值，
                //          因为 updateById 会忽略 null 字段，
                //          导致「不再有定金抵扣」时残留上一次的说明
                String actualPriceRemark = ErpFinanceDepositUtil.buildDepositRemark(
                        RECEIVABLE_DEPOSIT_REMARK_I18N_KEY, RECEIVABLE_DEPOSIT_REMARK_DEFAULT,
                        result.totalPrice(), result.actualPrice());
                financeReceivableMapper.update(null, new LambdaUpdateWrapper<ErpFinanceReceivableDO>()
                        .eq(ErpFinanceReceivableDO::getId, receivable.getId())
                        .set(ErpFinanceReceivableDO::getActualPrice, result.actualPrice())
                        .set(ErpFinanceReceivableDO::getActualPriceRemark, actualPriceRemark));
            }
        }
        // 4. 回写出库单的「已收金额」
        //    口径：已收金额 = Σ（该出库单下已核销应收单的「本次收款」）。
        //         注意：本次收款是应收单的整单金额，定金抵扣的部分也在里面，
        //         所以出库单不会因为定金抵扣而显示已收 0 元。
        //         未收金额 = 出库单总额 - 已收金额，同样基于这个口径。
        for (ErpSaleOutDO saleOut : saleOuts) {
            refreshSaleOutReceiptPrice(saleOut);
        }
    }


    /**
     * 计算订单的定金池
     *
     * <p>口径：订单下所有「定金」应收单的 {@code actualPrice} 之和。
     *
     * <p>注意：
     * <ul>
     *     <li>只有审核通过的定金单才计入，未审核通过的定金不算数；</li>
     *     <li>一个订单可能存在多笔定金，需要全部累加。</li>
     * </ul>
     *
     * @param orderId 销售订单编号
     * @return 定金池金额
     */
    private BigDecimal calculateOrderDepositPrice(Long orderId) {
        BigDecimal depositPrice = BigDecimal.ZERO;
        for (ErpFinanceReceivableDO receivable : financeReceivableMapper.selectListByOrderDeposit(orderId)) {
            depositPrice = depositPrice.add(
                    receivable.getActualPrice() == null ? BigDecimal.ZERO : receivable.getActualPrice());
        }
        return depositPrice;
    }

    /**
     * 回写销售出库单的「已收金额」
     *
     * <p>口径：已收金额 = Σ（该出库单下已核销应收单的「本次收款」{@code receiptPrice}）。
     *
     * <p>注意：出入库单的已收金额是按应收单的「本次收款」计算的，
     * 而不是「实际应收金额」（{@code actualPrice}）。
     * 因为「本次收款」是应收单的整单金额，包含了被订单定金抵扣的部分，
     * 所以出库单不会因为定金抵扣而显示已收 0 元。
     * 未收金额 = 出库单总额 - 已收金额，同样基于这个口径。
     *
     * @param saleOut 销售出库单
     */
    private void refreshSaleOutReceiptPrice(ErpSaleOutDO saleOut) {
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), saleOut.getId());
        BigDecimal receiptPrice = BigDecimal.ZERO;
        for (ErpFinanceReceivableDO receivable : receivables) {
            // 只统计已核销的应收单（收款单已审批通过）
            if (!CommonWhetherEnum.WHETHER_1.getStatus().equals(receivable.getIsVerification())) {
                continue;
            }
            receiptPrice = receiptPrice.add(
                    receivable.getReceiptPrice() == null ? BigDecimal.ZERO : receivable.getReceiptPrice());
        }
        saleOutMapper.updateById(new ErpSaleOutDO().setId(saleOut.getId())
                .setReceiptPrice(receiptPrice)
                .setUnReceiptPrice(saleOut.getTotalPrice() == null
                        ? receiptPrice.negate() : saleOut.getTotalPrice().subtract(receiptPrice)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBySaleOrder(Long saleOrderId) {
        // 1. 获得该订单自动生成的「定金」应收单
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus(), saleOrderId);
        if (CollUtil.isEmpty(receivables)) {
            return;
        }
        // 2. 已核销的应收单不允许删除（说明定金已经收过款）
        receivables.forEach(receivable -> {
            if (receivable.getReceiptId() != null) {
                throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应收单
        financeReceivableMapper.deleteByIds(convertList(receivables, ErpFinanceReceivableDO::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBySaleReturn(Long saleReturnId) {
        // 1.1 校验销售退货单存在
        ErpSaleReturnDO saleReturn = saleReturnService.getSaleReturn(saleReturnId);
        if (saleReturn == null) {
            throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
        }
        // 1.2 生成应收单号
        String no = noRedisDAO.generate(ErpNoRedisDAO.FINANCE_RECEIVABLE_NO_PREFIX);
        if (financeReceivableMapper.selectByNo(no) != null) {
            throw exception(FINANCE_RECEIVABLE_NO_EXISTS);
        }
        // 2. 插入应收单。类型为「退款」，金额为负数（退款）
        BigDecimal receiptPrice = saleReturn.getTotalPrice().negate();
        ErpFinanceReceivableDO receivable = new ErpFinanceReceivableDO()
                .setNo(no)
                .setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setIsBind(CommonWhetherEnum.WHETHER_0.getStatus())
                .setIsVerification(CommonWhetherEnum.WHETHER_0.getStatus())
                .setCustomerId(saleReturn.getCustomerId())
                .setBizType(ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus())
                .setBizId(saleReturn.getId())
                .setBizNo(saleReturn.getNo())
                .setSourceType(ErpFinanceSourceTypeEnum.SOURCE_TYPE_0.getStatus())
                .setType(ErpFinanceTypeEnum.TYPE_4.getStatus())
                .setReceiptPrice(receiptPrice)
                // 退货退款不涉及订单定金抵扣，实际金额 = 应收金额
                .setActualPrice(receiptPrice);
        financeReceivableMapper.insert(receivable);
        return receivable.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBySaleReturn(Long saleReturnId) {
        // 1. 获得该退货单自动生成的应收单
        List<ErpFinanceReceivableDO> receivables = financeReceivableMapper.selectListByBizTypeAndBizId(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus(), saleReturnId);
        if (CollUtil.isEmpty(receivables)) {
            return;
        }
        // 2. 已核销的应收单不允许删除（说明已经收过款，需要先反审批收款单）
        receivables.forEach(receivable -> {
            if (receivable.getReceiptId() != null) {
                throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
            }
        });
        // 3. 删除应收单
        financeReceivableMapper.deleteByIds(convertList(receivables, ErpFinanceReceivableDO::getId));
    }

    @Override
    public BigDecimal getVerifiedCashReceived(Integer bizType, Long bizId) {
        return financeReceivableMapper.selectActualPriceSumByBizTypeAndBizId(bizType, bizId);
    }

    // ==================== 绑定 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindBiz(Long id, Integer bizType, Long bizId, Long customerId) {
        // 1.1 校验存在
        ErpFinanceReceivableDO receivable = validateFinanceReceivableExists(id);
        // 1.2 只有已审核通过的应收单才允许绑定
        if (!CommonAuditStatusEnum.APPROVE.getStatus().equals(receivable.getStatus())) {
            throw exception(FINANCE_RECEIVABLE_NOT_APPROVE);
        }
        // 1.3 已核销（已挂收款单）的应收单不允许再改绑
        if (receivable.getReceiptId() != null) {
            throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
        // 1.4 校验业务单据的客户与应收单的客户相同
        Long bizCustomerId = getBizCustomerId(bizType, bizId);
        if (bizCustomerId != null && !bizCustomerId.equals(receivable.getCustomerId())) {
            throw exception(FINANCE_RECEIVABLE_CUSTOMER_DIFFERENT);
        }

        // 2. 更新绑定关系
        ErpFinanceReceivableDO updateObj = new ErpFinanceReceivableDO()
                .setId(id)
                .setBizType(bizType)
                .setBizId(bizId)
                .setBizNo(getBizNo(bizType, bizId));
        financeReceivableMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unbindBiz(Long id) {
        // 1.1 校验存在
        ErpFinanceReceivableDO receivable = validateFinanceReceivableExists(id);
        // 1.2 已核销的应收单不允许解绑
        if (receivable.getReceiptId() != null) {
            throw exception(FINANCE_RECEIVABLE_PROCESS_FAIL);
        }
        // 2. 清空绑定关系
        financeReceivableMapper.unbindBiz(id);
    }

    @Override
    public List<ErpFinanceReceivableDO> getUnBindReceivableList(Long customerId, String no, List<Long> excludeIds) {
        return financeReceivableMapper.selectListByCustomerIdAndUnBind(customerId, no,
                excludeIds != null ? excludeIds : List.of());
    }

    @Override
    public List<ErpFinanceReceivableDO> getVerificationReceivableList(Long customerId, String no, Long receiptId) {
        return financeReceivableMapper.selectListByCustomerIdAndUnVerification(customerId, no, receiptId);
    }

    // ==================== 私有方法 ====================

    /**
     * 校验本次收款金额不为负数
     *
     * @param receiptPrice 本次收款（应收金额）
     */
    private void validateReceiptPrice(BigDecimal receiptPrice) {
        if (receiptPrice == null) {
            return;
        }
        if (receiptPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw exception(FINANCE_RECEIVABLE_RECEIPT_PRICE_EXCEED, receiptPrice, BigDecimal.ZERO);
        }
    }

    /**
     * 获得业务单据的客户编号
     *
     * <p>注意：收款侧的业务单据都是销售类的（销售订单 / 销售出库 / 销售退货），
     * 往来单位统一为客户。
     */
    private Long getBizCustomerId(Integer bizType, Long bizId) {
        if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus())) {
            return saleOutService.validateSaleOut(bizId).getCustomerId();
        } else if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus())) {
            return saleReturnService.validateSaleReturn(bizId).getCustomerId();
        } else if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus())) {
            return saleOrderService.validateSaleOrder(bizId).getCustomerId();
        }
        throw exception(FINANCE_RECEIVABLE_BIZ_TYPE_INVALID, bizType);
    }

    /**
     * 获得业务单据的单号
     */
    private String getBizNo(Integer bizType, Long bizId) {
        if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus())) {
            return saleOutService.validateSaleOut(bizId).getNo();
        } else if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus())) {
            return saleReturnService.validateSaleReturn(bizId).getNo();
        } else if (Objects.equals(bizType, ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus())) {
            return saleOrderService.validateSaleOrder(bizId).getNo();
        }
        throw exception(FINANCE_RECEIVABLE_BIZ_TYPE_INVALID, bizType);
    }

    private ErpFinanceReceivableDO validateFinanceReceivableExists(Long id) {
        ErpFinanceReceivableDO financeReceivable = financeReceivableMapper.selectById(id);
        if (financeReceivable == null) {
            throw exception(FINANCE_RECEIVABLE_NOT_EXISTS);
        }
        return financeReceivable;
    }

}
