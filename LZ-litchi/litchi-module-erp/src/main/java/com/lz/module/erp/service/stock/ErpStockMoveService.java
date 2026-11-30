package com.lz.module.erp.service.stock;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.stock.vo.move.ErpStockMovePageReqVO;
import com.lz.module.erp.controller.admin.stock.vo.move.ErpStockMoveSaveReqVO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockMoveDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockMoveItemDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * ERP 库存调拨单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpStockMoveService {

    /**
     * 创建库存调拨单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createStockMove(@Valid ErpStockMoveSaveReqVO createReqVO);

    /**
     * 更新库存调拨单
     *
     * @param updateReqVO 更新信息
     */
    void updateStockMove(@Valid ErpStockMoveSaveReqVO updateReqVO);

    /**
     * 更新库存调拨单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交库存调拨审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitStockMoveAudit(Long id, Long userId);

    /**
     * 库存调拨反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelStockMoveAudit(Long id);

    /**
     * 更新库存调拨的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateStockMoveAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateStockMoveStatus(Long id, Integer status);

    /**
     * 删除库存调拨单
     *
     * @param ids 编号数组
     */
    void deleteStockMove(List<Long> ids);

    /**
     * 获得库存调拨单
     *
     * @param id 编号
     * @return 库存调拨单
     */
    ErpStockMoveDO getStockMove(Long id);

    /**
     * 获得库存调拨单分页
     *
     * @param pageReqVO 分页查询
     * @return 库存调拨单分页
     */
    PageResult<ErpStockMoveDO> getStockMovePage(ErpStockMovePageReqVO pageReqVO);

    // ==================== 调拨项 ====================

    /**
     * 获得库存调拨单项列表
     *
     * @param moveId 调拨编号
     * @return 库存调拨单项列表
     */
    List<ErpStockMoveItemDO> getStockMoveItemListByMoveId(Long moveId);

    /**
     * 获得库存调拨单项 List
     *
     * @param moveIds 调拨编号数组
     * @return 库存调拨单项 List
     */
    List<ErpStockMoveItemDO> getStockMoveItemListByMoveIds(Collection<Long> moveIds);

}
