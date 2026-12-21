package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderRespVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutRespVO;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnRespVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutItemDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnItemDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutItemMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleReturnItemMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleReturnMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.erp.service.stock.ErpStockService;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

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
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;
    @Resource
    private ErpSaleOutMapper saleOutMapper;
    @Resource
    private ErpSaleReturnMapper saleReturnMapper;
    @Resource
    private ErpSaleOutItemMapper saleOutItemMapper;
    @Resource
    private ErpSaleReturnItemMapper saleReturnItemMapper;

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
    private ErpProductService productService;
    @Resource
    private ErpStockService stockService;
    @Resource
    @Lazy
    private ErpFinanceReceiptService financeReceiptService;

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
        // 1.1更新订单状态
        //     注意：合同的审批结果由 CRM 侧统一同步过来（合同与销售订单一体化），
        //     这里不再反向回调合同，避免循环调用
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(auditStatus));
        // 1.2 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, auditStatus);
        // 1.3 同步审批流程实例历史
        //     注意：销售订单与合同共用同一个审批流程，因此审批历史也需要同步过来
        if (processInstanceRecords != null) {
            saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id)
                    .setProcessInstanceId(processInstanceId)
                    .setProcessInstanceRecords(processInstanceRecords));
        }
        // 1.4 审批通过后，自动生成「定金」应收单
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
    public ErpSaleOrderRespVO getSaleOrderInfo(Long id) {
        ErpSaleOrderDO saleOrder = saleOrderMapper.selectById(id);
        if (saleOrder == null) {
            return null;
        }
        List<ErpSaleOrderItemsDO> saleOrderItemList = saleOrderItemsService.getSaleOrderItemsListByOrderId(id);
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(saleOrderItemList, ErpSaleOrderItemsDO::getProductId));
        Map<Long, BigDecimal> stockCountMap = stockService.getStockCountMap(
                convertSet(saleOrderItemList, ErpSaleOrderItemsDO::getProductId), null);
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(
                Collections.singleton(saleOrder.getCustomerId()));
        Long creatorUserId = parseUserId(saleOrder.getCreator());
        Map<Long, AdminUserRespDTO> userMap = creatorUserId != null
                ? adminUserApi.getUserMap(Collections.singleton(creatorUserId)) : Collections.emptyMap();
        CrmContractCommonVO contract = crmContractApi.getContract(saleOrder.getCrmContractId());
        return BeanUtils.toBean(saleOrder, ErpSaleOrderRespVO.class, orderVO -> {
            fillContractInfo(orderVO, contract);
            MapUtils.findAndThen(customerMap, saleOrder.getCustomerId(),
                    customer -> orderVO.setCustomerName(customer.getName()));
            MapUtils.findAndThen(userMap, creatorUserId, user -> orderVO.setCreatorName(user.getNickname()));
            orderVO.setItems(BeanUtils.toBean(saleOrderItemList, ErpSaleOrderRespVO.Item.class, item -> {
                item.setStockCount(stockCountMap.getOrDefault(item.getProductId(), BigDecimal.ZERO));
                fillProductInfo(productMap, item.getProductId(), item::setProductName,
                        item::setProductBarCode, item::setProductUnitName);
            }));
            orderVO.setProductNames(CollUtil.join(orderVO.getItems(), "，", ErpSaleOrderRespVO.Item::getProductName));
        });
    }

    @Override
    public ErpSaleOrderDetailInfoRespVO getSaleOrderDetailInfo(Long id) {
        // 1. 校验订单存在（无论是否审批通过，订单本身都要返回）
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);

        // 2. 订单项
        List<ErpSaleOrderItemsDO> saleOrderItemList = saleOrderItemsService.getSaleOrderItemsListByOrderId(id);

        // 3. 未审批通过时，不查询下游出库单、退货单、应收单；无查询权限时同样不加载关联单据
        boolean orderApproved = Objects.equals(saleOrder.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus());
        boolean canQueryOut = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.SALE_OUT_QUERY);
        boolean canQueryReturn = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.SALE_RETURN_QUERY);
        boolean canQueryReceivable = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.FINANCE_RECEIVABLE_QUERY);
        List<ErpSaleOutDO> saleOutList = canQueryOut
                ? saleOutMapper.selectListByOrderIds(Collections.singleton(id)) : Collections.emptyList();
        List<ErpSaleReturnDO> saleReturnList = canQueryReturn
                ? saleReturnMapper.selectListByOrderIds(Collections.singleton(id)) : Collections.emptyList();

        // 3.1 出库/退货项，统一 in 查询
        List<ErpSaleOutItemDO> saleOutItemList = saleOutItemMapper.selectListByOutIds(
                convertSet(saleOutList, ErpSaleOutDO::getId));
        List<ErpSaleReturnItemDO> saleReturnItemList = saleReturnItemMapper.selectListByReturnIds(
                convertSet(saleReturnList, ErpSaleReturnDO::getId));

        // 4. 应收单：订单本身 + 已审批的出库单 + 已审批的退货单，分别按业务类型 in 查询
        List<ErpFinanceReceivableDO> orderReceivableList = canQueryReceivable
                ? financeReceivableService.getReceivableListByBizTypeAndBizIds(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_1.getStatus(), Collections.singleton(id))
                : Collections.emptyList();
        List<ErpFinanceReceivableDO> outReceivableList = canQueryReceivable ? getApprovedReceivableList(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(),
                saleOutList.stream().filter(out -> Objects.equals(out.getStatus(),
                        CommonAuditStatusEnum.APPROVE.getStatus())).map(ErpSaleOutDO::getId).collect(Collectors.toSet())) : Collections.emptyList();
        List<ErpFinanceReceivableDO> returnReceivableList = canQueryReceivable ? getApprovedReceivableList(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_3.getStatus(),
                saleReturnList.stream().filter(ret -> Objects.equals(ret.getStatus(),
                        CommonAuditStatusEnum.APPROVE.getStatus())).map(ErpSaleReturnDO::getId).collect(Collectors.toSet())) : Collections.emptyList();

        // 5. 批量准备基础数据
        Set<Long> productIds = new HashSet<>();
        productIds.addAll(convertSet(saleOrderItemList, ErpSaleOrderItemsDO::getProductId));
        productIds.addAll(convertSet(saleOutItemList, ErpSaleOutItemDO::getProductId));
        productIds.addAll(convertSet(saleReturnItemList, ErpSaleReturnItemDO::getProductId));
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(productIds);
        Map<Long, BigDecimal> stockCountMap = stockService.getStockCountMap(productIds, null);
        Map<String, ErpStockDO> stockMap = stockService.getStockMapByProductIds(productIds);

        Set<Long> customerIds = new HashSet<>();
        customerIds.add(saleOrder.getCustomerId());
        customerIds.addAll(convertSet(saleOutList, ErpSaleOutDO::getCustomerId));
        customerIds.addAll(convertSet(saleReturnList, ErpSaleReturnDO::getCustomerId));
        customerIds.addAll(convertSet(orderReceivableList, ErpFinanceReceivableDO::getCustomerId));
        customerIds.addAll(convertSet(outReceivableList, ErpFinanceReceivableDO::getCustomerId));
        customerIds.addAll(convertSet(returnReceivableList, ErpFinanceReceivableDO::getCustomerId));
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(customerIds);

        Set<Long> userIds = new HashSet<>();
        addCreatorUserId(userIds, saleOrder.getCreator());
        if (saleOrder.getSaleUserId() != null) {
            userIds.add(saleOrder.getSaleUserId());
        }
        saleOutList.forEach(out -> addCreatorUserId(userIds, out.getCreator()));
        saleReturnList.forEach(ret -> addCreatorUserId(userIds, ret.getCreator()));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);

        List<ErpFinanceReceivableDO> allReceivableList = new ArrayList<>();
        allReceivableList.addAll(orderReceivableList);
        allReceivableList.addAll(outReceivableList);
        allReceivableList.addAll(returnReceivableList);
        Map<Long, String> receiptNoMap = financeReceiptService.getFinanceReceiptNoMap(
                convertSet(allReceivableList, ErpFinanceReceivableDO::getReceiptId));

        // 6. 组装订单
        CrmContractCommonVO contract = securityFrameworkService.hasPermission(ErpPermissionConstants.CONTRACT_QUERY)
                ? crmContractApi.getContract(saleOrder.getCrmContractId()) : null;
        ErpSaleOrderDetailInfoRespVO detailInfo = new ErpSaleOrderDetailInfoRespVO();
        detailInfo.setOrder(BeanUtils.toBean(saleOrder, ErpSaleOrderRespVO.class, orderVO -> {
            fillContractInfo(orderVO, contract);
            MapUtils.findAndThen(customerMap, saleOrder.getCustomerId(),
                    customer -> orderVO.setCustomerName(customer.getName()));
            MapUtils.findAndThen(userMap, parseUserId(saleOrder.getCreator()),
                    user -> orderVO.setCreatorName(user.getNickname()));
            MapUtils.findAndThen(userMap, saleOrder.getSaleUserId(),
                    user -> orderVO.setSaleUserName(user.getNickname()));
            orderVO.setItems(BeanUtils.toBean(saleOrderItemList, ErpSaleOrderRespVO.Item.class, item -> {
                item.setStockCount(stockCountMap.getOrDefault(item.getProductId(), BigDecimal.ZERO));
                fillProductInfo(productMap, item.getProductId(), item::setProductName,
                        item::setProductBarCode, item::setProductUnitName);
            }));
            orderVO.setProductNames(CollUtil.join(orderVO.getItems(), "，", ErpSaleOrderRespVO.Item::getProductName));
        }));
        detailInfo.setItems(BeanUtils.toBean(saleOrderItemList, ErpSaleOrderItemsRespVO.class, item ->
                fillProductInfo(productMap, item.getProductId(), item::setProductName,
                        item::setProductBarCode, item::setProductUnitName)));

        // 7. 组装出库单
        Map<Long, List<ErpSaleOutItemDO>> saleOutItemMap = convertMultiMap(saleOutItemList, ErpSaleOutItemDO::getOutId);
        Map<Long, List<ErpFinanceReceivableDO>> outReceivableMap = convertMultiMap(outReceivableList,
                ErpFinanceReceivableDO::getBizId);
        detailInfo.setOutList(new ArrayList<>());
        for (ErpSaleOutDO saleOut : saleOutList) {
            ErpSaleOutDetailInfoRespVO outVO = new ErpSaleOutDetailInfoRespVO();
            outVO.setOut(BeanUtils.toBean(saleOut, ErpSaleOutRespVO.class, vo -> {
                MapUtils.findAndThen(customerMap, saleOut.getCustomerId(), c -> vo.setCustomerName(c.getName()));
                MapUtils.findAndThen(userMap, parseUserId(saleOut.getCreator()), u -> vo.setCreatorName(u.getNickname()));
                vo.setItems(BeanUtils.toBean(saleOutItemMap.get(saleOut.getId()), ErpSaleOutRespVO.Item.class, item -> {
                    ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                    item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                    fillProductInfo(productMap, item.getProductId(), item::setProductName,
                            item::setProductBarCode, item::setProductUnitName);
                }));
                vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpSaleOutRespVO.Item::getProductName));
            }));
            outVO.setReceivableList(buildReceivableVOList(outReceivableMap.get(saleOut.getId()),
                    customerMap, receiptNoMap));
            detailInfo.getOutList().add(outVO);
        }

        // 8. 组装退货单
        Map<Long, List<ErpSaleReturnItemDO>> saleReturnItemMap = convertMultiMap(saleReturnItemList,
                ErpSaleReturnItemDO::getReturnId);
        Map<Long, List<ErpFinanceReceivableDO>> returnReceivableMap = convertMultiMap(returnReceivableList,
                ErpFinanceReceivableDO::getBizId);
        detailInfo.setReturnList(new ArrayList<>());
        for (ErpSaleReturnDO saleReturn : saleReturnList) {
            ErpSaleReturnDetailInfoRespVO returnVO = new ErpSaleReturnDetailInfoRespVO();
            returnVO.setSaleReturn(BeanUtils.toBean(saleReturn, ErpSaleReturnRespVO.class, vo -> {
                MapUtils.findAndThen(customerMap, saleReturn.getCustomerId(), c -> vo.setCustomerName(c.getName()));
                MapUtils.findAndThen(userMap, parseUserId(saleReturn.getCreator()), u -> vo.setCreatorName(u.getNickname()));
                vo.setItems(BeanUtils.toBean(saleReturnItemMap.get(saleReturn.getId()), ErpSaleReturnRespVO.Item.class,
                        item -> {
                            ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                            item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                            fillProductInfo(productMap, item.getProductId(), item::setProductName,
                                    item::setProductBarCode, item::setProductUnitName);
                        }));
                vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpSaleReturnRespVO.Item::getProductName));
            }));
            returnVO.setReceivableList(buildReceivableVOList(returnReceivableMap.get(saleReturn.getId()),
                    customerMap, receiptNoMap));
            detailInfo.getReturnList().add(returnVO);
        }

        // 9. 订单本身的应收单
        detailInfo.setReceivableList(buildReceivableVOList(orderReceivableList, customerMap, receiptNoMap));
        return detailInfo;
    }

    /**
     * 查询指定业务类型下、已审批业务单据的应收单列表
     */
    private List<ErpFinanceReceivableDO> getApprovedReceivableList(Integer bizType, Collection<Long> bizIds) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyList();
        }
        return financeReceivableService.getReceivableListByBizTypeAndBizIds(bizType, bizIds);
    }

    /**
     * 构建应收单 VO 列表
     */
    private List<ErpFinanceReceivableRespVO> buildReceivableVOList(List<ErpFinanceReceivableDO> list,
                                                                  Map<Long, CrmCustomerCommonVO> customerMap,
                                                                  Map<Long, String> receiptNoMap) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return BeanUtils.toBean(list, ErpFinanceReceivableRespVO.class, receivable -> {
            MapUtils.findAndThen(customerMap, receivable.getCustomerId(),
                    customer -> receivable.setCustomerName(customer.getName()));
            receivable.setReceiptNo(receiptNoMap.get(receivable.getReceiptId()));
        });
    }

    /**
     * 填充产品的名称、条码、单位
     */
    private void fillProductInfo(Map<Long, ErpProductRespVO> productMap, Long productId,
                                 Consumer<String> nameSetter,
                                 Consumer<String> barCodeSetter,
                                 Consumer<String> unitNameSetter) {
        MapUtils.findAndThen(productMap, productId, product -> {
            nameSetter.accept(product.getName());
            barCodeSetter.accept(product.getBarCode());
            unitNameSetter.accept(product.getUnitName());
        });
    }

    /**
     * 收集创建人用户编号
     */
    private void addCreatorUserId(Set<Long> userIds, String creator) {
        Long userId = parseUserId(creator);
        if (userId != null) {
            userIds.add(userId);
        }
    }

    /**
     * 解析创建人字符串为用户编号
     */
    private Long parseUserId(String creator) {
        if (creator == null || !creator.matches("\\d+")) {
            return null;
        }
        return Long.parseLong(creator);
    }

    /**
     * 填充销售订单的合同信息
     *
     * <p>合同与销售订单一体化，销售订单的审批状态即为合同的审批状态。
     *
     * @param saleOrderVO 销售订单
     * @param contract    合同
     */
    private void fillContractInfo(ErpSaleOrderRespVO saleOrderVO, CrmContractCommonVO contract) {
        if (contract == null) {
            return;
        }
        saleOrderVO.setCrmContractNo(contract.getNo());
        saleOrderVO.setCrmContractName(contract.getName());
        saleOrderVO.setCrmContractProcessInstanceId(contract.getProcessInstanceId());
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

    @Override
    public ErpSaleOrderDO getSaleOrderByContractId(Long crmContractId) {
        return saleOrderMapper.selectByContractId(crmContractId);
    }

}
