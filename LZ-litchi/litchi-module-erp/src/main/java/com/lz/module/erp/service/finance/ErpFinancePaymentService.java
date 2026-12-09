package com.lz.module.erp.service.finance;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePaymentDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinancePayableDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * ERP 付款单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpFinancePaymentService {

    /**
     * 创建付款单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinancePayment(@Valid ErpFinancePaymentSaveReqVO createReqVO);

    /**
     * 更新付款单
     *
     * @param updateReqVO 更新信息
     */
    void updateFinancePayment(@Valid ErpFinancePaymentSaveReqVO updateReqVO);

    /**
     * 更新付款单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交财务付款审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitFinancePaymentAudit(Long id, Long userId);

    /**
     * 财务付款反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelFinancePaymentAudit(Long id);

    /**
     * 更新财务付款的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateFinancePaymentAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateFinancePaymentStatus(Long id, Integer status);

    /**
     * 删除付款单
     *
     * @param ids 编号数组
     */
    void deleteFinancePayment(List<Long> ids);

    /**
     * 获得付款单
     *
     * @param id 编号
     * @return 付款单
     */
    ErpFinancePaymentDO getFinancePayment(Long id);

    /**
     * 获得付款单分页
     *
     * @param pageReqVO 分页查询
     * @return 付款单分页
     */
    PageResult<ErpFinancePaymentDO> getFinancePaymentPage(ErpFinancePaymentPageReqVO pageReqVO);

    // ==================== 应付单 ====================

    /**
     * 获得付款单绑定的应付单列表
     *
     * @param paymentId 付款单编号
     * @return 应付单列表
     */
    List<ErpFinancePayableDO> getFinancePayableListByPaymentId(Long paymentId);

    /**
     * 获得付款单绑定的应付单 List
     *
     * @param paymentIds 付款单编号数组
     * @return 应付单 List
     */
    List<ErpFinancePayableDO> getFinancePayableListByPaymentIds(Collection<Long> paymentIds);

    /**
     * 获得付款单编号 Map
     *
     * @param paymentIds 付款单编号数组
     * @return 付款单编号 Map：key 付款单编号；value 付款单号
     */
    Map<Long, String> getFinancePaymentNoMap(Collection<Long> paymentIds);

}
