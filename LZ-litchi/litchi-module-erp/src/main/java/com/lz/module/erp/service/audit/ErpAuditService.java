package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.audit.AuditProcessInstanceUtils;
import com.lz.module.bpm.api.task.BpmProcessInstanceApi;
import com.lz.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import com.lz.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * ERP 单据审批 Service
 *
 * <p>负责 ERP 各单据的 BPM 审批流程的统一处理：
 * <ul>
 *     <li>提交审批：创建流程实例，状态改为「审批中」，流程实例记录追加到历史中；</li>
 *     <li>审批结果回调：更新单据的审批状态；</li>
 *     <li>反审批：状态回退到「未提交」，流程实例历史保留。</li>
 * </ul>
 *
 * @author YY
 */
@Service
public class ErpAuditService {

    @Resource
    private BpmProcessInstanceApi bpmProcessInstanceApi;

    /**
     * 提交审批
     *
     * @param processDefinitionKey 流程定义的 Key
     * @param bizId                单据编号
     * @param userId               发起人编号
     * @return 新创建的流程实例编号
     */
    public String submitAudit(String processDefinitionKey, Long bizId, Long userId) {
        return bpmProcessInstanceApi.createProcessInstance(userId, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey(processDefinitionKey).setBusinessKey(String.valueOf(bizId)));
    }

    /**
     * 追加流程实例历史记录
     *
     * @param processInstanceRecords 原有的流程实例历史（JSON 数组）
     * @param processInstanceId      新的流程实例编号
     * @param processDefinitionKey   流程定义的 Key
     * @return 新的流程实例历史（JSON 数组）
     */
    public String appendProcessInstance(String processInstanceRecords, String processInstanceId,
                                        String processDefinitionKey) {
        return AuditProcessInstanceUtils.appendRecord(processInstanceRecords, processInstanceId,
                processDefinitionKey, BpmProcessInstanceStatusEnum.RUNNING.getStatus());
    }

    /**
     * 更新流程实例历史记录中的审批结果
     *
     * @param processInstanceRecords 流程实例历史（JSON 数组）
     * @param processInstanceId      流程实例编号
     * @param auditStatus            审批结果
     * @return 新的流程实例历史（JSON 数组）
     */
    public String updateProcessInstanceStatus(String processInstanceRecords, String processInstanceId, Integer auditStatus) {
        return AuditProcessInstanceUtils.updateRecordStatus(processInstanceRecords, processInstanceId, auditStatus);
    }

    /**
     * 获得当前生效的流程实例编号
     *
     * @param processInstanceRecords 流程实例历史（JSON 数组）
     * @return 流程实例编号，不存在时返回 null
     */
    public String getCurrentProcessInstanceId(String processInstanceRecords) {
        return AuditProcessInstanceUtils.getCurrentProcessInstanceId(processInstanceRecords);
    }

    /**
     * 判断是否为「首次审批通过」
     *
     * <p>用于自动生成应付单 / 应收单等业务副作用的场景：
     * 反审批后再次审批通过，历史记录里会有 2 条「通过」，此时不再重复生成。
     *
     * @param processInstanceRecords 流程实例历史（JSON 数组）
     * @return 是否为首次审批通过
     */
    public boolean isFirstApprove(String processInstanceRecords) {
        return AuditProcessInstanceUtils.isFirstApprove(processInstanceRecords);
    }

}
