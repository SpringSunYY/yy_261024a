package com.lz.module.erp.service.stock;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.stock.vo.out.ErpStockOutPageReqVO;
import com.lz.module.erp.controller.admin.stock.vo.out.ErpStockOutSaveReqVO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockOutDO;
import com.lz.module.erp.dal.dataobject.stock.ErpStockOutItemDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * ERP 其它出库单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpStockOutService {

    /**
     * 创建其它出库单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createStockOut(@Valid ErpStockOutSaveReqVO createReqVO);

    /**
     * 更新其它出库单
     *
     * @param updateReqVO 更新信息
     */
    void updateStockOut(@Valid ErpStockOutSaveReqVO updateReqVO);

    /**
     * 更新其它出库单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交库存出库审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitStockOutAudit(Long id, Long userId);

    /**
     * 库存出库反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelStockOutAudit(Long id);

    /**
     * 更新库存出库的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateStockOutAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateStockOutStatus(Long id, Integer status);

    /**
     * 删除其它出库单
     *
     * @param ids 编号数组
     */
    void deleteStockOut(List<Long> ids);

    /**
     * 获得其它出库单
     *
     * @param id 编号
     * @return 其它出库单
     */
    ErpStockOutDO getStockOut(Long id);

    /**
     * 获得其它出库单分页
     *
     * @param pageReqVO 分页查询
     * @return 其它出库单分页
     */
    PageResult<ErpStockOutDO> getStockOutPage(ErpStockOutPageReqVO pageReqVO);

    // ==================== 出库项 ====================

    /**
     * 获得其它出库单项列表
     *
     * @param outId 出库编号
     * @return 其它出库单项列表
     */
    List<ErpStockOutItemDO> getStockOutItemListByOutId(Long outId);

    /**
     * 获得其它出库单项 List
     *
     * @param outIds 出库编号数组
     * @return 其它出库单项 List
     */
    List<ErpStockOutItemDO> getStockOutItemListByOutIds(Collection<Long> outIds);

}
