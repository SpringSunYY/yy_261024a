package com.lz.framework.common.biz.audit.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 审批流程实例记录
 *
 * <p>用于保存单据的审批流程实例历史，以 JSON 数组的形式存储在单据的
 * {@code process_instance_ids} 字段中。
 *
 * <p>说明：
 * <ul>
 *     <li>每次提交审批，会创建新的流程实例，并追加到数组末尾；</li>
 *     <li>反审批不会删除历史记录，只是状态回退到「未提交」；</li>
 *     <li>默认使用最新提交的流程实例作为当前生效的审批流程。</li>
 * </ul>
 *
 * @author YY
 */
@Data
public class AuditProcessInstanceRecord {

    /**
     * 流程实例的编号
     */
    private String processInstanceId;

    /**
     * 流程定义的 Key
     */
    private String processDefinitionKey;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 审批结果，取值参考 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}
     */
    private Integer auditStatus;

    /**
     * 备注，例如反审批原因
     */
    private String remark;

}
