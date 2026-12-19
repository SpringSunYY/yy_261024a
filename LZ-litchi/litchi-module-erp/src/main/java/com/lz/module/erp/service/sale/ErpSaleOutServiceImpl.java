package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.collection.MapUtils;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.service.SecurityFrameworkService;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableRespVO;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutRespVO;
import com.lz.module.erp.controller.admin.sale.vo.out.ErpSaleOutSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOutItemDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutItemMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOutMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.enums.finance.ErpFinanceReceivableBizTypeEnum;
import com.lz.module.erp.enums.stock.ErpStockRecordBizTypeEnum;
import com.lz.module.erp.enums.ErpPermissionConstants;
import com.lz.module.erp.service.audit.ErpAuditService;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;
import com.lz.module.erp.service.product.ErpProductService;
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
 * ERP 销售出库 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpSaleOutServiceImpl implements ErpSaleOutService {

    @Resource
    private SecurityFrameworkService securityFrameworkService;

    @Resource
    private ErpSaleOutMapper saleOutMapper;
    @Resource
    private ErpSaleOutItemMapper saleOutItemMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpProductService productService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpSaleOrderService saleOrderService;
    @Resource
    private ErpAccountService accountService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖（应收单依赖销售出库单）
    private ErpFinanceReceivableService financeReceivableService;
    @Resource
    private ErpStockRecordService stockRecordService;

    @Resource
    private ErpAuditService auditService;

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpStockService stockService;
    @Resource
    @Lazy
    private ErpFinanceReceiptService financeReceiptService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleOut(ErpSaleOutSaveReqVO createReqVO) {
        // 1.1 校验销售订单已审核
        ErpSaleOrderDO saleOrder = saleOrderService.validateSaleOrder(createReqVO.getOrderId());
        // 1.2 校验出库项的有效性
        List<ErpSaleOutItemDO> saleOutItems = validateSaleOutItems(createReqVO.getItems());
        // 1.3 校验结算账户
        accountService.validateAccount(createReqVO.getAccountId());
        // 1.4 校验销售人员
        if (createReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(createReqVO.getSaleUserId());
        }
        // 1.5 生成出库单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.SALE_OUT_NO_PREFIX);
        if (saleOutMapper.selectByNo(no) != null) {
            throw exception(SALE_OUT_NO_EXISTS);
        }

        // 2.1 插入出库
        ErpSaleOutDO saleOut = BeanUtils.toBean(createReqVO, ErpSaleOutDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()))
                .setOrderNo(saleOrder.getNo()).setCustomerId(saleOrder.getCustomerId());
        calculateTotalPrice(saleOut, saleOutItems);
        saleOutMapper.insert(saleOut);
        // 2.2 插入出库项
        saleOutItems.forEach(o -> o.setOutId(saleOut.getId()));
        saleOutItemMapper.insertBatch(saleOutItems);

        // 3. 更新销售订单的出库数量
        updateSaleOrderOutCount(createReqVO.getOrderId());
        return saleOut.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOut(ErpSaleOutSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpSaleOutDO saleOut = validateSaleOutExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOut.getStatus())) {
            throw exception(SALE_OUT_UPDATE_FAIL_APPROVE, saleOut.getNo());
        }
        // 1.2 校验销售订单已审核
        ErpSaleOrderDO saleOrder = saleOrderService.validateSaleOrder(updateReqVO.getOrderId());
        // 1.3 校验结算账户
        accountService.validateAccount(updateReqVO.getAccountId());
        // 1.4 校验销售人员
        if (updateReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(updateReqVO.getSaleUserId());
        }
        // 1.5 校验订单项的有效性
        List<ErpSaleOutItemDO> saleOutItems = validateSaleOutItems(updateReqVO.getItems());

        // 2.1 更新出库
        ErpSaleOutDO updateObj = BeanUtils.toBean(updateReqVO, ErpSaleOutDO.class)
                .setOrderNo(saleOrder.getNo()).setCustomerId(saleOrder.getCustomerId());
        calculateTotalPrice(updateObj, saleOutItems);
        saleOutMapper.updateById(updateObj);
        // 2.2 更新出库项
        updateSaleOutItemList(updateReqVO.getId(), saleOutItems);

        // 3.1 更新销售订单的出库数量
        updateSaleOrderOutCount(updateObj.getOrderId());
        // 3.2 注意：如果销售订单编号变更了，需要更新“老”销售订单的出库数量
        if (ObjectUtil.notEqual(saleOut.getOrderId(), updateObj.getOrderId())) {
            updateSaleOrderOutCount(saleOut.getOrderId());
        }
    }

    private void calculateTotalPrice(ErpSaleOutDO saleOut, List<ErpSaleOutItemDO> saleOutItems) {
        saleOut.setTotalCount(getSumValue(saleOutItems, ErpSaleOutItemDO::getCount, BigDecimal::add));
        saleOut.setTotalProductPrice(getSumValue(saleOutItems, ErpSaleOutItemDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOut.setTotalTaxPrice(getSumValue(saleOutItems, ErpSaleOutItemDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOut.setTotalPrice(saleOut.getTotalProductPrice().add(saleOut.getTotalTaxPrice()));
        // 计算优惠价格
        if (saleOut.getDiscountPercent() == null) {
            saleOut.setDiscountPercent(BigDecimal.ZERO);
        }
        saleOut.setDiscountPrice(MoneyUtils.priceMultiplyPercent(saleOut.getTotalPrice(), saleOut.getDiscountPercent()));
        saleOut.setTotalPrice(saleOut.getTotalPrice().subtract(saleOut.getDiscountPrice()).add(saleOut.getOtherPrice()));
        // 重算未收金额 = 合计金额 - 已收金额
        saleOut.setUnReceiptPrice(calculateUnPrice(saleOut.getTotalPrice(), saleOut.getReceiptPrice()));
    }

    private void updateSaleOrderOutCount(Long orderId) {
        // 1.1 查询销售订单对应的销售出库单列表（只统计「已审核」的出库单）
        List<ErpSaleOutDO> saleOuts = saleOutMapper.selectListByOrderIdAndStatus(orderId,
                CommonAuditStatusEnum.APPROVE.getStatus());
        // 1.2 查询对应的销售订单项的出库数量
        Map<Long, BigDecimal> outCountMap = saleOutItemMapper.selectOrderItemCountSumMapByOutIds(
                convertList(saleOuts, ErpSaleOutDO::getId));
        // 2. 更新销售订单的出库数量与出库状态
        saleOrderService.updateSaleOrderOutCount(orderId, outCountMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSaleOutAudit(Long id, Long userId) {
        // 1.1 校验存在
        ErpSaleOutDO saleOut = validateSaleOutExists(id);
        // 1.2 只有未提交状态，才允许提交审批
        if (!Objects.equals(saleOut.getStatus(), CommonAuditStatusEnum.DRAFT.getStatus())
                && !Objects.equals(saleOut.getStatus(), CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(SALE_OUT_PROCESS_FAIL);
        }
        // 2. 创建 BPM 流程实例
        String processInstanceId = auditService.submitAudit(ErpAuditConstants.SALE_OUT, id, userId);
        // 3. 更新状态为「审批中」，并记录流程实例
        String processInstanceRecords = auditService.appendProcessInstance(saleOut.getProcessInstanceRecords(),
                processInstanceId, ErpAuditConstants.SALE_OUT);
        saleOutMapper.updateById(new ErpSaleOutDO().setId(id)
                .setProcessInstanceId(processInstanceId).setProcessInstanceRecords(processInstanceRecords)
                .setStatus(CommonAuditStatusEnum.PROCESS.getStatus()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSaleOutAudit(Long id) {
        // 1.1 校验存在
        ErpSaleOutDO saleOut = validateSaleOutExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(saleOut.getStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(saleOut.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(SALE_OUT_PROCESS_FAIL);
        }
        // 2. 反审批：状态回退到「未提交」，并回滚审批通过时的业务副作用
        //    注意：流程实例历史保留，不删除
        updateSaleOutStatus(id, CommonAuditStatusEnum.DRAFT.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOutStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpSaleOutDO saleOut = validateSaleOutExists(id);
        // 1.2 校验状态
        if (saleOut.getStatus().equals(status)) {
            throw exception(approve ? SALE_OUT_APPROVE_FAIL : SALE_OUT_PROCESS_FAIL);
        }
        // 1.3 校验已收款
        //     注意：已收金额里包含了「定金抵扣」的部分，
        //          所以不能用「已收金额 > 0」来判断有没有收过款，
        //          而是要看有没有真正核销过的现金收款
        if (!approve && financeReceivableService.getVerifiedCashReceived(
                ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), id)
                .compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_OUT_PROCESS_FAIL_EXISTS_RECEIPT);
        }

        // 2. 更新状态
        int updateCount = saleOutMapper.updateByIdAndStatus(id, saleOut.getStatus(),
                new ErpSaleOutDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? SALE_OUT_APPROVE_FAIL : SALE_OUT_PROCESS_FAIL);
        }

        // 3. 变更库存
        List<ErpSaleOutItemDO> saleOutItems = saleOutItemMapper.selectListByOutId(id);
        Integer bizType = approve ? ErpStockRecordBizTypeEnum.SALE_OUT.getType()
                : ErpStockRecordBizTypeEnum.SALE_OUT_CANCEL.getType();
        saleOutItems.forEach(saleOutItem -> {
            BigDecimal count = approve ? saleOutItem.getCount().negate() : saleOutItem.getCount();
            stockRecordService.createStockRecord(new ErpStockRecordCreateReqBO(
                    saleOutItem.getProductId(), saleOutItem.getWarehouseId(), count,
                    bizType, saleOutItem.getOutId(), saleOutItem.getId(), saleOut.getNo()));
        });

        // 4. 更新销售订单项的出库数量与出库状态
        //    注意：出库数量只统计「已审核」的出库单，因此审核、反审核都需要重新计算
        updateSaleOrderOutCount(saleOut.getOrderId());

        // 5. 反审批：删除审批通过时生成的应收单，并重新分摊订单上的定金
        //    注意：审批通过时是先生成应收单，这里再删除，保证反审批后金额回滚
        if (!approve) {
            financeReceivableService.deleteBySaleOut(id);
            financeReceivableService.refreshSaleOutReceivablePrice(saleOut.getOrderId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOutAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpSaleOutDO saleOut = validateSaleOutExists(id);
        // 1.2 更新流程实例历史中的审批结果
        String processInstanceRecords = auditService.updateProcessInstanceStatus(saleOut.getProcessInstanceRecords(),
                processInstanceId, auditStatus);
        // 1.3 审批通过：执行业务副作用（变更库存等）
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateSaleOutStatus(id, auditStatus);
            saleOutMapper.updateById(new ErpSaleOutDO().setId(id).setProcessInstanceRecords(processInstanceRecords));
            // 1.3.1 审批通过后，自动生成应收单
            //     注意：反审批时已经把应收单删除了，所以这里无条件重新创建即可，
            //          不需要判断是不是第一次审批
            financeReceivableService.createBySaleOut(id);
            // 1.3.2 重新分摊订单上的定金：新出库单加入后，
            //        后续出库单的定金分摊金额需要相应调整
            financeReceivableService.refreshSaleOutReceivablePrice(saleOut.getOrderId());
            return;
        }
        // 1.4 其他结果：仅更新状态
        saleOutMapper.updateById(new ErpSaleOutDO().setId(id).setStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));
    }

    @Override
    public void updateSaleInReceiptPrice(Long id, BigDecimal receiptPrice) {
        ErpSaleOutDO saleOut = saleOutMapper.selectById(id);
        if (saleOut.getReceiptPrice().equals(receiptPrice)) {
            return;
        }
        if (receiptPrice.compareTo(saleOut.getTotalPrice()) > 0) {
            throw exception(SALE_OUT_FAIL_RECEIPT_PRICE_EXCEED, receiptPrice,  saleOut.getTotalPrice());
        }
        saleOutMapper.updateById(new ErpSaleOutDO().setId(id).setReceiptPrice(receiptPrice)
                .setUnReceiptPrice(calculateUnPrice(saleOut.getTotalPrice(), receiptPrice)));
    }

    /**
     * 计算未结算金额 = 合计金额 - 已结算金额
     */
    private static BigDecimal calculateUnPrice(BigDecimal totalPrice, BigDecimal paidPrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal paid = paidPrice == null ? BigDecimal.ZERO : paidPrice;
        return total.subtract(paid);
    }

    private List<ErpSaleOutItemDO> validateSaleOutItems(List<ErpSaleOutSaveReqVO.Item> list) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(list, ErpSaleOutSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpSaleOutItemDO 列表
        return convertList(list, o -> BeanUtils.toBean(o, ErpSaleOutItemDO.class, item -> {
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

    private void updateSaleOutItemList(Long id, List<ErpSaleOutItemDO> newList) {
        // 第一步，对比新老数据，获得添加、修改、删除的列表
        List<ErpSaleOutItemDO> oldList = saleOutItemMapper.selectListByOutId(id);
        List<List<ErpSaleOutItemDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setOutId(id));
            saleOutItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            saleOutItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            saleOutItemMapper.deleteByIds(convertList(diffList.get(2), ErpSaleOutItemDO::getId));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSaleOut(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpSaleOutDO> saleOuts = saleOutMapper.selectByIds(ids);
        if (CollUtil.isEmpty(saleOuts)) {
            return;
        }
        saleOuts.forEach(saleOut -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOut.getStatus())) {
                throw exception(SALE_OUT_DELETE_FAIL_APPROVE, saleOut.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        saleOuts.forEach(saleOut -> {
            // 2.1 删除自动生成的应收单（未审批的出库单不会有已核销的应收单）
            financeReceivableService.deleteBySaleOut(saleOut.getId());
            // 2.2 删除订单
            saleOutMapper.deleteById(saleOut.getId());
            // 2.3 删除订单项
            saleOutItemMapper.deleteByOutId(saleOut.getId());

            // 2.4 更新销售订单的出库数量
            updateSaleOrderOutCount(saleOut.getOrderId());
            // 2.5 重新分摊订单上的定金
            financeReceivableService.refreshSaleOutReceivablePrice(saleOut.getOrderId());
        });

    }

    private ErpSaleOutDO validateSaleOutExists(Long id) {
        ErpSaleOutDO saleOut = saleOutMapper.selectById(id);
        if (saleOut == null) {
            throw exception(SALE_OUT_NOT_EXISTS);
        }
        return saleOut;
    }

    @Override
    public ErpSaleOutDO getSaleOut(Long id) {
        return saleOutMapper.selectById(id);
    }

    @Override
    public List<ErpSaleOutDO> getSaleOutListByOrderIds(Collection<Long> orderIds) {
        return saleOutMapper.selectListByOrderIds(orderIds);
    }

    @Override
    public ErpSaleOutDetailInfoRespVO getSaleOutDetailInfo(Long id) {
        // 1. 出库单本身（无论是否审批通过都要返回）
        ErpSaleOutDO saleOut = saleOutMapper.selectById(id);
        ErpSaleOutDetailInfoRespVO detailInfo = new ErpSaleOutDetailInfoRespVO();
        if (saleOut == null) {
            return detailInfo;
        }
        // 2. 出库项
        List<ErpSaleOutItemDO> saleOutItemList = saleOutItemMapper.selectListByOutId(id);
        // 3. 应收单列表（未审批通过或无应收单查询权限时不查询）
        boolean canQueryReceivable = Objects.equals(saleOut.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())
                && securityFrameworkService.hasPermission(ErpPermissionConstants.FINANCE_RECEIVABLE_QUERY);
        List<ErpFinanceReceivableDO> receivableList = canQueryReceivable
                ? financeReceivableService.getReceivableListByBizTypeAndBizIds(
                        ErpFinanceReceivableBizTypeEnum.RECEIVABLE_BIZ_TYPE_2.getStatus(), Collections.singleton(id))
                : Collections.emptyList();
        // 4. 统一批量查询：产品、库存、客户（出库单+应收单）、收款单号只查一次
        Set<Long> productIds = convertSet(saleOutItemList, ErpSaleOutItemDO::getProductId);
        Map<Long, ErpProductRespVO> productMap = productService.getProductVOMap(productIds);
        Map<String, ErpStockDO> stockMap = stockService.getStockMapByProductIds(productIds);
        Set<Long> customerIds = new HashSet<>();
        customerIds.add(saleOut.getCustomerId());
        customerIds.addAll(convertSet(receivableList, ErpFinanceReceivableDO::getCustomerId));
        Map<Long, CrmCustomerCommonVO> customerMap = crmCustomerApi.getCustomerMap(customerIds);
        Map<Long, AdminUserRespDTO> userMap = saleOut.getSaleUserId() == null ? Collections.emptyMap()
                : adminUserApi.getUserMap(Collections.singleton(saleOut.getSaleUserId()));
        Map<Long, String> receiptNoMap = financeReceiptService.getFinanceReceiptNoMap(
                convertSet(receivableList, ErpFinanceReceivableDO::getReceiptId));
        // 5. 组装出库单与应收单
        detailInfo.setOut(BeanUtils.toBean(saleOut, ErpSaleOutRespVO.class, vo -> {
            MapUtils.findAndThen(customerMap, saleOut.getCustomerId(), c -> vo.setCustomerName(c.getName()));
            MapUtils.findAndThen(userMap, saleOut.getSaleUserId(), user -> vo.setSaleUserName(user.getNickname()));
            vo.setItems(BeanUtils.toBean(saleOutItemList, ErpSaleOutRespVO.Item.class, item -> {
                ErpStockDO stock = stockMap.get(item.getProductId() + "_" + item.getWarehouseId());
                item.setStockCount(stock != null ? stock.getCount() : BigDecimal.ZERO);
                MapUtils.findAndThen(productMap, item.getProductId(), product -> item.setProductName(product.getName())
                        .setProductBarCode(product.getBarCode()).setProductUnitName(product.getUnitName()));
            }));
            vo.setProductNames(CollUtil.join(vo.getItems(), "，", ErpSaleOutRespVO.Item::getProductName));
        }));
        detailInfo.setReceivableList(BeanUtils.toBean(receivableList, ErpFinanceReceivableRespVO.class, receivable -> {
            MapUtils.findAndThen(customerMap, receivable.getCustomerId(),
                    customer -> receivable.setCustomerName(customer.getName()));
            receivable.setReceiptNo(receiptNoMap.get(receivable.getReceiptId()));
        }));
        return detailInfo;
    }

    @Override
    public ErpSaleOutDO validateSaleOut(Long id) {
        ErpSaleOutDO saleOut = validateSaleOutExists(id);
        if (ObjectUtil.notEqual(saleOut.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(SALE_OUT_NOT_APPROVE);
        }
        return saleOut;
    }

    @Override
    public PageResult<ErpSaleOutDO> getSaleOutPage(ErpSaleOutPageReqVO pageReqVO) {
        return saleOutMapper.selectPage(pageReqVO);
    }

    // ==================== 销售出库项 ====================

    @Override
    public List<ErpSaleOutItemDO> getSaleOutItemListByOutId(Long outId) {
        return saleOutItemMapper.selectListByOutId(outId);
    }

    @Override
    public List<ErpSaleOutItemDO> getSaleOutItemListByOutIds(Collection<Long> outIds) {
        if (CollUtil.isEmpty(outIds)) {
            return Collections.emptyList();
        }
        return saleOutItemMapper.selectListByOutIds(outIds);
    }

}
