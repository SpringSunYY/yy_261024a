package com.lz.module.erp.service.finance;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptPageReqVO;
import com.lz.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceiptDO;
import com.lz.module.erp.dal.dataobject.finance.ErpFinanceReceivableDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * ERP 收款单 Service 接口
 *
 * @author 荔枝源码
 */
public interface ErpFinanceReceiptService {

    /**
     * 创建收款单
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createFinanceReceipt(@Valid ErpFinanceReceiptSaveReqVO createReqVO);

    /**
     * 更新收款单
     *
     * @param updateReqVO 更新信息
     */
    void updateFinanceReceipt(@Valid ErpFinanceReceiptSaveReqVO updateReqVO);

    /**
     * 更新收款单的状态
     *
     * @param id 编号
     * @param status 状态
     */

    /**
     * 提交财务收款审批
     *
     * @param id     编号
     * @param userId 发起人编号
     */
    void submitFinanceReceiptAudit(Long id, Long userId);

    /**
     * 财务收款反审批
     *
     * <p>状态回退到「未提交」，并回滚审批通过时的业务副作用。流程实例历史保留。
     *
     * @param id 编号
     */
    void cancelFinanceReceiptAudit(Long id);

    /**
     * 更新财务收款的审批结果（BPM 回调）
     *
     * @param id                编号
     * @param auditStatus       审批结果
     * @param processInstanceId 流程实例编号
     */
    void updateFinanceReceiptAuditStatus(Long id, Integer auditStatus, String processInstanceId);
    void updateFinanceReceiptStatus(Long id, Integer status);

    /**
     * 删除收款单
     *
     * @param ids 编号数组
     */
    void deleteFinanceReceipt(List<Long> ids);

    /**
     * 获得收款单
     *
     * @param id 编号
     * @return 收款单
     */
    ErpFinanceReceiptDO getFinanceReceipt(Long id);

    /**
     * 获得收款单分页
     *
     * @param pageReqVO 分页查询
     * @return 收款单分页
     */
    PageResult<ErpFinanceReceiptDO> getFinanceReceiptPage(ErpFinanceReceiptPageReqVO pageReqVO);

    // ==================== 应收单 ====================

    /**
     * 获得收款单绑定的应收单列表
     *
     * @param receiptId 收款单编号
     * @return 应收单列表
     */
    List<ErpFinanceReceivableDO> getFinanceReceivableListByReceiptId(Long receiptId);

    /**
     * 获得收款单绑定的应收单 List
     *
     * @param receiptIds 收款单编号数组
     * @return 应收单 List
     */
    List<ErpFinanceReceivableDO> getFinanceReceivableListByReceiptIds(Collection<Long> receiptIds);

    /**
     * 获得收款单编号 Map
     *
     * @param receiptIds 收款单编号数组
     * @return 收款单编号 Map：key 收款单编号；value 收款单号
     */
    Map<Long, String> getFinanceReceiptNoMap(Collection<Long> receiptIds);

}
