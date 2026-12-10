package com.lz.module.erp.service.purchase;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.returns.ErpPurchaseReturnSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseReturnItemDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseReturnItemMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseReturnMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.enums.finance.ErpFinancePayableBizTypeEnum;
import com.lz.module.erp.enums.stock.ErpStockRecordBizTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinancePayableService;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.erp.service.purchase.ErpSupplierService;
import com.lz.module.erp.service.stock.ErpStockRecordService;
import com.lz.module.erp.service.stock.ErpStockService;
import com.lz.module.erp.service.stock.bo.ErpStockRecordCreateReqBO;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

// TODO YY：记录操作日志

/**
 * ERP 采购退货 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpPurchaseReturnServiceImpl implements ErpPurchaseReturnService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private ErpPurchaseReturnMapper purchaseReturnMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpPurchaseReturnItemMapper purchaseReturnItemMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpProductService productService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpPurchaseOrderService purchaseOrderService;
    @Resource
    private ErpAccountService accountService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖（应付单依赖采购退货单）
    private ErpFinancePayableService financePayableService;
    @Resource
    private ErpStockRecordService stockRecordService;
    @Resource
    private ErpSupplierService supplierService;
    @Resource
    private ErpStockService stockService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpFinancePaymentService financePaymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPurchaseReturn(ErpPurchaseReturnSaveReqVO createReqVO) {
        // 1.1 校验采购订单已审核
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderService.validatePurchaseOrder(createReqVO.getOrderId());
        // 1.2 校验退货项的有效性
        List<ErpPurchaseReturnItemDO> purchaseReturnItems = validatePurchaseReturnItems(createReqVO.getItems());
        // 1.3 校验结算账户
        accountService.validateAccount(createReqVO.getAccountId());
        // 1.4 生成退货单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.PURCHASE_RETURN_NO_PREFIX);
        if (purchaseReturnMapper.selectByNo(no) != null) {
            throw exception(PURCHASE_RETURN_NO_EXISTS);
        }

        // 2.1 插入退货
        ErpPurchaseReturnDO purchaseReturn = BeanUtils.toBean(createReqVO, ErpPurchaseReturnDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()))
                .setOrderNo(purchaseOrder.getNo()).setSupplierId(purchaseOrder.getSupplierId());
        calculateTotalPrice(purchaseReturn, purchaseReturnItems);
        purchaseReturnMapper.insert(purchaseReturn);
        // 2.2 插入退货项
        purchaseReturnItems.forEach(o -> o.setReturnId(purchaseReturn.getId()));
        purchaseReturnItemMapper.insertBatch(purchaseReturnItems);

        // 3. 更新采购订单的退货数量
        updatePurchaseOrderReturnCount(createReqVO.getOrderId());
        return purchaseReturn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseReturn(ErpPurchaseReturnSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpPurchaseReturnDO purchaseReturn = validatePurchaseReturnExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseReturn.getStatus())) {
            throw exception(PURCHASE_RETURN_UPDATE_FAIL_APPROVE, purchaseReturn.getNo());
        }
        // 1.2 校验采购订单已审核
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderService.validatePurchaseOrder(updateReqVO.getOrderId());
        // 1.3 校验结算账户
        accountService.validateAccount(updateReqVO.getAccountId());
        // 1.4 校验订单项的有效性
        List<ErpPurchaseReturnItemDO> purchaseReturnItems = validatePurchaseReturnItems(updateReqVO.getItems());

        // 2.1 更新退货
        ErpPurchaseReturnDO updateObj = BeanUtils.toBean(updateReqVO, ErpPurchaseReturnDO.class)
                .setOrderNo(purchaseOrder.getNo()).setSupplierId(purchaseOrder.getSupplierId());
        calculateTotalPrice(updateObj, purchaseReturnItems);
        purchaseReturnMapper.updateById(updateObj);
        // 2.2 更新退货项
        updatePurchaseReturnItemList(updateReqVO.getId(), purchaseReturnItems);

        // 3.1 更新采购订单的出库数量
        updatePurchaseOrderReturnCount(updateObj.getOrderId());
        // 3.2 注意：如果采购订单编号变更了，需要更新“老”采购订单的出库数量
        if (ObjectUtil.notEqual(purchaseReturn.getOrderId(), updateObj.getOrderId())) {
            updatePurchaseOrderReturnCount(purchaseReturn.getOrderId());
        }
    }

    private void calculateTotalPrice(ErpPurchaseReturnDO purchaseReturn, List<ErpPurchaseReturnItemDO> purchaseReturnItems) {
        purchaseReturn.setTotalCount(getSumValue(purchaseReturnItems, ErpPurchaseReturnItemDO::getCount, BigDecimal::add));
        purchaseReturn.setTotalProductPrice(getSumValue(purchaseReturnItems, ErpPurchaseReturnItemDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseReturn.setTotalTaxPrice(getSumValue(purchaseReturnItems, ErpPurchaseReturnItemDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseReturn.setTotalPrice(purchaseReturn.getTotalProductPrice().add(purchaseReturn.getTotalTaxPrice()));
        // 计算优惠价格
        if (purchaseReturn.getDiscountPercent() == null) {
            purchaseReturn.setDiscountPercent(BigDecimal.ZERO);
        }
        purchaseReturn.setDiscountPrice(MoneyUtils.priceMultiplyPercent(purchaseReturn.getTotalPrice(), purchaseReturn.getDiscountPercent()));
        purchaseReturn.setTotalPrice(purchaseReturn.getTotalPrice().subtract(purchaseReturn.getDiscountPrice()).add(purchaseReturn.getOtherPrice()));
        // 重算未退金额 = 合计金额 - 已退金额
        purchaseReturn.setUnRefundPrice(calculateUnPrice(purchaseReturn.getTotalPrice(), purchaseReturn.getRefundPrice()));
    }

    private void updatePurchaseOrderReturnCount(Long orderId) {
        // 1.1 查询采购订单对应的采购出库单列表
        List<ErpPurchaseReturnDO> purchaseReturns = purchaseReturnMapper.selectListByOrderId(orderId);
        // 1.2 查询对应的采购订单项的退货数量
        Map<Long, BigDecimal> returnCountMap = purchaseReturnItemMapper.selectOrderItemCountSumMapByReturnIds(
                convertList(purchaseReturns, ErpPurchaseReturnDO::getId));
        // 2. 更新采购订单的出库数量
        purchaseOrderService.updatePurchaseOrderReturnCount(orderId, returnCountMap);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPurchaseReturnAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpPurchaseReturnDO biz = validatePurchaseReturnExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(PURCHASE_RETURN_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.PURCHASE_RETURN, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.PURCHASE_RETURN);
        purchaseReturnMapper.updateById(new ErpPurchaseReturnDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPurchaseReturnAudit(Long id) {
        // 1.1 校验存在
        ErpPurchaseReturnDO biz = validatePurchaseReturnExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_RETURN_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        updatePurchaseReturnStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseReturnAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpPurchaseReturnDO biz = validatePurchaseReturnExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（变更库存等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updatePurchaseReturnStatus(id, auditStatus);
            purchaseReturnMapper.updateById(new ErpPurchaseReturnDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 审批通过后，自动生成应付单（退款，金额为负）
            //     注意：反审批时已经把应付单删除了，所以这里无条件重新创建即可，
            //          不需要判断是不是第一次审批
            financePayableService.createByPurchaseReturn(id);
            return;
        }
        // 1.4 其他结果：仅更新状态
        purchaseReturnMapper.updateById(new ErpPurchaseReturnDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseReturnStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpPurchaseReturnDO purchaseReturn = validatePurchaseReturnExists(id);
        // 1.2 校验状态
        if (purchaseReturn.getStatus().equals(status)) {
            throw exception(approve ? PURCHASE_RETURN_APPROVE_FAIL : PURCHASE_RETURN_PROCESS_FAIL);
        }
        // 1.3 校验已退款
        if (!approve && purchaseReturn.getRefundPrice().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PURCHASE_RETURN_PROCESS_FAIL_EXISTS_REFUND);
        }

        // 2. 更新状态
        int updateCount = purchaseReturnMapper.updateByIdAndStatus(id, purchaseReturn.getStatus(),
                new ErpPurchaseReturnDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? PURCHASE_RETURN_APPROVE_FAIL : PURCHASE_RETURN_PROCESS_FAIL);
        }

        // 3. 变更库存
        List<ErpPurchaseReturnItemDO> purchaseReturnItems = purchaseReturnItemMapper.selectListByReturnId(id);
        Integer bizType = approve ? ErpStockRecordBizTypeEnum.PURCHASE_RETURN.getType()
                : ErpStockRecordBizTypeEnum.PURCHASE_RETURN_CANCEL.getType();
        purchaseReturnItems.forEach(purchaseReturnItem -> {
            BigDecimal count = approve ? purchaseReturnItem.getCount().negate() : purchaseReturnItem.getCount();
            stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                    purchaseReturnItem.getProductId(), purchaseReturnItem.getWarehouseId(), count,
                    bizType, purchaseReturnItem.getReturnId(), purchaseReturnItem.getId(), purchaseReturn.getNo()));
        });
        // 4. 反审批：直接删除审批通过时生成的应付单（退款）
        //    注意：审批通过时会无条件重新创建，所以这里删除即可，不需要判断是不是第一次审批
        if (!approve) {
            financePayableService.deleteByPurchaseReturn(id);
        }
    }

    @Override
    public void updatePurchaseReturnRefundPrice(Long id, BigDecimal refundPrice) {
        ErpPurchaseReturnDO purchaseReturn = purchaseReturnMapper.selectById(id);
        if (purchaseReturn.getRefundPrice().equals(refundPrice)) {
            return;
        }
        if (refundPrice.compareTo(purchaseReturn.getTotalPrice()) > 0) {
            throw exception(PURCHASE_RETURN_FAIL_REFUND_PRICE_EXCEED, refundPrice, purchaseReturn.getTotalPrice());
        }
        purchaseReturnMapper.updateById(new ErpPurchaseReturnDO().setId(id).setRefundPrice(refundPrice)
                .setUnRefundPrice(calculateUnPrice(purchaseReturn.getTotalPrice(), refundPrice)));
    }

    /**
     * 计算未结算金额 = 合计金额 - 已结算金额
     */
    private static BigDecimal calculateUnPrice(BigDecimal totalPrice, BigDecimal paidPrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal paid = paidPrice == null ? BigDecimal.ZERO : paidPrice;
        return total.subtract(paid);
    }

    private List<ErpPurchaseReturnItemDO> validatePurchaseReturnItems(List<ErpPurchaseReturnSaveReqVO.Item> list) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(list, ErpPurchaseReturnSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpPurchaseReturnItemDO 列表
        return convertList(list, o -> BeanUtils.toBean(o, ErpPurchaseReturnItemDO.class, item -> {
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

    private void updatePurchaseReturnItemList(Long id, List<ErpPurchaseReturnItemDO> newList) {
        // 第一步，对比新老数据，获得添加、修改、删除的列表
        List<ErpPurchaseReturnItemDO> oldList = purchaseReturnItemMapper.selectListByReturnId(id);
        List<List<ErpPurchaseReturnItemDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setReturnId(id));
            purchaseReturnItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            purchaseReturnItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            purchaseReturnItemMapper.deleteByIds(convertList(diffList.get(2), ErpPurchaseReturnItemDO::getId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePurchaseReturn(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpPurchaseReturnDO> purchaseReturns = purchaseReturnMapper.selectByIds(ids);
        if (CollUtil.isEmpty(purchaseReturns)) {
            return;
        }
        purchaseReturns.forEach(purchaseReturn -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseReturn.getStatus())) {
                throw exception(PURCHASE_RETURN_DELETE_FAIL_APPROVE, purchaseReturn.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        purchaseReturns.forEach(purchaseReturn -> {
            // 2.1 删除自动生成的应付单（未审批的退货单不会有已核销的应付单）
            financePayableService.deleteByPurchaseReturn(purchaseReturn.getId());
            // 2.2 删除订单
            purchaseReturnMapper.deleteById(purchaseReturn.getId());
            // 2.3 删除订单项
            purchaseReturnItemMapper.deleteByReturnId(purchaseReturn.getId());

            // 2.4 更新采购订单的出库数量
            updatePurchaseOrderReturnCount(purchaseReturn.getOrderId());
        });

    }

    private ErpPurchaseReturnDO validatePurchaseReturnExists(Long id) {
        ErpPurchaseReturnDO purchaseReturn = purchaseReturnMapper.selectById(id);
        if (purchaseReturn == null) {
            throw exception(PURCHASE_RETURN_NOT_EXISTS);
        }
        return purchaseReturn;
    }

    @Override
    public ErpPurchaseReturnDO getPurchaseReturn(Long id) {
        return purchaseReturnMapper.selectById(id);
    }

    @Override
    public List<ErpPurchaseReturnDO> getPurchaseReturnListByOrderIds(Collection<Long> orderIds) {
        return purchaseReturnMapper.selectListByOrderIds(orderIds);
    }

    @Override
    public ErpPurchaseReturnDetailInfoRespVO getPurchaseReturnDetailInfo(Long id) {
        // 1. 退货单本身（无论是否审批通过都要返回）
        ErpPurchaseReturnDO purchaseReturn = purchaseReturnMapper.selectById(id);
        ErpPurchaseReturnDetailInfoRespVO detailInfo = new ErpPurchaseReturnDetailInfoRespVO();
        if (purchaseReturn == null) {
            return detailInfo;
        }
        // 2. 退货项
        List<ErpPurchaseReturnItemDO> purchaseReturnItemList = purchaseReturnItemMapper.selectListByReturnId(id);
        // 3. 应付单列表（未审批通过或无应付单查询权限时不查询）
        boolean canQueryPayable = Objects.equals(purchaseReturn.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())
                && securityFrameworkService.hasPermission(ErpPermissionConstants.FINANCE_PAYABLE_QUERY);
        List<ErpFinancePayableDO> payableList = canQueryPayable
                ? financePayableService.getPayableListByBizTypeAndBizIds(
                        ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_3.getStatus(), Collections.singleton(id))
                : Collections.emptyList();
        // 4. 统一批量查询：产品、库存、供应商（退货单+应付单）、付款单号只查一次
        Set<Long> productIds = convertSet(purchaseReturnItemList, ErpPurchaseReturnItemDO::getProductId);
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(productIds);
        Map<String, ErpStockDO> stockMap = stockService.getStockMapByProductIds(productIds);
        Set<Long> supplierIds = new HashSet<>();
        supplierIds.add(purchaseReturn.getSupplierId());
        supplierIds.addAll(convertSet(payableList, ErpFinancePayableDO::getSupplierId));
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(supplierIds);
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(payableList, ErpFinancePayableDO::getPaymentId));
        // 5. 组装退货单与应付单
        detailInfo.setPurchaseReturn(BeanUtils.toBean(purchaseReturn, ErpPurchaseReturnRespVO.class, vo -> {
            MapUtils.findAndThen(supplierMap, purchaseReturn.getSupplierId(), s -> vo.setSupplierName(s.getName()));
            vo.setItems(BeanUtils.toBean(purchaseReturnItemList, ErpPurchaseReturnRespVO.Item.class, item -> {
                ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                MapUtils.findAndThen(productMap, item.getProductId(), product -> item.setProductName(product.getName())
                        .setProductBarCode(product.getBarCode()).setProductUnitName(product.getUnitName()));
            }));
            vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpPurchaseReturnRespVO.Item::getProductName));
        }));
        detailInfo.setPayableList(BeanUtils.toBean(payableList, ErpFinancePayableRespVO.class, payable -> {
            MapUtils.findAndThen(supplierMap, payable.getSupplierId(),
                    supplier -> payable.setSupplierName(supplier.getName()));
            payable.setPaymentNo(paymentNoMap.get(payable.getPaymentId()));
        }));
        return detailInfo;
    }

    @Override
    public ErpPurchaseReturnDO validatePurchaseReturn(Long id) {
        ErpPurchaseReturnDO purchaseReturn = getPurchaseReturn(id);
        if (ObjectUtil.notEqual(purchaseReturn.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_RETURN_NOT_APPROVE);
        }
        return purchaseReturn;
    }

    @Override
    public PageResult<ErpPurchaseReturnDO> getPurchaseReturnPage(ErpPurchaseReturnPageReqVO pageReqVO) {
        return purchaseReturnMapper.selectPage(pageReqVO);
    }

    // ==================== 采购退货项 ====================

    @Override
    public List<ErpPurchaseReturnItemDO> getPurchaseReturnItemListByReturnId(Long returnId) {
        return purchaseReturnItemMapper.selectListByReturnId(returnId);
    }

    @Override
    public List<ErpPurchaseReturnItemDO> getPurchaseReturnItemListByReturnIds(Collection<Long> returnIds) {
        if (CollUtil.isEmpty(returnIds)) {
            return Collections.emptyList();
        }
        return purchaseReturnItemMapper.selectListByReturnIds(returnIds);
    }

}
