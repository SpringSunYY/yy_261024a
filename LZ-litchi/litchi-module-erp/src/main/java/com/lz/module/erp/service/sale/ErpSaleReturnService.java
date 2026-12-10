package com.lz.module.erp.service.sale;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnDetailInfoRespVO;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.returns.ErpSaleReturnSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleReturnItemDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * ERP 销售退货 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpSaleReturnService {

    /**
     * 创建销售退货
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createSaleReturn(@Valid ErpSaleReturnSaveReqVO createReqVO);

    /**
     * 更新销售退货
     *
     * @param updateReqVO 更新信息
     */
    void updateSaleReturn(@Valid ErpSaleReturnSaveReqVO updateReqVO);

    /**
     * 更新销售退货的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交销售退货审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitSaleReturnAudit(Long id, Long userId);

    /**
     * 销售退货反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelSaleReturnAudit(Long id);

    /**
     * 更新销售退货的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateSaleReturnAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateSaleReturnStatus(Long id, Integer status);

    /**
     * 更新销售退货的退款金额
     *
     * @param id 编号
     * @param refundPrice 退款金额
     */
    void updateSaleReturnRefundPrice(Long id, BigDecimal refundPrice);

    /**
     * 删除销售退货
     *
     * @param ids 编号数组
     */
    void deleteSaleReturn(List<Long> ids);

    /**
     * 获得销售退货
     *
     * @param id 编号
     * @return 销售退货
     */
    ErpSaleReturnDO getSaleReturn(Long id);

    /**
     * 获得指定销售订单下的销售退货单列表（统一 in 查询）
     *
     * @param orderIds 销售订单编号数组
     * @return 销售退货单列表
     */
    List<ErpSaleReturnDO> getSaleReturnListByOrderIds(Collection<Long> orderIds);

    /**
     * 获得销售退货单详情聚合信息
     *
     * <p>包含退货单本身（含退货项）及其关联的应收单列表。
     * 退货单未审批通过时，不查询其应收单，但退货单本身仍会返回。
     *
     * @param id 销售退货编号
     * @return 详情聚合信息
     */
    ErpSaleReturnDetailInfoRespVO getSaleReturnDetailInfo(Long id);

    /**
     * 校验销售退货，已经审核通过
     *
     * @param id 编号
     * @return 销售退货
     */
    ErpSaleReturnDO validateSaleReturn(Long id);

    /**
     * 获得销售退货分页
     *
     * @param pageReqVO 分页查询
     * @return 销售退货分页
     */
    PageResult<ErpSaleReturnDO> getSaleReturnPage(ErpSaleReturnPageReqVO pageReqVO);

    // ==================== 销售退货项 ====================

    /**
     * 获得销售退货项列表
     *
     * @param returnId 销售退货编号
     * @return 销售退货项列表
     */
    List<ErpSaleReturnItemDO> getSaleReturnItemListByReturnId(Long returnId);

    /**
     * 获得销售退货项 List
     *
     * @param returnIds 销售退货编号数组
     * @return 销售退货项 List
     */
    List<ErpSaleReturnItemDO> getSaleReturnItemListByReturnIds(Collection<Long> returnIds);

}
