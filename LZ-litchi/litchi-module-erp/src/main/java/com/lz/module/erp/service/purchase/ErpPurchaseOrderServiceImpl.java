package com.lz.module.erp.service.purchase;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.order.ErpPurchaseOrderSaveReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnRespVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInItemDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderItemDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnItemDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseInItemMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseInMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseOrderItemMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseOrderMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseReturnItemMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseReturnMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinancePayableBizTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinancePayableService;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
import com.lz.module.erp.service.sale.ErpSaleOrderService;
import com.lz.module.erp.service.stock.ErpStockService;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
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

// TODO YY：记录操作日志

/**
 * ERP 采购订单 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpPurchaseOrderServiceImpl implements ErpPurchaseOrderService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private ErpPurchaseOrderMapper purchaseOrderMapper;
    @Resource
    private ErpPurchaseInMapper purchaseInMapper;
    @Resource
    private ErpPurchaseReturnMapper purchaseReturnMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpPurchaseOrderItemMapper purchaseOrderItemMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpProductService productService;
    @Resource
    private ErpFinancePayableService financePayableService;
    @Resource
    private ErpSupplierService supplierService;
    @Resource
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpAccountService accountService;
    @Resource
    private ErpPurchaseInItemMapper purchaseInItemMapper;
    @Resource
    private ErpPurchaseReturnItemMapper purchaseReturnItemMapper;
    @Resource
    private ErpStockService stockService;
    @Resource
    @Lazy // 延迟加载
    private ErpFinancePaymentService financePaymentService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPurchaseOrder(ErpPurchaseOrderSaveReqVO createReqVO) {
        // 1.1 校验销售订单（可选）
        ErpSaleOrderDO saleOrder = validateSaleOrder(createReqVO.getSaleOrderId());
        // 1.2 校验订单项的有效性
        List<ErpPurchaseOrderItemDO> purchaseOrderItems = validatePurchaseOrderItems(createReqVO.getItems());
        // 1.3 校验供应商
        supplierService.validateSupplier(createReqVO.getSupplierId());
        // 1.4 校验结算账户
        if (createReqVO.getAccountId() != null) {
            accountService.validateAccount(createReqVO.getAccountId());
        }
        // 1.5 生成订单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.PURCHASE_ORDER_NO_PREFIX);
        if (purchaseOrderMapper.selectByNo(no) != null) {
            throw exception(PURCHASE_ORDER_NO_EXISTS);
        }

        // 2.1 插入订单
        ErpPurchaseOrderDO purchaseOrder = BeanUtils.toBean(createReqVO, ErpPurchaseOrderDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus())
                .setSaleOrderId(createReqVO.getSaleOrderId())
                .setSaleOrderNo(saleOrder == null ? null : saleOrder.getNo()));
        calculateTotalPrice(purchaseOrder, purchaseOrderItems);
        purchaseOrderMapper.insert(purchaseOrder);
        // 2.2 插入订单项
        purchaseOrderItems.forEach(o -> o.setOrderId(purchaseOrder.getId()));
        purchaseOrderItemMapper.insertBatch(purchaseOrderItems);
        return purchaseOrder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseOrder(ErpPurchaseOrderSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpPurchaseOrderDO purchaseOrder = validatePurchaseOrderExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseOrder.getStatus())) {
            throw exception(PURCHASE_ORDER_UPDATE_FAIL_APPROVE, purchaseOrder.getNo());
        }
        // 1.2 校验销售订单（可选）
        ErpSaleOrderDO saleOrder = validateSaleOrder(updateReqVO.getSaleOrderId());
        // 1.3 校验供应商
        supplierService.validateSupplier(updateReqVO.getSupplierId());
        // 1.4 校验结算账户
        if (updateReqVO.getAccountId() != null) {
            accountService.validateAccount(updateReqVO.getAccountId());
        }
        // 1.5 校验订单项的有效性
        List<ErpPurchaseOrderItemDO> purchaseOrderItems = validatePurchaseOrderItems(updateReqVO.getItems());

        // 2.1 更新订单
        ErpPurchaseOrderDO updateObj = BeanUtils.toBean(updateReqVO, ErpPurchaseOrderDO.class)
                .setSaleOrderId(updateReqVO.getSaleOrderId())
                .setSaleOrderNo(saleOrder == null ? null : saleOrder.getNo());
        calculateTotalPrice(updateObj, purchaseOrderItems);
        purchaseOrderMapper.updateById(updateObj);
        // 2.2 更新订单项
        updatePurchaseOrderItemList(updateReqVO.getId(), purchaseOrderItems);
    }

    private void calculateTotalPrice(ErpPurchaseOrderDO purchaseOrder, List<ErpPurchaseOrderItemDO> purchaseOrderItems) {
        purchaseOrder.setTotalCount(getSumValue(purchaseOrderItems, ErpPurchaseOrderItemDO::getCount, BigDecimal::add));
        purchaseOrder.setTotalProductPrice(getSumValue(purchaseOrderItems, ErpPurchaseOrderItemDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseOrder.setTotalTaxPrice(getSumValue(purchaseOrderItems, ErpPurchaseOrderItemDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseOrder.setTotalPrice(purchaseOrder.getTotalProductPrice().add(purchaseOrder.getTotalTaxPrice()));
        // 计算优惠价格
        if (purchaseOrder.getDiscountPercent() == null) {
            purchaseOrder.setDiscountPercent(BigDecimal.ZERO);
        }
        purchaseOrder.setDiscountPrice(MoneyUtils.priceMultiplyPercent(purchaseOrder.getTotalPrice(), purchaseOrder.getDiscountPercent()));
        purchaseOrder.setTotalPrice(purchaseOrder.getTotalPrice().subtract(purchaseOrder.getDiscountPrice()));
        // 重算未付金额 = 合计金额 - 已付金额
        purchaseOrder.setUnPaymentPrice(calculateUnPrice(purchaseOrder.getTotalPrice(), purchaseOrder.getPaymentPrice()));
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
    @Transactional(rollbackFor = Exception.class)
    public void submitPurchaseOrderAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpPurchaseOrderDO biz = validatePurchaseOrderExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(PURCHASE_ORDER_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.PURCHASE_ORDER, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.PURCHASE_ORDER);
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPurchaseOrderAudit(Long id) {
        // 1.1 校验存在
        ErpPurchaseOrderDO biz = validatePurchaseOrderExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_ORDER_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        //    注意：反审批时直接删除审批通过时生成的「定金」应付单
        updatePurchaseOrderStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpPurchaseOrderDO biz = validatePurchaseOrderExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（变更库存等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updatePurchaseOrderStatus(id, auditStatus);
            purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 审批通过后，自动生成「定金」应付单
            //     注意：反审批时已经把应付单删除了，所以这里无条件重新创建即可，
            //          不需要判断是不是第一次审批
            //     定金应付单的金额 = 订单上的定金金额。入库单生成的应付单会按入库顺序（FIFO）
            //     自动扣减这笔定金，避免重复计款（订单总额 = 定金 + Σ入库应付）
            financePayableService.createByPurchaseOrder(id);
            return;
        }
        // 1.4 其他结果：仅更新状态
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseOrderStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpPurchaseOrderDO purchaseOrder = validatePurchaseOrderExists(id);
        // 1.2 校验状态
        if (purchaseOrder.getStatus().equals(status)) {
            throw exception(approve ? PURCHASE_ORDER_APPROVE_FAIL : PURCHASE_ORDER_PROCESS_FAIL);
        }
        // 1.3 存在采购入单，无法反审核
        if (!approve && purchaseOrder.getInCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PURCHASE_ORDER_PROCESS_FAIL_EXISTS_IN);
        }
        // 1.4 存在采购退货单，无法反审核
        if (!approve && purchaseOrder.getReturnCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PURCHASE_ORDER_PROCESS_FAIL_EXISTS_RETURN);
        }

        // 2. 更新状态
        int updateCount = purchaseOrderMapper.updateByIdAndStatus(id, purchaseOrder.getStatus(),
                new ErpPurchaseOrderDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? PURCHASE_ORDER_APPROVE_FAIL : PURCHASE_ORDER_PROCESS_FAIL);
        }
        // 3. 反审批：直接删除审批通过时生成的「定金」应付单
        //    注意：审批通过时会无条件重新创建，所以这里删除即可，不需要判断是不是第一次审批
        if (!approve) {
            financePayableService.deleteByPurchaseOrder(id);
        }
    }

    private ErpSaleOrderDO validateSaleOrder(Long saleOrderId) {
        if (saleOrderId == null) {
            return null;
        }
        return saleOrderService.validateSaleOrder(saleOrderId);
    }

    private List<ErpPurchaseOrderItemDO> validatePurchaseOrderItems(List<ErpPurchaseOrderSaveReqVO.Item> list) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(list, ErpPurchaseOrderSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpPurchaseOrderItemDO 列表
        return convertList(list, o -> BeanUtils.toBean(o, ErpPurchaseOrderItemDO.class, item -> {
            item.setProductUnitId(productMap.get(item.getProductId()).getUnitId());
            item.setTotalPrice(MoneyUtils.priceMultiply(item.getProductPrice(), item.getCount()));
            if (item.getTotalPrice() == null) {
                return;
            }
            if (item.getTaxPercent() != null) {
                item.setTaxPrice(MoneyUtils.priceMultiplyPercent(item.getTotalPrice(), item.getTaxPercent()));
            }
        }));
    }

    private void updatePurchaseOrderItemList(Long id, List<ErpPurchaseOrderItemDO> newList) {
        // 第一步，对比新老数据，获得添加、修改、删除的列表
        List<ErpPurchaseOrderItemDO> oldList = purchaseOrderItemMapper.selectListByOrderId(id);
        List<List<ErpPurchaseOrderItemDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setOrderId(id));
            purchaseOrderItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            purchaseOrderItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            purchaseOrderItemMapper.deleteByIds(convertList(diffList.get(2), ErpPurchaseOrderItemDO::getId));
        }
    }

    @Override
    public void updatePurchaseOrderInCount(Long id, Map<Long, BigDecimal> inCountMap) {
        List<ErpPurchaseOrderItemDO> orderItems = purchaseOrderItemMapper.selectListByOrderId(id);
        // 1. 更新每个采购订单项
        orderItems.forEach(item -> {
            BigDecimal inCount = inCountMap.getOrDefault(item.getId(), BigDecimal.ZERO);
            if (item.getInCount().equals(inCount)) {
                return;
            }
            if (inCount.compareTo(item.getCount()) > 0) {
                throw exception(PURCHASE_ORDER_ITEM_IN_FAIL_PRODUCT_EXCEED,
                        productService.getProduct(item.getProductId()).getName(), item.getCount());
            }
            purchaseOrderItemMapper.updateById(new ErpPurchaseOrderItemDO().setId(item.getId()).setInCount(inCount));
        });
        // 2. 更新采购订单
        BigDecimal totalInCount = getSumValue(inCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id).setInCount(totalInCount));
    }

    @Override
    public void updatePurchaseOrderPaymentPrice(Long id, BigDecimal paymentPrice) {
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderMapper.selectById(id);
        if (purchaseOrder == null) {
            return;
        }
        if (paymentPrice != null && paymentPrice.equals(purchaseOrder.getPaymentPrice())) {
            return;
        }
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id).setPaymentPrice(paymentPrice)
                .setUnPaymentPrice(calculateUnPrice(purchaseOrder.getTotalPrice(), paymentPrice)));
    }

    @Override
    public void refreshPurchaseOrderPaymentPrice(Long id) {
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderMapper.selectById(id);
        if (purchaseOrder == null) {
            return;
        }
        // 1. 入库单：实际付出的现金（Σ 已核销应付单的 actualPrice，不含定金抵扣）
        BigDecimal inPaymentPrice = BigDecimal.ZERO;
        for (ErpPurchaseInDO purchaseIn : purchaseInMapper.selectListByOrderIdAndStatus(id,
                CommonAuditStatusEnum.APPROVE.getStatus())) {
            inPaymentPrice = inPaymentPrice.add(financePayableService.getVerifiedCashPaid(
                    ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), purchaseIn.getId()));
        }
        // 2. 订单直绑的应付单（含「定金」应付单）：实际付出的现金
        BigDecimal orderPaymentPrice = financePayableService.getVerifiedCashPaid(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus(), id);
        // 3. 减去退货单的退款金额之和（只统计已审核通过的退货单）
        BigDecimal returnRefundPrice = BigDecimal.ZERO;
        for (ErpPurchaseReturnDO purchaseReturn : purchaseReturnMapper.selectListByOrderIdAndStatus(id,
                CommonAuditStatusEnum.APPROVE.getStatus())) {
            returnRefundPrice = returnRefundPrice.add(
                    purchaseReturn.getRefundPrice() == null ? BigDecimal.ZERO : purchaseReturn.getRefundPrice());
        }
        // 4. 回写
        //    口径：订单的已付金额 = Σ 实际收付款（入库单 + 订单直绑应付单） - 退货退款。
        //         注意：订单 / 退货单用的是「实际应付金额」(actualPrice)，
        //              与出入库单（用「本次付款」paymentPrice）的口径不同。
        BigDecimal totalPaymentPrice = inPaymentPrice.add(orderPaymentPrice).subtract(returnRefundPrice);
        if (totalPaymentPrice.equals(purchaseOrder.getPaymentPrice())
                && calculateUnPrice(purchaseOrder.getTotalPrice(), totalPaymentPrice)
                        .equals(purchaseOrder.getUnPaymentPrice())) {
            return;
        }
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(id).setPaymentPrice(totalPaymentPrice)
                .setUnPaymentPrice(calculateUnPrice(purchaseOrder.getTotalPrice(), totalPaymentPrice)));
    }

    @Override
    public void updatePurchaseOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap) {
        List<ErpPurchaseOrderItemDO> orderItems = purchaseOrderItemMapper.selectListByOrderId(orderId);
        // 1. 更新每个采购订单项
        orderItems.forEach(item -> {
            BigDecimal returnCount = returnCountMap.getOrDefault(item.getId(), BigDecimal.ZERO);
            if (item.getReturnCount().equals(returnCount)) {
                return;
            }
            if (returnCount.compareTo(item.getInCount()) > 0) {
                throw exception(PURCHASE_ORDER_ITEM_RETURN_FAIL_IN_EXCEED,
                        productService.getProduct(item.getProductId()).getName(), item.getInCount());
            }
            purchaseOrderItemMapper.updateById(new ErpPurchaseOrderItemDO().setId(item.getId()).setReturnCount(returnCount));
        });
        // 2. 更新采购订单
        BigDecimal totalReturnCount = getSumValue(returnCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        purchaseOrderMapper.updateById(new ErpPurchaseOrderDO().setId(orderId).setReturnCount(totalReturnCount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePurchaseOrder(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpPurchaseOrderDO> purchaseOrders = purchaseOrderMapper.selectByIds(ids);
        if (CollUtil.isEmpty(purchaseOrders)) {
            return;
        }
        purchaseOrders.forEach(purchaseOrder -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseOrder.getStatus())) {
                throw exception(PURCHASE_ORDER_DELETE_FAIL_APPROVE, purchaseOrder.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        purchaseOrders.forEach(purchaseOrder -> {
            // 2.1 删除自动生成的「定金」应付单
            financePayableService.deleteByPurchaseOrder(purchaseOrder.getId());
            // 2.2 删除订单
            purchaseOrderMapper.deleteById(purchaseOrder.getId());
            // 2.3 删除订单项
            purchaseOrderItemMapper.deleteByOrderId(purchaseOrder.getId());
        });
    }

    private ErpPurchaseOrderDO validatePurchaseOrderExists(Long id) {
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderMapper.selectById(id);
        if (purchaseOrder == null) {
            throw exception(PURCHASE_ORDER_NOT_EXISTS);
        }
        return purchaseOrder;
    }

    @Override
    public ErpPurchaseOrderDO getPurchaseOrder(Long id) {
        return purchaseOrderMapper.selectById(id);
    }

    @Override
    public ErpPurchaseOrderRespVO getPurchaseOrderInfo(Long id) {
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderMapper.selectById(id);
        if (purchaseOrder == null) {
            return null;
        }
        List<ErpPurchaseOrderItemDO> purchaseOrderItemList =
                purchaseOrderItemMapper.selectListByOrderIds(Collections.singleton(id));
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(
                convertSet(purchaseOrderItemList, ErpPurchaseOrderItemDO::getProductId));
        Map<Long, BigDecimal> stockCountMap = stockService.getStockCountMap(
                convertSet(purchaseOrderItemList, ErpPurchaseOrderItemDO::getProductId), null);
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(
                Collections.singleton(purchaseOrder.getSupplierId()));
        Long creatorUserId = parseUserId(purchaseOrder.getCreator());
        Map<Long, AdminUserRespDTO> userMap = creatorUserId != null
                ? adminUserApi.getUserMap(Collections.singleton(creatorUserId)) : Collections.emptyMap();
        return BeanUtils.toBean(purchaseOrder, ErpPurchaseOrderRespVO.class, orderVO -> {
            MapUtils.findAndThen(supplierMap, purchaseOrder.getSupplierId(),
                    supplier -> orderVO.setSupplierName(supplier.getName()));
            MapUtils.findAndThen(userMap, creatorUserId, user -> orderVO.setCreatorName(user.getNickname()));
            orderVO.setItems(BeanUtils.toBean(purchaseOrderItemList, ErpPurchaseOrderRespVO.Item.class, item -> {
                item.setStockCount(stockCountMap.getOrDefault(item.getProductId(), BigDecimal.ZERO));
                fillProductInfo(productMap, item.getProductId(), item::setProductName,
                        item::setProductBarCode, item::setProductUnitName);
            }));
            orderVO.setProductNames(CollUtil.join(orderVO.getItems(), "，", ErpPurchaseOrderRespVO.Item::getProductName));
        });
    }

    @Override
    public ErpPurchaseOrderDetailInfoRespVO getPurchaseOrderDetailInfo(Long id) {
        // 1. 校验订单存在（无论是否审批通过，订单本身都要返回）
        ErpPurchaseOrderDO purchaseOrder = validatePurchaseOrderExists(id);

        // 2. 订单项
        List<ErpPurchaseOrderItemDO> purchaseOrderItemList =
                purchaseOrderItemMapper.selectListByOrderIds(Collections.singleton(id));

        // 3. 未审批通过时，不查询下游入库单、退货单、应付单；无查询权限时同样不加载关联单据
        boolean orderApproved = Objects.equals(purchaseOrder.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus());
        boolean canQueryIn = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.PURCHASE_IN_QUERY);
        boolean canQueryReturn = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.PURCHASE_RETURN_QUERY);
        boolean canQueryPayable = orderApproved && securityFrameworkService.hasPermission(ErpPermissionConstants.FINANCE_PAYABLE_QUERY);
        List<ErpPurchaseInDO> purchaseInList = canQueryIn
                ? purchaseInMapper.selectListByOrderIds(Collections.singleton(id)) : Collections.emptyList();
        List<ErpPurchaseReturnDO> purchaseReturnList = canQueryReturn
                ? purchaseReturnMapper.selectListByOrderIds(Collections.singleton(id)) : Collections.emptyList();

        // 3.1 入库/退货项，统一 in 查询
        List<ErpPurchaseInItemDO> purchaseInItemList = purchaseInItemMapper.selectListByInIds(
                convertSet(purchaseInList, ErpPurchaseInDO::getId));
        List<ErpPurchaseReturnItemDO> purchaseReturnItemList = purchaseReturnItemMapper.selectListByReturnIds(
                convertSet(purchaseReturnList, ErpPurchaseReturnDO::getId));

        // 4. 应付单：订单本身 + 已审批的入库单 + 已审批的退货单，分别按业务类型 in 查询
        List<ErpFinancePayableDO> orderPayableList = canQueryPayable
                ? financePayableService.getPayableListByBizTypeAndBizIds(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_1.getStatus(), Collections.singleton(id))
                : Collections.emptyList();
        List<ErpFinancePayableDO> inPayableList = canQueryPayable ? getApprovedPayableList(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(),
                purchaseInList.stream().filter(in -> Objects.equals(in.getStatus(),
                        CommonAuditStatusEnum.APPROVE.getStatus())).map(ErpPurchaseInDO::getId).collect(Collectors.toSet())) : Collections.emptyList();
        List<ErpFinancePayableDO> returnPayableList = canQueryPayable ? getApprovedPayableList(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus(),
                purchaseReturnList.stream().filter(ret -> Objects.equals(ret.getStatus(),
                        CommonAuditStatusEnum.APPROVE.getStatus())).map(ErpPurchaseReturnDO::getId).collect(Collectors.toSet())) : Collections.emptyList();

        // 5. 批量准备基础数据
        Set<Long> productIds = new HashSet<>();
        productIds.addAll(convertSet(purchaseOrderItemList, ErpPurchaseOrderItemDO::getProductId));
        productIds.addAll(convertSet(purchaseInItemList, ErpPurchaseInItemDO::getProductId));
        productIds.addAll(convertSet(purchaseReturnItemList, ErpPurchaseReturnItemDO::getProductId));
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(productIds);
        Map<Long, BigDecimal> stockCountMap = stockService.getStockCountMap(productIds, null);
        Map<String, ErpStockDO> stockMap = stockService.getStockMapByProductIds(productIds);

        Set<Long> supplierIds = new HashSet<>();
        supplierIds.add(purchaseOrder.getSupplierId());
        supplierIds.addAll(convertSet(purchaseInList, ErpPurchaseInDO::getSupplierId));
        supplierIds.addAll(convertSet(purchaseReturnList, ErpPurchaseReturnDO::getSupplierId));
        supplierIds.addAll(convertSet(orderPayableList, ErpFinancePayableDO::getSupplierId));
        supplierIds.addAll(convertSet(inPayableList, ErpFinancePayableDO::getSupplierId));
        supplierIds.addAll(convertSet(returnPayableList, ErpFinancePayableDO::getSupplierId));
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(supplierIds);

        Set<Long> userIds = new HashSet<>();
        addCreatorUserId(userIds, purchaseOrder.getCreator());
        purchaseInList.forEach(in -> addCreatorUserId(userIds, in.getCreator()));
        purchaseReturnList.forEach(ret -> addCreatorUserId(userIds, ret.getCreator()));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);

        List<ErpFinancePayableDO> allPayableList = new ArrayList<>();
        allPayableList.addAll(orderPayableList);
        allPayableList.addAll(inPayableList);
        allPayableList.addAll(returnPayableList);
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(allPayableList, ErpFinancePayableDO::getPaymentId));

        // 6. 组装订单
        ErpPurchaseOrderDetailInfoRespVO detailInfo = new ErpPurchaseOrderDetailInfoRespVO();
        detailInfo.setOrder(BeanUtils.toBean(purchaseOrder, ErpPurchaseOrderRespVO.class, orderVO -> {
            MapUtils.findAndThen(supplierMap, purchaseOrder.getSupplierId(),
                    supplier -> orderVO.setSupplierName(supplier.getName()));
            MapUtils.findAndThen(userMap, parseUserId(purchaseOrder.getCreator()),
                    user -> orderVO.setCreatorName(user.getNickname()));
            orderVO.setItems(BeanUtils.toBean(purchaseOrderItemList, ErpPurchaseOrderRespVO.Item.class, item -> {
                item.setStockCount(stockCountMap.getOrDefault(item.getProductId(), BigDecimal.ZERO));
                fillProductInfo(productMap, item.getProductId(), item::setProductName,
                        item::setProductBarCode, item::setProductUnitName);
            }));
            orderVO.setProductNames(CollUtil.join(orderVO.getItems(), "，", ErpPurchaseOrderRespVO.Item::getProductName));
        }));

        // 7. 组装入库单
        Map<Long, List<ErpPurchaseInItemDO>> purchaseInItemMap = convertMultiMap(purchaseInItemList,
                ErpPurchaseInItemDO::getInId);
        Map<Long, List<ErpFinancePayableDO>> inPayableMap = convertMultiMap(inPayableList,
                ErpFinancePayableDO::getBizId);
        detailInfo.setInList(new ArrayList<>());
        for (ErpPurchaseInDO purchaseIn : purchaseInList) {
            ErpPurchaseInDetailInfoRespVO inVO = new ErpPurchaseInDetailInfoRespVO();
            inVO.setIn(BeanUtils.toBean(purchaseIn, ErpPurchaseInRespVO.class, vo -> {
                MapUtils.findAndThen(supplierMap, purchaseIn.getSupplierId(), s -> vo.setSupplierName(s.getName()));
                MapUtils.findAndThen(userMap, parseUserId(purchaseIn.getCreator()), u -> vo.setCreatorName(u.getNickname()));
                vo.setItems(BeanUtils.toBean(purchaseInItemMap.get(purchaseIn.getId()), ErpPurchaseInRespVO.Item.class,
                        item -> {
                            ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                            item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                            fillProductInfo(productMap, item.getProductId(), item::setProductName,
                                    item::setProductBarCode, item::setProductUnitName);
                        }));
                vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpPurchaseInRespVO.Item::getProductName));
            }));
            inVO.setPayableList(buildPayableVOList(inPayableMap.get(purchaseIn.getId()), supplierMap, paymentNoMap));
            detailInfo.getInList().add(inVO);
        }

        // 8. 组装退货单
        Map<Long, List<ErpPurchaseReturnItemDO>> purchaseReturnItemMap = convertMultiMap(purchaseReturnItemList,
                ErpPurchaseReturnItemDO::getReturnId);
        Map<Long, List<ErpFinancePayableDO>> returnPayableMap = convertMultiMap(returnPayableList,
                ErpFinancePayableDO::getBizId);
        detailInfo.setReturnList(new ArrayList<>());
        for (ErpPurchaseReturnDO purchaseReturn : purchaseReturnList) {
            ErpPurchaseReturnDetailInfoRespVO returnVO = new ErpPurchaseReturnDetailInfoRespVO();
            returnVO.setPurchaseReturn(BeanUtils.toBean(purchaseReturn, ErpPurchaseReturnRespVO.class, vo -> {
                MapUtils.findAndThen(supplierMap, purchaseReturn.getSupplierId(), s -> vo.setSupplierName(s.getName()));
                MapUtils.findAndThen(userMap, parseUserId(purchaseReturn.getCreator()),
                        u -> vo.setCreatorName(u.getNickname()));
                vo.setItems(BeanUtils.toBean(purchaseReturnItemMap.get(purchaseReturn.getId()),
                        ErpPurchaseReturnRespVO.Item.class, item -> {
                            ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                            item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                            fillProductInfo(productMap, item.getProductId(), item::setProductName,
                                    item::setProductBarCode, item::setProductUnitName);
                        }));
                vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpPurchaseReturnRespVO.Item::getProductName));
            }));
            returnVO.setPayableList(buildPayableVOList(returnPayableMap.get(purchaseReturn.getId()),
                    supplierMap, paymentNoMap));
            detailInfo.getReturnList().add(returnVO);
        }

        // 9. 订单本身的应付单
        detailInfo.setPayableList(buildPayableVOList(orderPayableList, supplierMap, paymentNoMap));
        return detailInfo;
    }

    /**
     * 查询指定业务类型下、已审批业务单据的应付单列表
     */
    private List<ErpFinancePayableDO> getApprovedPayableList(Integer bizType, Collection<Long> bizIds) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyList();
        }
        return financePayableService.getPayableListByBizTypeAndBizIds(bizType, bizIds);
    }

    /**
     * 构建应付单 VO 列表
     */
    private List<ErpFinancePayableRespVO> buildPayableVOList(List<ErpFinancePayableDO> list,
                                                             Map<Long, ErpSupplierDO> supplierMap,
                                                             Map<Long, String> paymentNoMap) {
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        return BeanUtils.toBean(list, ErpFinancePayableRespVO.class, payable -> {
            MapUtils.findAndThen(supplierMap, payable.getSupplierId(),
                    supplier -> payable.setSupplierName(supplier.getName()));
            payable.setPaymentNo(paymentNoMap.get(payable.getPaymentId()));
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

    @Override
    public ErpPurchaseOrderDO validatePurchaseOrder(Long id) {
        ErpPurchaseOrderDO purchaseOrder = validatePurchaseOrderExists(id);
        if (ObjectUtil.notEqual(purchaseOrder.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_ORDER_NOT_APPROVE);
        }
        return purchaseOrder;
    }

    @Override
    public PageResult<ErpPurchaseOrderDO> getPurchaseOrderPage(ErpPurchaseOrderPageReqVO pageReqVO) {
        return purchaseOrderMapper.selectPage(pageReqVO);
    }

    // ==================== 订单项 ====================

    @Override
    public List<ErpPurchaseOrderItemDO> getPurchaseOrderItemListByOrderId(Long orderId) {
        return purchaseOrderItemMapper.selectListByOrderId(orderId);
    }

    @Override
    public List<ErpPurchaseOrderItemDO> getPurchaseOrderItemListByOrderIds(Collection<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyList();
        }
        return purchaseOrderItemMapper.selectListByOrderIds(orderIds);
    }

}
