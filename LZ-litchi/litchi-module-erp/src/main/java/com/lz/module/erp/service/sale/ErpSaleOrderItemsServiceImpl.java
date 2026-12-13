package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductUnitDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.mysql.product.ErpProductMapper;
import com.lz.module.erp.dal.mysql.product.ErpProductUnitMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderItemsMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import com.lz.module.erp.enums.sale.ErpSaleOrderItemsOutStatusEnum;
import com.lz.module.erp.enums.sale.ErpSaleOrderItemsReturnStatusEnum;
import com.lz.module.erp.service.product.ErpProductService;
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

/**
 * 发货通知单 Service 实现类
 *
 * @author 荔枝软件
 */
@Service
@Validated
public class ErpSaleOrderItemsServiceImpl implements ErpSaleOrderItemsService {

    @Resource
    private ErpSaleOrderItemsMapper saleOrderItemsMapper;
    @Resource
    private ErpSaleOrderMapper saleOrderMapper;
    @Resource
    private CrmContractCommonApi crmContractApi;
    @Resource
    private ErpProductMapper productMapper;
    @Resource
    private ErpProductUnitMapper productUnitMapper;
    @Resource
    private ErpProductService productService;

    @Override
    public ErpSaleOrderItemsDO getSaleOrderItems(Long id) {
        ErpSaleOrderItemsDO saleOrderItems = saleOrderItemsMapper.selectById(id);
        fillDisplayInfo(saleOrderItems == null ? null : List.of(saleOrderItems));
        return saleOrderItems;
    }

    @Override
    public PageResult<ErpSaleOrderItemsDO> getSaleOrderItemsPage(ErpSaleOrderItemsPageReqVO pageReqVO) {
        PageResult<ErpSaleOrderItemsDO> pageResult = saleOrderItemsMapper.selectPage(pageReqVO);
        fillDisplayInfo(pageResult.getList());
        return pageResult;
    }

    // ==================== 发货通知单（销售订单项） ====================

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemsListByOrderId(Long orderId) {
        List<ErpSaleOrderItemsDO> list = saleOrderItemsMapper.selectListByOrderId(orderId);
        fillDisplayInfo(list);
        return list;
    }

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemsListByOrderIds(Collection<Long> orderIds) {
        if (CollUtil.isEmpty(orderIds)) {
            return Collections.emptyList();
        }
        List<ErpSaleOrderItemsDO> list = saleOrderItemsMapper.selectListByOrderIds(orderIds);
        fillDisplayInfo(list);
        return list;
    }

    @Override
    public List<ErpSaleOrderItemsDO> getSaleOrderItemsListByContractId(Long crmContractId) {
        if (crmContractId == null) {
            return Collections.emptyList();
        }
        return saleOrderItemsMapper.selectListByContractId(crmContractId);
    }

    /**
     * 校验产品存在，并构建发货通知单
     *
     * @param items 订单项列表
     * @return 发货通知单列表
     */
    @Override
    public List<ErpSaleOrderItemsDO> buildSaleOrderItems(List<ErpSaleOrderSaveReqVO.Item> items) {
        // 1. 校验产品存在
        List<ErpProductDO> productList = productService.validProductList(
                convertSet(items, ErpSaleOrderSaveReqVO.Item::getProductId));
        Map<Long, ErpProductDO> productMap = convertMap(productList, ErpProductDO::getId);
        // 2. 转化为 ErpSaleOrderItemsDO 列表
        return convertList(items, o -> BeanUtils.toBean(o, ErpSaleOrderItemsDO.class, item -> {
            item.setProductUnitId(productMap.get(item.getProductId()).getUnitId());
            item.setTotalPrice(MoneyUtils.priceMultiply(item.getProductPrice(), item.getCount()));
            // 3. 初始化状态：待出库、无（暂无退货）
            item.setOutStatus(ErpSaleOrderItemsOutStatusEnum.OUT_STATUS_1.getStatus());
            item.setReturnStatus(ErpSaleOrderItemsReturnStatusEnum.RETURN_STATUS_1.getStatus());
            // 4. 初始化审核状态：与销售订单一致，初始为「未提交」（草稿）
            item.setStatus(CommonAuditStatusEnum.DRAFT.getStatus());
            if (item.getTotalPrice() == null) {
                return;
            }
            if (item.getTaxPercent() != null) {
                item.setTaxPrice(MoneyUtils.priceMultiplyPercent(item.getTotalPrice(), item.getTaxPercent()));
            }
        }));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSaleOrderItems(Long orderId, List<ErpSaleOrderItemsDO> items) {
        // 1. 插入发货通知单
        items.forEach(o -> o.setOrderId(orderId));
        saleOrderItemsMapper.insertBatch(items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderItems(Long orderId, List<ErpSaleOrderItemsDO> newList) {
        // 1. 对比新老数据，获得添加、修改、删除的列表
        List<ErpSaleOrderItemsDO> oldList = saleOrderItemsMapper.selectListByOrderId(orderId);
        List<List<ErpSaleOrderItemsDO>> diffList = diffList(oldList, newList, // id 不同，就认为是不同的记录
                (oldVal, newVal) -> oldVal.getId().equals(newVal.getId()));
        // 2. 批量添加、修改、删除
        if (CollUtil.isNotEmpty(diffList.get(0))) {
            diffList.get(0).forEach(o -> o.setOrderId(orderId));
            saleOrderItemsMapper.insertBatch(diffList.get(0));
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
                            .setReturnStatus(oldItem.getReturnStatus())
                            // 审核状态与销售订单保持一致，这里保留老数据，由外层统一同步
                            .setStatus(oldItem.getStatus());
                }
            });
            saleOrderItemsMapper.updateBatch(diffList.get(1));
        }
        if (CollUtil.isNotEmpty(diffList.get(2))) {
            saleOrderItemsMapper.deleteByIds(convertList(diffList.get(2), ErpSaleOrderItemsDO::getId));
        }
    }

