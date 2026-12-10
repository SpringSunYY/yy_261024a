package com.lz.module.erp.service.purchase;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableRespVO;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInDetailInfoRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInPageReqVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInRespVO;
import com.lz.module.erp.controller.admin.purchase.vo.in.ErpPurchaseInSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseInItemDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpPurchaseOrderDO;
import com.lz.module.erp.dal.dataobject.purchase.ErpSupplierDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseInItemMapper;
import com.lz.module.erp.dal.mysql.purchase.ErpPurchaseInMapper;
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
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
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
 * ERP 采购入库 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpPurchaseInServiceImpl implements ErpPurchaseInService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private ErpPurchaseInMapper purchaseInMapper;
    @Resource
    private ErpAuditService auditService;
    @Resource
    private ErpPurchaseInItemMapper purchaseInItemMapper;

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
    @Lazy // 延迟加载，避免循环依赖（应付单依赖采购入库单）
    private ErpFinancePayableService financePayableService;
    @Resource
    private ErpStockRecordService stockRecordService;

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private ErpSupplierService supplierService;
    @Resource
    private ErpStockService stockService;
    @Resource
    @Lazy
    private ErpFinancePaymentService financePaymentService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPurchaseIn(ErpPurchaseInSaveReqVO createReqVO) {
        // 1.1 校验采购订单已审核
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderService.validatePurchaseOrder(createReqVO.getOrderId());
        // 1.2 校验入库项的有效性
        List<ErpPurchaseInItemDO> purchaseInItems = validatePurchaseInItems(createReqVO.getItems());
        // 1.3 校验结算账户
        accountService.validateAccount(createReqVO.getAccountId());
        // 1.4 生成入库单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.PURCHASE_IN_NO_PREFIX);
        if (purchaseInMapper.selectByNo(no) != null) {
            throw exception(PURCHASE_IN_NO_EXISTS);
        }

        // 2.1 插入入库
        ErpPurchaseInDO purchaseIn = BeanUtils.toBean(createReqVO, ErpPurchaseInDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()))
                .setOrderNo(purchaseOrder.getNo()).setSupplierId(purchaseOrder.getSupplierId());
        calculateTotalPrice(purchaseIn, purchaseInItems);
        purchaseInMapper.insert(purchaseIn);
        // 2.2 插入入库项
        purchaseInItems.forEach(o -> o.setInId(purchaseIn.getId()));
        purchaseInItemMapper.insertBatch(purchaseInItems);

        // 3. 更新采购订单的入库数量
        updatePurchaseOrderInCount(createReqVO.getOrderId());
        return purchaseIn.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseIn(ErpPurchaseInSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpPurchaseInDO purchaseIn = validatePurchaseInExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseIn.getStatus())) {
            throw exception(PURCHASE_IN_UPDATE_FAIL_APPROVE, purchaseIn.getNo());
        }
        // 1.2 校验采购订单已审核
        ErpPurchaseOrderDO purchaseOrder = purchaseOrderService.validatePurchaseOrder(updateReqVO.getOrderId());
        // 1.3 校验结算账户
        accountService.validateAccount(updateReqVO.getAccountId());
        // 1.4 校验订单项的有效性
        List<ErpPurchaseInItemDO> purchaseInItems = validatePurchaseInItems(updateReqVO.getItems());

        // 2.1 更新入库
        ErpPurchaseInDO updateObj = BeanUtils.toBean(updateReqVO, ErpPurchaseInDO.class)
                .setOrderNo(purchaseOrder.getNo()).setSupplierId(purchaseOrder.getSupplierId());
        calculateTotalPrice(updateObj, purchaseInItems);
        purchaseInMapper.updateById(updateObj);
        // 2.2 更新入库项
        updatePurchaseInItemList(updateReqVO.getId(), purchaseInItems);

        // 3.1 更新采购订单的入库数量
        updatePurchaseOrderInCount(updateObj.getOrderId());
        // 3.2 注意：如果采购订单编号变更了，需要更新“老”采购订单的入库数量
        if (ObjectUtil.notEqual(purchaseIn.getOrderId(), updateObj.getOrderId())) {
            updatePurchaseOrderInCount(purchaseIn.getOrderId());
        }
    }

    private void calculateTotalPrice(ErpPurchaseInDO purchaseIn, List<ErpPurchaseInItemDO> purchaseInItems) {
        purchaseIn.setTotalCount(getSumValue(purchaseInItems, ErpPurchaseInItemDO::getCount, BigDecimal::add));
        purchaseIn.setTotalProductPrice(getSumValue(purchaseInItems, ErpPurchaseInItemDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseIn.setTotalTaxPrice(getSumValue(purchaseInItems, ErpPurchaseInItemDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        purchaseIn.setTotalPrice(purchaseIn.getTotalProductPrice().add(purchaseIn.getTotalTaxPrice()));
        // 计算优惠价格
        if (purchaseIn.getDiscountPercent() == null) {
            purchaseIn.setDiscountPercent(BigDecimal.ZERO);
        }
        purchaseIn.setDiscountPrice(MoneyUtils.priceMultiplyPercent(purchaseIn.getTotalPrice(), purchaseIn.getDiscountPercent()));
        purchaseIn.setTotalPrice(purchaseIn.getTotalPrice().subtract(purchaseIn.getDiscountPrice()).add(purchaseIn.getOtherPrice()));
        // 重算未付金额 = 合计金额 - 已付金额
        purchaseIn.setUnPaymentPrice(calculateUnPrice(purchaseIn.getTotalPrice(), purchaseIn.getPaymentPrice()));
    }

    private void updatePurchaseOrderInCount(Long orderId) {
        // 1.1 查询采购订单对应的采购入库单列表
        List<ErpPurchaseInDO> purchaseIns = purchaseInMapper.selectListByOrderId(orderId);
        // 1.2 查询对应的采购订单项的入库数量
        Map<Long, BigDecimal> returnCountMap = purchaseInItemMapper.selectOrderItemCountSumMapByInIds(
                convertList(purchaseIns, ErpPurchaseInDO::getId));
        // 2. 更新采购订单的入库数量
        purchaseOrderService.updatePurchaseOrderInCount(orderId, returnCountMap);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPurchaseInAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpPurchaseInDO biz = validatePurchaseInExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(PURCHASE_IN_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.PURCHASE_IN, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = auditService.appendProcessInstance(biz.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.PURCHASE_IN);
        purchaseInMapper.updateById(new ErpPurchaseInDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelPurchaseInAudit(Long id) {
        // 1.1 校验存在
        ErpPurchaseInDO biz = validatePurchaseInExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(biz.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(biz.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_IN_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        updatePurchaseInStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseInAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpPurchaseInDO biz = validatePurchaseInExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(biz.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（变更库存等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updatePurchaseInStatus(id, auditStatus);
            purchaseInMapper.updateById(new ErpPurchaseInDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 审批通过后，自动生成应付单
            //     注意：反审批时已经把应付单删除了，所以这里无条件重新创建即可，
            //          不需要判断是不是第一次审批
            financePayableService.createByPurchaseIn(id);
            // 1.3.2 重新分摊订单上的定金：新入库单加入后，
            //        后续入库单的定金分摊金额需要相应调整
            financePayableService.refreshPurchaseInPayablePrice(biz.getOrderId());
            return;
        }
        // 1.4 其他结果：仅更新状态
        purchaseInMapper.updateById(new ErpPurchaseInDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePurchaseInStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpPurchaseInDO purchaseIn = validatePurchaseInExists(id);
        // 1.2 校验状态
        if (purchaseIn.getStatus().equals(status)) {
            throw exception(approve ? PURCHASE_IN_APPROVE_FAIL : PURCHASE_IN_PROCESS_FAIL);
        }
        // 1.3 校验已付款
        //     注意：已付金额里包含了「定金抵扣」的部分，
        //          所以不能用「已付金额 > 0」来判断有没有付过款，
        //          而是要看有没有真正核销过的现金付款
        if (!approve && financePayableService.getVerifiedCashPaid(
                ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), id)
                .compareTo(BigDecimal.ZERO) > 0) {
            throw exception(PURCHASE_IN_PROCESS_FAIL_EXISTS_PAYMENT);
        }

        // 2. 更新状态
        int updateCount = purchaseInMapper.updateByIdAndStatus(id, purchaseIn.getStatus(),
                new ErpPurchaseInDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? PURCHASE_IN_APPROVE_FAIL : PURCHASE_IN_PROCESS_FAIL);
        }

        // 3. 变更库存
        List<ErpPurchaseInItemDO> purchaseInItems = purchaseInItemMapper.selectListByInId(id);
        Integer bizType = approve ? ErpStockRecordBizTypeEnum.PURCHASE_IN.getType()
                : ErpStockRecordBizTypeEnum.PURCHASE_IN_CANCEL.getType();
        purchaseInItems.forEach(purchaseInItem -> {
            BigDecimal count = approve ? purchaseInItem.getCount() : purchaseInItem.getCount().negate();
            stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                    purchaseInItem.getProductId(), purchaseInItem.getWarehouseId(), count,
                    bizType, purchaseInItem.getInId(), purchaseInItem.getId(), purchaseIn.getNo()));
        });

        // 4. 反审批：删除审批通过时生成的应付单，并重新分摊订单上的定金
        //    注意：审批通过时是先生成应付单，这里再删除，保证反审批后金额回滚
        if (!approve) {
            financePayableService.deleteByPurchaseIn(id);
            financePayableService.refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
        }
    }

    @Override
    public void updatePurchaseInPaymentPrice(Long id, BigDecimal paymentPrice) {
        ErpPurchaseInDO purchaseIn = purchaseInMapper.selectById(id);
        if (purchaseIn.getPaymentPrice().equals(paymentPrice)) {
            return;
        }
        if (paymentPrice.compareTo(purchaseIn.getTotalPrice()) > 0) {
            throw exception(PURCHASE_IN_FAIL_PAYMENT_PRICE_EXCEED, paymentPrice, purchaseIn.getTotalPrice());
        }
        purchaseInMapper.updateById(new ErpPurchaseInDO().setId(id).setPaymentPrice(paymentPrice)
                .setUnPaymentPrice(calculateUnPrice(purchaseIn.getTotalPrice(), paymentPrice)));
    }

    /**
     * 计算未结算金额 = 合计金额 - 已结算金额
     */
    private static BigDecimal calculateUnPrice(BigDecimal totalPrice, BigDecimal paidPrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal paid = paidPrice == null ? BigDecimal.ZERO : paidPrice;
        return total.subtract(paid);
    }

    private List<ErpPurchaseInItemDO> validatePurchaseInItems(List<ErpPurchaseInSaveReqVO.Item> list) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(list, ErpPurchaseInSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpPurchaseInItemDO 列表
        return convertList(list, o -> BeanUtils.toBean(o, ErpPurchaseInItemDO.class, item -> {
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

    private void updatePurchaseInItemList(Long id, List<ErpPurchaseInItemDO> newList) {
        // 第一步，对比新老数据，获得添加、修改、删除的列表
        List<ErpPurchaseInItemDO> oldList = purchaseInItemMapper.selectListByInId(id);
        List<List<ErpPurchaseInItemDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setInId(id));
            purchaseInItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            purchaseInItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            purchaseInItemMapper.deleteByIds(convertList(diffList.get(2), ErpPurchaseInItemDO::getId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePurchaseIn(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpPurchaseInDO> purchaseIns = purchaseInMapper.selectByIds(ids);
        if (CollUtil.isEmpty(purchaseIns)) {
            return;
        }
        purchaseIns.forEach(purchaseIn -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(purchaseIn.getStatus())) {
                throw exception(PURCHASE_IN_DELETE_FAIL_APPROVE, purchaseIn.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        purchaseIns.forEach(purchaseIn -> {
            // 2.1 删除自动生成的应付单（未审批的入库单不会有已核销的应付单）
            financePayableService.deleteByPurchaseIn(purchaseIn.getId());
            // 2.2 删除订单
            purchaseInMapper.deleteById(purchaseIn.getId());
            // 2.3 删除订单项
            purchaseInItemMapper.deleteByInId(purchaseIn.getId());

            // 2.4 更新采购订单的入库数量
            updatePurchaseOrderInCount(purchaseIn.getOrderId());
            // 2.5 重新分摊订单上的定金
            financePayableService.refreshPurchaseInPayablePrice(purchaseIn.getOrderId());
        });

    }

    private ErpPurchaseInDO validatePurchaseInExists(Long id) {
        ErpPurchaseInDO purchaseIn = purchaseInMapper.selectById(id);
        if (purchaseIn == null) {
            throw exception(PURCHASE_IN_NOT_EXISTS);
        }
        return purchaseIn;
    }

    @Override
    public ErpPurchaseInDO getPurchaseIn(Long id) {
        return purchaseInMapper.selectById(id);
    }

    @Override
    public List<ErpPurchaseInDO> getPurchaseInListByOrderIds(Collection<Long> orderIds) {
        return purchaseInMapper.selectListByOrderIds(orderIds);
    }

    @Override
    public ErpPurchaseInDetailInfoRespVO getPurchaseInDetailInfo(Long id) {
        // 1. 入库单本身（无论是否审批通过都要返回）
        ErpPurchaseInDO purchaseIn = purchaseInMapper.selectById(id);
        ErpPurchaseInDetailInfoRespVO detailInfo = new ErpPurchaseInDetailInfoRespVO();
        if (purchaseIn == null) {
            return detailInfo;
        }
        // 2. 入库项
        List<ErpPurchaseInItemDO> purchaseInItemList = purchaseInItemMapper.selectListByInId(id);
        // 3. 应付单列表（未审批通过或无应付单查询权限时不查询）
        boolean canQueryPayable = Objects.equals(purchaseIn.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())
                && securityFrameworkService.hasPermission(ErpPermissionConstants.FINANCE_PAYABLE_QUERY);
        List<ErpFinancePayableDO> payableList = canQueryPayable
                ? financePayableService.getPayableListByBizTypeAndBizIds(
                        ErpFinancePayableBizTypeEnum.PAYABLE_BIZ_TYPE_2.getStatus(), Collections.singleton(id))
                : Collections.emptyList();
        // 4. 统一批量查询：产品、库存、供应商（入库单+应付单）、付款单号只查一次
        Set<Long> productIds = convertSet(purchaseInItemList, ErpPurchaseInItemDO::getProductId);
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(productIds);
        Map<String, ErpStockDO> stockMap = stockService.getStockMapByProductIds(productIds);
        Set<Long> supplierIds = new HashSet<>();
        supplierIds.add(purchaseIn.getSupplierId());
        supplierIds.addAll(convertSet(payableList, ErpFinancePayableDO::getSupplierId));
        Map<Long, ErpSupplierDO> supplierMap = supplierService.getSupplierMap(supplierIds);
        Map<Long, String> paymentNoMap = financePaymentService.getFinancePaymentNoMap(
                convertSet(payableList, ErpFinancePayableDO::getPaymentId));
        Long creatorUserId = parseUserId(purchaseIn.getCreator());
        Map<Long, AdminUserRespDTO> userMap = creatorUserId != null
                ? adminUserApi.getUserMap(Collections.singleton(creatorUserId)) : Collections.emptyMap();
        // 5. 组装入库单与应付单
        detailInfo.setIn(BeanUtils.toBean(purchaseIn, ErpPurchaseInRespVO.class, vo -> {
            MapUtils.findAndThen(supplierMap, purchaseIn.getSupplierId(), s -> vo.setSupplierName(s.getName()));
            MapUtils.findAndThen(userMap, creatorUserId, u -> vo.setCreatorName(u.getNickname()));
            vo.setItems(BeanUtils.toBean(purchaseInItemList, ErpPurchaseInRespVO.Item.class, item -> {
                ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                MapUtils.findAndThen(productMap, item.getProductId(), product -> item.setProductName(product.getName())
                        .setProductBarCode(product.getBarCode()).setProductUnitName(product.getUnitName()));
            }));
            vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpPurchaseInRespVO.Item::getProductName));
        }));
        detailInfo.setPayableList(BeanUtils.toBean(payableList, ErpFinancePayableRespVO.class, payable -> {
            MapUtils.findAndThen(supplierMap, payable.getSupplierId(),
                    supplier -> payable.setSupplierName(supplier.getName()));
            payable.setPaymentNo(paymentNoMap.get(payable.getPaymentId()));
        }));
        return detailInfo;
    }

    private Long parseUserId(String creator) {
        if (creator == null || !creator.matches("\\d+")) {
            return null;
        }
        return Long.parseLong(creator);
    }

    @Override
    public ErpPurchaseInDO validatePurchaseIn(Long id) {
        ErpPurchaseInDO purchaseIn = validatePurchaseInExists(id);
        if (ObjectUtil.notEqual(purchaseIn.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(PURCHASE_IN_NOT_APPROVE);
        }
        return purchaseIn;
    }

    @Override
    public PageResult<ErpPurchaseInDO> getPurchaseInPage(ErpPurchaseInPageReqVO pageReqVO) {
        return purchaseInMapper.selectPage(pageReqVO);
    }

    // ==================== 采购入库项 ====================

    @Override
    public List<ErpPurchaseInItemDO> getPurchaseInItemListByInId(Long inId) {
        return purchaseInItemMapper.selectListByInId(inId);
    }

    @Override
    public List<ErpPurchaseInItemDO> getPurchaseInItemListByInIds(Collection<Long> inIds) {
        if (CollUtil.isEmpty(inIds)) {
            return Collections.emptyList();
        }
        return purchaseInItemMapper.selectListByInIds(inIds);
    }

}
