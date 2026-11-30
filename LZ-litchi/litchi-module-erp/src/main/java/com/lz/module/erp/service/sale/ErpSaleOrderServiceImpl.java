package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderItemMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.enums.sale.ErpSaleOrderItemsOutStatusEnum;
import com.lz.module.erp.enums.sale.ErpSaleOrderItemsReturnStatusEnum;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.erp.service.product.ErpProductService;
import com.lz.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

// TODO YY：记录操作日志

/**
 * ERP 销售订单 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpSaleOrderServiceImpl implements ErpSaleOrderService {

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;
    @Resource
    private ErpSaleOrderItemMapper saleOrderItemMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private ErpProductService productService;
    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpAccountService accountService;

    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleOrder(ErpSaleOrderSaveReqVO createReqVO) {
        // 1.1 校验订单项的有效性
        List<ErpSaleOrderItemsDO> saleOrderItems = validateSaleOrderItems(createReqVO.getItems());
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
        // 2.2 插入订单项
        saleOrderItems.forEach(o -> o.setOrderId(saleOrder.getId()));
        saleOrderItemMapper.insertBatch(saleOrderItems);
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
        // 1.5 校验订单项的有效性
        List<ErpSaleOrderItemsDO> saleOrderItems = validateSaleOrderItems(updateReqVO.getItems());

        // 2.1 更新订单
        ErpSaleOrderDO updateObj = BeanUtils.toBean(updateReqVO, ErpSaleOrderDO.class);
        calculateTotalPrice(updateObj, saleOrderItems);
        saleOrderMapper.updateById(updateObj);
        // 2.2 更新订单项
        updateSaleOrderItemList(updateReqVO.getId(), saleOrderItems);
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
    public void updateSaleOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 1.2 更新订单状态
        //     注意：合同的审批结果由 CRM 侧统一同步过来（合同与销售订单一体化），
        //     这里不再反向回调合同，避免循环调用
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(auditStatus));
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
        // 3. 注意：合同与销售订单共用同一审批状态，该状态由合同侧统一同步。
        //    这里不再反向回调合同，避免出现循环调用或两个审批入口。
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderStatusOnly(Long id, Integer status) {
        // 1. 校验存在
        validateSaleOrderExists(id);
        // 2. 更新状态
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(status));
    }


    private List<ErpSaleOrderItemsDO> validateSaleOrderItems(List<ErpSaleOrderSaveReqVO.Item> list) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(list, ErpSaleOrderSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpSaleOrderItemsDO 列表
        return convertList(list, o -> BeanUtils.toBean(o, ErpSaleOrderItemsDO.class, item -> {
            item.setProductUnitId(productMap.get(item.getProductId()).getUnitId());
            item.setTotalPrice(MoneyUtils.priceMultiply(item.getProductPrice(), item.getCount()));
            // 3. 初始化状态：待出库、无（暂无退货）
            item.setOutStatus(ErpSaleOrderItemsOutStatusEnum.OUT_STATUS_1.getStatus());
            item.setReturnStatus(ErpSaleOrderItemsReturnStatusEnum.RETURN_STATUS_1.getStatus());
            if (item.getTotalPrice() == null) {
                return;
            }
            if (item.getTaxPercent() != null) {
                item.setTaxPrice(MoneyUtils.priceMultiplyPercent(item.getTotalPrice(), item.getTaxPercent()));
            }
        }));
    }

    private void updateSaleOrderItemList(Long id, List<ErpSaleOrderItemsDO> newList) {
        // 第一步，对比新老数据，获得添加、修改、删除的列表
        List<ErpSaleOrderItemsDO> oldList = saleOrderItemMapper.selectListByOrderId(id);
        List<List<ErpSaleOrderItemsDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));

        // 第二步，批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setOrderId(id));
            saleOrderItemMapper.insertBatch(diffList.get(0));
        }
        if (CollUtil.isNotEmpty(diffList.get(1))) {
            // 注意：出库/退货的数量与状态，由出库单、退货单的审批流程维护，这里需要保留老数据
            Map<Long, ErpSaleOrderItemsDO> oldMap = convertMap(oldList, ErpSaleOrderItemsDO::getId);
            diffList.get(1).forEach(o -> {
                ErpSaleOrderItemsDO oldItem = oldMap.get(o.getId());
                if (oldItem != null) {
                    o.setOutCount(oldItem.getOutCount())
                            .setOutStatus(oldItem.getOutStatus())
                            .setReturnCount(oldItem.getReturnCount())
                            .setReturnStatus(oldItem.getReturnStatus());
                }
            });
            saleOrderItemMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            saleOrderItemMapper.deleteByIds(convertList(diffList.get(2), ErpSaleOrderItemsDO::getId));
        }
    }

    @Override
    public void updateSaleOrderOutCount(Long id, Map<Long, BigDecimal> outCountMap) {
        List<ErpSaleOrderItemsDO> orderItems = saleOrderItemMapper.selectListByOrderId(id);
        // 1. 更新每个销售订单项
        orderItems.forEach(item -> {
            BigDecimal outCount = outCountMap.getOrDefault(item.getId(), BigDecimal.ZERO);
            if (outCount.compareTo(item.getCount()) > 0) {
                throw exception(SALE_ORDER_ITEM_OUT_FAIL_PRODUCT_EXCEED,
                        productService.getProduct(item.getProductId()).getName(), item.getCount());
            }
            // 1.1 计算出库状态：待出库 / 部分出库 / 完全出库
            Integer outStatus = calculateOutStatus(item.getCount(), outCount);
            // 1.2 出库数量变化时，退货状态也依赖出库数量，需要一并重算，避免状态残留
            BigDecimal returnCount = item.getReturnCount() == null ? BigDecimal.ZERO : item.getReturnCount();
            Integer returnStatus = calculateReturnStatus(outCount, returnCount);
            BigDecimal oldOutCount = item.getOutCount() == null ? BigDecimal.ZERO : item.getOutCount();
            if (oldOutCount.equals(outCount) && Objects.equals(item.getOutStatus(), outStatus)
                    && Objects.equals(item.getReturnStatus(), returnStatus)) {
                return;
            }
            saleOrderItemMapper.updateById(new ErpSaleOrderItemsDO().setId(item.getId())
                    .setOutCount(outCount).setOutStatus(outStatus).setReturnStatus(returnStatus));
        });
        // 2. 更新销售订单
        BigDecimal totalOutCount = getSumValue(outCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setOutCount(totalOutCount));
    }

    @Override
    public void updateSaleOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap) {
        List<ErpSaleOrderItemsDO> orderItems = saleOrderItemMapper.selectListByOrderId(orderId);
        // 1. 更新每个销售订单项
        orderItems.forEach(item -> {
            BigDecimal returnCount = returnCountMap.getOrDefault(item.getId(), BigDecimal.ZERO);
            BigDecimal outCount = item.getOutCount() == null ? BigDecimal.ZERO : item.getOutCount();
            if (returnCount.compareTo(outCount) > 0) {
                throw exception(SALE_ORDER_ITEM_RETURN_FAIL_OUT_EXCEED,
                        productService.getProduct(item.getProductId()).getName(), outCount);
            }
            // 1.1 计算退货状态：无 / 部分入库 / 完全入库
            Integer returnStatus = calculateReturnStatus(outCount, returnCount);
            BigDecimal oldReturnCount = item.getReturnCount() == null ? BigDecimal.ZERO : item.getReturnCount();
            if (oldReturnCount.equals(returnCount) && Objects.equals(item.getReturnStatus(), returnStatus)) {
                return;
            }
            saleOrderItemMapper.updateById(new ErpSaleOrderItemsDO().setId(item.getId())
                    .setReturnCount(returnCount).setReturnStatus(returnStatus));
        });
        // 2. 更新销售订单
        BigDecimal totalReturnCount = getSumValue(returnCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(orderId).setReturnCount(totalReturnCount));
    }

    /**
     * 计算销售订单项的出库状态
     *
     * <ul>
     *     <li>出库数量为 0：待出库；</li>
     *     <li>出库数量小于订单数量：部分出库；</li>
     *     <li>出库数量大于等于订单数量：完全出库。</li>
     * </ul>
     *
     * @param count    订单数量
     * @param outCount 出库数量
     * @return 出库状态
     */
    private Integer calculateOutStatus(BigDecimal count, BigDecimal outCount) {
        if (outCount.compareTo(BigDecimal.ZERO) <= 0) {
            return ErpSaleOrderItemsOutStatusEnum.OUT_STATUS_1.getStatus();
        }
        if (outCount.compareTo(count) >= 0) {
            return ErpSaleOrderItemsOutStatusEnum.OUT_STATUS_3.getStatus();
        }
        return ErpSaleOrderItemsOutStatusEnum.OUT_STATUS_2.getStatus();
    }

    /**
     * 计算销售订单项的退货状态
     *
     * <ul>
     *     <li>退货数量为 0：无；</li>
     *     <li>退货数量小于出库数量：部分入库；</li>
     *     <li>退货数量大于等于出库数量：完全入库。</li>
     * </ul>
     *
     * @param outCount    出库数量
     * @param returnCount 退货数量
     * @return 退货状态
     */
    private Integer calculateReturnStatus(BigDecimal outCount, BigDecimal returnCount) {
        if (returnCount.compareTo(BigDecimal.ZERO) <= 0) {
            return ErpSaleOrderItemsReturnStatusEnum.RETURN_STATUS_1.getStatus();
        }
        BigDecimal out = outCount == null ? BigDecimal.ZERO : outCount;
        return returnCount.compareTo(out) >= 0
                ? ErpSaleOrderItemsReturnStatusEnum.RETURN_STATUS_3.getStatus()
                : ErpSaleOrderItemsReturnStatusEnum.RETURN_STATUS_2.getStatus();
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
            // 2.1 删除订单
            saleOrderMapper.deleteById(saleOrder.getId());
            // 2.2 删除订单项
            saleOrderItemMapper.deleteByOrderId(saleOrder.getId());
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

    // ==================== 订单项 ====================

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemListByOrderId(Long orderId) {
        return saleOrderItemMapper.selectListByOrderId(orderId);
    }

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemListByOrderIds(Collection<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyList();
        }
        return saleOrderItemMapper.selectListByOrderIds(orderIds);
    }

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemListByContractId(Long crmContractId) {
        if (crmContractId == null) {
            return Collections.emptyList();
        }
        return saleOrderItemMapper.selectListByContractId(crmContractId);
    }
}
