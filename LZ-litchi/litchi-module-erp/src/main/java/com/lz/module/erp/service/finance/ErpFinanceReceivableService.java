package com.lz.module.erp.service.finance;

import java.util.*;

import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivablePageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receivable.ErpFinanceReceivableSaveReqVO;
import jakarta.validation.*;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import com.lz.framework.common.pojo.PageResult;

/**
 * 应收单 Service 接口
 *
 * @author 荔枝软件
 */
public interface ErpFinanceReceivableService {

    /**
     * 创建应收单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinanceReceivable(@Valid ErpFinanceReceivableSaveReqVO createReqVO);

    /**
     * 更新应收单
     *
     * @param updateReqVO 更新信息
     */
    void updateFinanceReceivable(@Valid ErpFinanceReceivableSaveReqVO updateReqVO);

    /**
     * 删除应收单
     *
     * @param id 编号
     */
    void deleteFinanceReceivable(Long id);

    /**
    * 批量删除应收单
    *
    * @param ids 编号
    */
    void deleteFinanceReceivableListByIds(List<Long> ids);

    /**
     * 获得应收单
     *
     * @param id 编号
     * @return 应收单
     */
    ErpFinanceReceivableDO getFinanceReceivable(Long id);

    /**
     * 获得应收单分页
     *
     * @param pageReqVO 分页查询
     * @return 应收单分页
     */
    PageResult<ErpFinanceReceivableDO> getFinanceReceivablePage(ErpFinanceReceivablePageReqVO pageReqVO);


}
