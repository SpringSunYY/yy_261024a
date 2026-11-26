package com.lz.module.crm.api.customer;

import cn.hutool.core.collection.CollUtil;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.service.customer.CrmCustomerService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Crm 客户通用接口
 *
 * @Project: LZ-litchi
 * @Author: YY
 * @CreateTime: 2026-11-26  16:17
 * @Version: 1.0
 */
@Service
public class CrmCustomerCommonApiImpl implements CrmCustomerCommonApi {

    @Resource
    private CrmCustomerService customerService;

    @Override
    public CrmCustomerCommonVO getCustomer(Long id) {
        CrmCustomerDO customer = customerService.getCustomer(id);
        return BeanUtils.toBean(customer, CrmCustomerCommonVO.class);
    }

    @Override
    public void validateCustomer(Long id) {
        customerService.validateCustomer(id);
    }

    @Override
    public List<CrmCustomerCommonVO> getCustomerList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return BeanUtils.toBean(customerService.getCustomerList(ids), CrmCustomerCommonVO.class);
    }

}