    @Override
    public void deleteSaleOrderItemsByOrderId(Long orderId) {
        saleOrderItemsMapper.deleteByOrderId(orderId);
    }

    @Override
    public void updateSaleOrderItemsStatus(Long orderId, Integer status) {
        saleOrderItemsMapper.updateStatusByOrderId(orderId, status);
    }

    @Override
    public void updateSaleOrderItemsOutCount(Long orderId, Map<Long, BigDecimal> outCountMap) {
        List<ErpSaleOrderItemsDO> orderItems = saleOrderItemsMapper.selectListByOrderId(orderId);
        // 1. 更新每个发货通知单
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
            saleOrderItemsMapper.updateById(new ErpSaleOrderItemsDO().setId(item.getId())
                    .setOutCount(outCount).setOutStatus(outStatus).setReturnStatus(returnStatus));
        });
    }

    @Override
    public void updateSaleOrderItemsReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap) {
        List<ErpSaleOrderItemsDO> orderItems = saleOrderItemsMapper.selectListByOrderId(orderId);
        // 1. 更新每个发货通知单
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
            saleOrderItemsMapper.updateById(new ErpSaleOrderItemsDO().setId(item.getId())
                    .setReturnCount(returnCount).setReturnStatus(returnStatus));
        });
    }

    /**
     * 计算发货通知单的出库状态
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
     * 计算发货通知单的退货状态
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

    /**
     * 填充列表与导出时的展示信息
     *
     * <p>发货通知单上只冗余了销售订单编号、CRM 合同编号、产品编号、产品单位编号，
     * 这里通过批量查询（IN 查询），回显真实的单号、产品名称与单位名称。
     *
     * @param items 发货通知单列表
     */
    private void fillDisplayInfo(Collection<ErpSaleOrderItemsDO> items) {
        if (CollUtil.isEmpty(items)) {
            return;
        }
        // 1. 填充销售订单号
        Collection<Long> orderIds = convertSet(items, ErpSaleOrderItemsDO::getOrderId);
        if (CollUtil.isNotEmpty(orderIds)) {
            Map<Long, ErpSaleOrderDO> orderMap = convertMap(saleOrderMapper.selectByIds(orderIds),
                    ErpSaleOrderDO::getId);
            items.forEach(item -> {
                ErpSaleOrderDO order = orderMap.get(item.getOrderId());
                if (order != null) {
                    item.setOrderNo(order.getNo());
                }
            });
        }
        // 2. 填充 CRM 合同号
        Collection<Long> contractIds = convertSet(items, ErpSaleOrderItemsDO::getCrmContractId);
        if (CollUtil.isNotEmpty(contractIds)) {
            Map<Long, CrmContractCommonVO> contractMap = crmContractApi.getContractMap(contractIds);
            items.forEach(item -> {
                CrmContractCommonVO contract = contractMap.get(item.getCrmContractId());
                if (contract != null) {
                    item.setCrmContractNo(contract.getNo());
                }
            });
        }
        // 3. 填充产品名称、产品条码
        Collection<Long> productIds = convertSet(items, ErpSaleOrderItemsDO::getProductId);
        if (CollUtil.isNotEmpty(productIds)) {
            Map<Long, ErpProductDO> productMap = convertMap(productMapper.selectByIds(productIds),
                    ErpProductDO::getId);
            items.forEach(item -> {
                ErpProductDO product = productMap.get(item.getProductId());
                if (product != null) {
                    item.setProductName(product.getName());
                    item.setProductBarCode(product.getBarCode());
                }
            });
        }
        // 4. 填充产品单位名称
        Collection<Long> unitIds = convertSet(items, ErpSaleOrderItemsDO::getProductUnitId);
        if (CollUtil.isNotEmpty(unitIds)) {
            Map<Long, ErpProductUnitDO> unitMap = convertMap(productUnitMapper.selectByIds(unitIds),
                    ErpProductUnitDO::getId);
            items.forEach(item -> {
                ErpProductUnitDO unit = unitMap.get(item.getProductUnitId());
                if (unit != null) {
                    item.setProductUnitName(unit.getName());
                }
            });
        }
    }

}
