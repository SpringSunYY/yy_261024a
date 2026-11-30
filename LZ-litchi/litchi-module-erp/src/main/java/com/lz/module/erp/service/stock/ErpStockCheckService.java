package com.lz.module.erp.service.stock;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.stock.vo.check.ErpStockCheckPageReqVO;
import com.lz.module.erp.controller.admin.stock.vo.check.ErpStockCheckSaveReqVO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockCheckDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockCheckItemDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * ERP 库存盘点单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpStockCheckService {

    /**
     * 创建库存盘点单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createStockCheck(@Valid ErpStockCheckSaveReqVO createReqVO);

    /**
     * 更新库存盘点单
     *
     * @param updateReqVO 更新信息
     */
    void updateStockCheck(@Valid ErpStockCheckSaveReqVO updateReqVO);

    /**
     * 更新库存盘点单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交库存盘点审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitStockCheckAudit(Long id, Long userId);

    /**
     * 库存盘点反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelStockCheckAudit(Long id);

    /**
     * 更新库存盘点的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateStockCheckAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateStockCheckStatus(Long id, Integer status);

    /**
     * 删除库存盘点单
     *
     * @param ids 编号数组
     */
    void deleteStockCheck(List<Long> ids);

    /**
     * 获得库存盘点单
     *
     * @param id 编号
     * @return 库存盘点单
     */
    ErpStockCheckDO getStockCheck(Long id);

    /**
     * 获得库存盘点单分页
     *
     * @param pageReqVO 分页查询
     * @return 库存盘点单分页
     */
    PageResult<ErpStockCheckDO> getStockCheckPage(ErpStockCheckPageReqVO pageReqVO);

    // ==================== 盘点项 ====================

    /**
     * 获得库存盘点单项列表
     *
     * @param checkId 盘点编号
     * @return 库存盘点单项列表
     */
    List<ErpStockCheckItemDO> getStockCheckItemListByCheckId(Long checkId);

    /**
     * 获得库存盘点单项 List
     *
     * @param checkIds 盘点编号数组
     * @return 库存盘点单项 List
     */
    List<ErpStockCheckItemDO> getStockCheckItemListByCheckIds(Collection<Long> checkIds);

}
