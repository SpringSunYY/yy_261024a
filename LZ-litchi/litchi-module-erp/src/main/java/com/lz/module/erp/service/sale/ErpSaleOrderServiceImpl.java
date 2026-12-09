package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleReturnMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;
import com.lz.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;


/**
 * ERP 销售订单 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
@Slf4j
public class ErpSaleOrderServiceImpl implements ErpSaleOrderService {

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;
    @Resource
    private ErpSaleOutMapper saleOutMapper;
    @Resource
    private ErpSaleReturnMapper saleReturnMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpAccountService accountService;
    @Resource
    private ErpFinanceReceivableService financeReceivableService;
    /**
     * CRM 合同 API：合同与销售订单一体化，订单金额变化时同步合同的金额与已回款金额
     */
    @Resource
    @Lazy // 延迟加载，避免与 CRM 侧循环依赖
    private CrmContractCommonApi crmContractApi;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private ErpAuditService auditService;

    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpSaleOrderItemsService saleOrderItemsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleOrder(ErpSaleOrderSaveReqVO createReqVO) {
        // 1.1 构建订单项（发货通知单）
        List<ErpSaleOrderItemsDO> saleOrderItems = saleOrderItemsService.buildSaleOrderItems(createReqVO.getItems());
        // 1.2 校验客户
        crmCustomerApi.validateCustomer(createReqVO.getCustomerId());
        // 1.3 校验结算账户
        if (createReqVO.getAccountId() != null) {
            accountService.validateAccount(createReqVO.getAccountId());
        }
        // 1.4 校验销售人员
        if (createReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(createReqVO.getSaleUserId());
        }
        // 1.5 生成订单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.SALE_ORDER_NO_PREFIX);
        if (saleOrderMapper.selectByNo(no) != null) {
            throw exception(SALE_ORDER_NO_EXISTS);
        }

        // 2.1 插入订单
        //     注意：合同与销售订单一体化，订单的审核状态即合同的审批状态，
        //     所以初始状态为「未提交」（草稿），与合同保持一致
        ErpSaleOrderDO saleOrder = BeanUtils.toBean(createReqVO, ErpSaleOrderDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()));
        calculateTotalPrice(saleOrder, saleOrderItems);
        saleOrderMapper.insert(saleOrder);
        // 2.2 插入订单项（发货通知单）
        saleOrderItemsService.createSaleOrderItems(saleOrder.getId(), saleOrderItems);
        // 2.3 同步合同的金额（合同与销售订单一体化）
        syncContractAmount(saleOrder.getCrmContractId(), saleOrder);
        return saleOrder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrder(ErpSaleOrderSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOrder.getStatus())) {
            throw exception(SALE_ORDER_UPDATE_FAIL_APPROVE, saleOrder.getNo());
        }
        // 1.2 校验客户
        crmCustomerApi.validateCustomer(updateReqVO.getCustomerId());
        // 1.3 校验结算账户
        if (updateReqVO.getAccountId() != null) {
            accountService.validateAccount(updateReqVO.getAccountId());
        }
        // 1.4 校验销售人员
        if (updateReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(updateReqVO.getSaleUserId());
        }
        // 1.5 构建订单项（发货通知单）
        List<ErpSaleOrderItemsDO> saleOrderItems = saleOrderItemsService.buildSaleOrderItems(updateReqVO.getItems());

        // 2.1 更新订单
        ErpSaleOrderDO updateObj = BeanUtils.toBean(updateReqVO, ErpSaleOrderDO.class);
        calculateTotalPrice(updateObj, saleOrderItems);
        saleOrderMapper.updateById(updateObj);
        // 2.2 更新订单项（发货通知单）
        saleOrderItemsService.updateSaleOrderItems(updateReqVO.getId(), saleOrderItems);
        // 2.3 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(updateReqVO.getId(), saleOrder.getStatus());
        // 2.4 同步合同的金额（合同与销售订单一体化）
        //     注意：合同的编号以数据库中已存在的为准，避免请求里没带 crmContractId 导致同步不到
        syncContractAmount(saleOrder.getCrmContractId(), updateObj);
    }

    /**
     * 同步合同的金额
     *
     * <p>合同与销售订单为一体化数据，销售订单的金额变化时，合同金额也要同步更新。
     *
     * <p>同步的字段与销售订单一一对应：产品总金额、整单折扣、合同总金额。
     *
     * @param crmContractId CRM 合同编号，为空时跳过
     * @param saleOrder     销售订单
     */
    private void syncContractAmount(Long crmContractId, ErpSaleOrderDO saleOrder) {
        if (crmContractId == null) {
            return;
        }
        try {
            crmContractApi.updateContractAmount(crmContractId, saleOrder.getTotalProductPrice(),
                    saleOrder.getDiscountPercent(), saleOrder.getTotalPrice());
        } catch (Exception e) {
            // 注意：合同不存在或同步失败时，不影响销售订单本身的流程
            log.warn("[syncContractAmount][saleOrder({}) 同步合同({}) 金额失败]",
                    saleOrder.getId(), crmContractId, e);
        }
    }

    private void calculateTotalPrice(ErpSaleOrderDO saleOrder, List<ErpSaleOrderItemsDO> saleOrderItems) {
        saleOrder.setTotalCount(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getCount, BigDecimal::add));
        saleOrder.setTotalProductPrice(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOrder.setTotalTaxPrice(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOrder.setTotalPrice(saleOrder.getTotalProductPrice().add(saleOrder.getTotalTaxPrice()));
        // 计算优惠价格
        if (saleOrder.getDiscountPercent() == null) {
            saleOrder.setDiscountPercent(BigDecimal.ZERO);
        }
        saleOrder.setDiscountPrice(MoneyUtils.priceMultiplyPercent(saleOrder.getTotalPrice(), saleOrder.getDiscountPercent()));
        saleOrder.setTotalPrice(saleOrder.getTotalPrice().subtract(saleOrder.getDiscountPrice()));
    }

    @Override
    public void validateSaleOrderCanCancelAudit(Long id) {
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 存在销售出库单，无法反审批
        if (saleOrder.getOutCount() != null
                && saleOrder.getOutCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_OUT);
        }
        // 存在销售退货单，无法反审批
        if (saleOrder.getReturnCount() != null
                && saleOrder.getReturnCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_RETURN);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId,
                                           String processInstanceRecords) {
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 1.2 更新订单状态
        //     注意：合同的审批结果由 CRM 侧统一同步过来（合同与销售订单一体化），
        //     这里不再反向回调合同，避免循环调用
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(auditStatus));
        // 1.3 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, auditStatus);
        // 1.4 同步审批流程实例历史
        //     注意：销售订单与合同共用同一个审批流程，因此审批历史也需要同步过来
        if (processInstanceRecords != null) {
            saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id)
                    .setProcessInstanceId(processInstanceId)
                    .setProcessInstanceRecords(processInstanceRecords));
        }
        // 1.5 审批通过后，自动生成「定金」应收单
        //     注意：反审批时已经在 updateSaleOrderStatus 里把应收单删除了，
        //          所以这里无条件重新创建即可，不需要判断是不是第一次审批
        //     定金应收单的金额 = 订单上的定金金额。出库单生成的应收单会按出库顺序（FIFO）
        //     自动扣减这笔定金，避免客户被重复计款（订单总额 = 定金 + Σ出库应收）
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(auditStatus)) {
            financeReceivableService.createBySaleOrder(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 1.2 校验状态
        if (saleOrder.getStatus().equals(status)) {
            throw exception(approve ? SALE_ORDER_APPROVE_FAIL : SALE_ORDER_PROCESS_FAIL);
        }
        // 1.3 存在销售出库单，无法反审核
        if (!approve && saleOrder.getOutCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_OUT);
        }
        // 1.4 存在销售退货单，无法反审核
        if (!approve && saleOrder.getReturnCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_RETURN);
        }

        // 2. 更新状态
        int updateCount = saleOrderMapper.updateByIdAndStatus(id, saleOrder.getStatus(),
                new ErpSaleOrderDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? SALE_ORDER_APPROVE_FAIL : SALE_ORDER_PROCESS_FAIL);
        }
        // 3. 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, status);
        // 4. 反审批：直接删除审批通过时生成的「定金」应收单
        //    注意：审批通过时会无条件重新创建，所以这里删除即可，不需要判断是不是第一次审批
        if (!approve) {
            financeReceivableService.deleteBySaleOrder(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderStatusOnly(Long id, Integer status) {
        // 1. 校验存在
        validateSaleOrderExists(id);
        // 2. 更新状态
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(status));
        // 3. 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, status);
    }

    @Override
    public void updateSaleOrderOutCount(Long id, Map<Long, BigDecimal> outCountMap) {
        // 1. 更新发货通知单的出库数量与出库状态
        saleOrderItemsService.updateSaleOrderItemsOutCount(id, outCountMap);
        // 2. 更新销售订单
        BigDecimal totalOutCount = getSumValue(outCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setOutCount(totalOutCount));
    }

    @Override
    public void updateSaleOrderReceiptPrice(Long id, BigDecimal receiptPrice) {
        ErpSaleOrderDO saleOrder = saleOrderMapper.selectById(id);
        if (saleOrder == null) {
            return;
        }
        if (receiptPrice != null && receiptPrice.equals(saleOrder.getReceiptPrice())) {
            return;
        }
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setReceiptPrice(receiptPrice)
                .setUnReceiptPrice(calculateUnPrice(saleOrder.getTotalPrice(), receiptPrice)));
        // 同步合同的已回款金额（合同与销售订单一体化），注意用的是更新后的金额
        syncContractTotalReceivablePrice(saleOrder, receiptPrice);
    }

    /**
     * 计算未结算金额 = 合计金额 - 已结算金额
     */
    private static BigDecimal calculateUnPrice(BigDecimal totalPrice, BigDecimal paidPrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal paid = paidPrice == null ? BigDecimal.ZERO : paidPrice;
        return total.subtract(paid);
    }

    @Override
    public void refreshSaleOrderReceiptPrice(Long id) {
        ErpSaleOrderDO saleOrder = saleOrderMapper.selectById(id);
        if (saleOrder == null) {
            return;
        }
        // 1. 出库单：实际收到的现金（Σ 已核销应收单的 actualPrice，不含定金抵扣）
        BigDecimal outReceiptPrice = BigDecimal.ZERO;
        for (ErpSaleOutDO saleOut : saleOutMapper.selectListByOrderIdAndStatus(id,
                CommonAuditStatusEnum.APPROVE.getStatus())) {
            outReceiptPrice = outReceiptPrice.add(financeReceivableService.getVerifiedCashReceived(
                    ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), saleOut.getId()));
        }
        // 2. 订单直绑的应收单（含「定金」应收单）：实际收到的现金
        BigDecimal orderReceiptPrice = financeReceivableService.getVerifiedCashReceived(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus(), id);
        // 3. 减去退货单的退款金额之和（只统计已审核通过的退货单）
        BigDecimal returnRefundPrice = BigDecimal.ZERO;
        for (ErpSaleReturnDO saleReturn : saleReturnMapper.selectListByOrderIdAndStatus(id,
                CommonAuditStatusEnum.APPROVE.getStatus())) {
            returnRefundPrice = returnRefundPrice.add(
                    saleReturn.getRefundPrice() == null ? BigDecimal.ZERO : saleReturn.getRefundPrice());
        }
        // 4. 回写
        //    口径：订单的已收金额 = Σ 实际收付款（出库单 + 订单直绑应收单） - 退货退款。
        //         注意：订单 / 退货单用的是「实际应收金额」(actualPrice)，
        //              与出入库单（用「本次收款」receiptPrice）的口径不同。
        BigDecimal totalReceiptPrice = outReceiptPrice.add(orderReceiptPrice).subtract(returnRefundPrice);
        if (totalReceiptPrice.equals(saleOrder.getReceiptPrice())
                && calculateUnPrice(saleOrder.getTotalPrice(), totalReceiptPrice)
                        .equals(saleOrder.getUnReceiptPrice())) {
            return;
        }
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setReceiptPrice(totalReceiptPrice)
                .setUnReceiptPrice(calculateUnPrice(saleOrder.getTotalPrice(), totalReceiptPrice)));
        // 同步合同的已回款金额（合同与销售订单一体化），注意用的是重新计算后的金额
        syncContractTotalReceivablePrice(saleOrder, totalReceiptPrice);
    }

    /**
     * 同步合同的已回款金额
     *
     * <p>合同与销售订单为一体化数据，销售订单的已收金额变化时，
     * 合同的已回款金额也要同步更新。
     *
     * @param saleOrder    销售订单
     * @param receiptPrice 已收金额，单位：元
     */
    private void syncContractTotalReceivablePrice(ErpSaleOrderDO saleOrder, BigDecimal receiptPrice) {
        Long crmContractId = saleOrder.getCrmContractId();
        if (crmContractId == null) {
            return;
        }
        try {
            crmContractApi.updateContractTotalReceivablePrice(crmContractId, receiptPrice);
        } catch (Exception e) {
            // 注意：合同不存在或同步失败时，不影响销售订单本身的流程
            log.warn("[syncContractTotalReceivablePrice][saleOrder({}) 同步合同({}) 已回款金额失败]",
                    saleOrder.getId(), crmContractId, e);
        }
    }

    @Override
    public void updateSaleOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap) {
        // 1. 更新发货通知单的退货数量与退货状态
        saleOrderItemsService.updateSaleOrderItemsReturnCount(orderId, returnCountMap);
        // 2. 更新销售订单
        BigDecimal totalReturnCount = getSumValue(returnCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(orderId).setReturnCount(totalReturnCount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSaleOrder(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpSaleOrderDO> saleOrders = saleOrderMapper.selectByIds(ids);
        if (CollUtil.isEmpty(saleOrders)) {
            return;
        }
        saleOrders.forEach(saleOrder -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOrder.getStatus())) {
                throw exception(SALE_ORDER_DELETE_FAIL_APPROVE, saleOrder.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        saleOrders.forEach(saleOrder -> {
            // 2.1 删除自动生成的「定金」应收单
            financeReceivableService.deleteBySaleOrder(saleOrder.getId());
            // 2.2 删除订单
            saleOrderMapper.deleteById(saleOrder.getId());
            // 2.3 删除订单项（发货通知单）
            saleOrderItemsService.deleteSaleOrderItemsByOrderId(saleOrder.getId());
        });
    }

    private ErpSaleOrderDO validateSaleOrderExists(Long id) {
        ErpSaleOrderDO saleOrder = saleOrderMapper.selectById(id);
        if (saleOrder == null) {
            throw exception(SALE_ORDER_NOT_EXISTS);
        }
        return saleOrder;
    }

    @Override
    public ErpSaleOrderDO getSaleOrder(Long id) {
        return saleOrderMapper.selectById(id);
    }

    @Override
    public ErpSaleOrderDO validateSaleOrder(Long id) {
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        if (ObjectUtil.notEqual(saleOrder.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(SALE_ORDER_NOT_APPROVE);
        }
        return saleOrder;
    }

    @Override
    public PageResult<ErpSaleOrderDO> getSaleOrderPage(ErpSaleOrderPageReqVO pageReqVO) {
        return saleOrderMapper.selectPage(pageReqVO);
    }

}
