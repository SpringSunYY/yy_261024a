package com.lz.framework.common.biz.erp.product;

import com.lz.framework.common.biz.erp.product.dto.ErpProductCommonVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * erp产品通用接口
 *
 * @author YY
 */
public interface ErpProductCommonApi {

    /**
     * 获得产品
     *
     * @param id 产品编号
     * @return 产品；不存在时返回 null
     */
    ErpProductCommonVO getProduct(Long id);

    /**
     * 获得产品列表
     *
     * @param ids 产品编号数组
     * @return 产品列表
     */
    List<ErpProductCommonVO> getProductList(Collection<Long> ids);

    /**
     * 获得产品 Map
     *
     * @param ids 产品编号数组
     * @return 产品 Map
     */
    default Map<Long, ErpProductCommonVO> getProductMap(Collection<Long> ids) {
        return convertMap(getProductList(ids), ErpProductCommonVO::getId);
    }

    /**
     * 校验产品们是否存在
     *
     * @param ids 产品编号数组
     */
    void validateProductList(Collection<Long> ids);

}
