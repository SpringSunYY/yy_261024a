package com.lz.module.erp.service.finance;

import java.util.*;

import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payable.ErpFinancePayableSaveReqVO;
import jakarta.validation.*;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import com.lz.framework.common.pojo.PageResult;

/**
 * 应付单 Service 接口
 *
 * @author 荔枝软件
 */
public interface ErpFinancePayableService {

    /**
     * 创建应付单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinancePayable(@Valid ErpFinancePayableSaveReqVO createReqVO);

    /**
     * 更新应付单
     *
     * @param updateReqVO 更新信息
     */
    void updateFinancePayable(@Valid ErpFinancePayableSaveReqVO updateReqVO);

    /**
     * 删除应付单
     *
     * @param id 编号
     */
    void deleteFinancePayable(Long id);

    /**
    * 批量删除应付单
    *
    * @param ids 编号
    */
    void deleteFinancePayableListByIds(List<Long> ids);

    /**
     * 获得应付单
     *
     * @param id 编号
     * @return 应付单
     */
    ErpFinancePayableDO getFinancePayable(Long id);

    /**
     * 获得应付单分页
     *
     * @param pageReqVO 分页查询
     * @return 应付单分页
     */
    PageResult<ErpFinancePayableDO> getFinancePayablePage(ErpFinancePayablePageReqVO pageReqVO);


}
