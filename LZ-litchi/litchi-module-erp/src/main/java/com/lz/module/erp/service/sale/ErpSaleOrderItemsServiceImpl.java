package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.crm.contract.CrmContractCommonApi;
import com.lz.framework.common.biz.crm.contract.dto.CrmContractCommonVO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.sale.vo.orderItems.ErpSaleOrderItemsPageReqVO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductUnitDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.mysql.product.ErpProductMapper;
import com.lz.module.erp.dal.mysql.product.ErpProductUnitMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderItemsMapper;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;
import static com.lz.framework.common.util.collection.CollectionUtils.convertSet;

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
