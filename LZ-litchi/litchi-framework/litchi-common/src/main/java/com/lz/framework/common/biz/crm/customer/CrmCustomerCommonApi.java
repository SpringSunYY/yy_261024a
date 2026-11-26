package com.lz.framework.common.biz.crm.customer;

import com.lz.framework.common.biz.crm.customer.dto.CrmCustomerCommonVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.util.collection.CollectionUtils.convertMap;

/**
 * 客户 Service 接口
 *
 * @author Wanwan
 */
public interface CrmCustomerCommonApi {

    /**
     * 获得客户
     *
     * @param id 编号
     * @return 客户
     */
    CrmCustomerCommonVO getCustomer(Long id);

    /**
     * 校验客户是否存在
     *
     * @param id 编号
     */
    void validateCustomer(Long id);

    /**
     * 获得客户名称
     *
     * @param id 编号
     * @return 客户名称；不存在时返回 null
     */
    default String getCustomerName(Long id) {
        CrmCustomerCommonVO customer = getCustomer(id);
        return customer != null ? customer.getName() : null;
    }

    /**
     * 获得客户 Map
     *
     * @param ids 编号数组
     * @return 客户 Map
     */
    default Map<Long, CrmCustomerCommonVO> getCustomerMap(Collection<Long> ids) {
        return convertMap(getCustomerList(ids), CrmCustomerCommonVO::getId);
    }

    /**
     * 获得客户列表
     *
     * @param ids 编号数组
     * @return 客户列表
     */
    List<CrmCustomerCommonVO> getCustomerList(Collection<Long> ids);

}
