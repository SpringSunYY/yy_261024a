package com.lz.module.erp.dal.mysql.stock;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.module.erp.controller.admin.stock.vo.stock.ErpStockPageReqVO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockDO;
import org.apache.ibatis.annotations.Mapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ERP 产品库存 Mapper
 *
 * @author 荔枝源码
 */
@Mapper
public interface ErpStockMapper extends BaseMapperX<ErpStockDO> {

    default PageResult<ErpStockDO> selectPage(ErpStockPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpStockDO>()
                .eqIfPresent(ErpStockDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ErpStockDO::getWarehouseId, reqVO.getWarehouseId())
                .orderByDesc(ErpStockDO::getId));
    }

    default ErpStockDO selectByProductIdAndWarehouseId(Long productId, Long warehouseId) {
        return selectOne(ErpStockDO::getProductId, productId,
                ErpStockDO::getWarehouseId, warehouseId);
    }

    /**
     * 批量查询多个产品的库存记录（统一 in 查询）
     *
     * @param productIds 产品编号集合
     * @return 库存记录列表
     */
    default List<ErpStockDO> selectListByProductIds(Collection<Long> productIds) {
        if (CollUtil.isEmpty(productIds)) {
            return Collections.emptyList();
        }
        return selectList(ErpStockDO::getProductId, productIds);
    }

    default int updateCountIncrement(Long id, BigDecimal count, boolean negativeEnable) {
        LambdaUpdateWrapper<ErpStockDO> updateWrapper = new LambdaUpdateWrapper<ErpStockDO>()
                .eq(ErpStockDO::getId, id);
        if (count.compareTo(BigDecimal.ZERO) > 0) {
            updateWrapper.setSql("count = count + " + count);
        } else if (count.compareTo(BigDecimal.ZERO) < 0) {
            if (!negativeEnable) {
                updateWrapper.ge(ErpStockDO::getCount, count.abs());
            }
            updateWrapper.setSql("count = count - " + count.abs());
        }
        return update(null, updateWrapper);
    }

    default BigDecimal selectSumByProductId(Long productId, Long warehouseId) {
        // SQL sum 查询
        List<Map<String, Object>> result = selectMaps(new QueryWrapper<ErpStockDO>()
                .select("SUM(count) AS sumCount")
                .eq(productId != null, "product_id", productId)
                .eq(warehouseId != null, "warehouse_id", warehouseId));
        // 获得数量
        if (CollUtil.isEmpty(result)) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(MapUtil.getDouble(result.get(0), "sumCount", 0D));
    }

    /**
     * 批量查询产品的库存数量
     *
     * @param productIds 产品编号集合
     * @param warehouseId 仓库编号，为空时统计全部仓库
     * @return 产品编号 -> 库存数量
     */
    default Map<Long, BigDecimal> selectSumCountByProductIds(Collection<Long> productIds, Long warehouseId) {
        if (CollUtil.isEmpty(productIds)) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (List<Long> batch : CollUtil.split(productIds, IN_BATCH_SIZE)) {
            result.addAll(selectMaps(new QueryWrapper<ErpStockDO>()
                    .select("product_id AS productId", "SUM(count) AS sumCount")
                    .in("product_id", batch)
                    .eq(warehouseId != null, "warehouse_id", warehouseId)
                    .groupBy("product_id")));
        }
        Map<Long, BigDecimal> countMap = new HashMap<>();
        for (Map<String, Object> row : result) {
            Object productId = row.get("productId");
            if (productId == null) {
                continue;
            }
            countMap.merge(Long.valueOf(String.valueOf(productId)),
                    BigDecimal.valueOf(MapUtil.getDouble(row, "sumCount", 0D)), BigDecimal::add);
        }
        return countMap;
    }

}
