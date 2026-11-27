package com.lz.module.erp.api.product;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.erp.product.ErpProductCommonApi;
import com.lz.framework.common.biz.erp.product.dto.ErpProductCommonVO;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.product.vo.product.ErpProductRespVO;
import com.lz.module.erp.service.product.ErpProductService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * erp 产品通用接口
 *
 * @Project: LZ-litchi
 * @Author: YY
 * @CreateTime: 2026-11-26  16:18
 * @Version: 1.0
 */
@Service
public class ErpProductCommonApiImpl implements ErpProductCommonApi {

    @Resource
    private ErpProductService productService;

    @Override
    public ErpProductCommonVO getProduct(Long id) {
        List<ErpProductRespVO> list = productService.getProductVOList(Collections.singletonList(id));
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return BeanUtils.toBean(list.get(0), ErpProductCommonVO.class);
    }

    @Override
    public List<ErpProductCommonVO> getProductList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return BeanUtils.toBean(productService.getProductVOList(ids), ErpProductCommonVO.class);
    }

    @Override
    public void validateProductList(Collection<Long> ids) {
        productService.validProductList(ids);
    }

}
