package com.lz.framework.common.biz.audit;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.lz.framework.common.biz.audit.dto.AuditProcessInstanceRecord;
import com.lz.framework.common.util.json.JsonUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 审批流程实例工具类
 *
 * <p>负责单据的审批流程实例历史的读写：
 * <ul>
 *     <li>流程实例历史以 JSON 数组的形式，存储在单据的 {@code process_instance_records} 字段中；</li>
 *     <li>每次提交审批，新建流程实例并追加到数组末尾；</li>
 *     <li>反审批不删除历史记录，只是状态回退到「未提交」；</li>
 *     <li>默认使用数组末尾（最新）的流程实例作为当前生效的审批流程。</li>
 * </ul>
 *
 * @author YY
 */
public class AuditProcessInstanceUtils {

    /**
     * 解析审批流程实例历史
     *
     * @param processInstanceRecords JSON 数组字符串
     * @return 流程实例记录列表，从不返回 null
     */
    public static List<AuditProcessInstanceRecord> parseRecords(String processInstanceRecords) {
        if (StrUtil.isEmpty(processInstanceRecords)) {
            return new ArrayList<>();
        }
        List<AuditProcessInstanceRecord> records = JsonUtils.parseArray(processInstanceRecords, AuditProcessInstanceRecord.class);
        return records == null ? new ArrayList<>() : records;
    }

    /**
     * 序列化审批流程实例历史
     *
     * @param records 流程实例记录列表
     * @return JSON 数组字符串
     */
    public static String toJsonString(List<AuditProcessInstanceRecord> records) {
        if (CollUtil.isEmpty(records)) {
            return null;
        }
        return JsonUtils.toJsonString(records);
    }

    /**
     * 追加一条审批流程实例记录
     *
     * @param processInstanceRecords  原有的 JSON 数组字符串
     * @param processInstanceId   新的流程实例编号
     * @param processDefinitionKey 流程定义的 Key
     * @param auditStatus         审批结果
     * @return 新的 JSON 数组字符串
     */
    public static String appendRecord(String processInstanceRecords, String processInstanceId,
                                      String processDefinitionKey, Integer auditStatus) {
        List<AuditProcessInstanceRecord> records = parseRecords(processInstanceRecords);
        AuditProcessInstanceRecord record = new AuditProcessInstanceRecord();
        record.setProcessInstanceId(processInstanceId);
        record.setProcessDefinitionKey(processDefinitionKey);
        record.setAuditStatus(auditStatus);
        record.setSubmitTime(LocalDateTime.now());
        records.add(record);
        return toJsonString(records);
    }

    /**
     * 获得当前生效的流程实例编号
     *
     * <p>即最新提交的那个流程实例。
     *
     * @param processInstanceRecords JSON 数组字符串
     * @return 流程实例编号，不存在时返回 null
     */
    public static String getCurrentProcessInstanceId(String processInstanceRecords) {
        List<AuditProcessInstanceRecord> records = parseRecords(processInstanceRecords);
        if (CollUtil.isEmpty(records)) {
            return null;
        }
        return records.get(records.size() - 1).getProcessInstanceId();
    }

    /**
     * 获得全部流程实例编号
     *
     * @param processInstanceRecords JSON 数组字符串
     * @return 流程实例编号列表，从不返回 null
     */
    public static List<String> getProcessInstanceIds(String processInstanceRecords) {
        List<AuditProcessInstanceRecord> records = parseRecords(processInstanceRecords);
        List<String> ids = new ArrayList<>(records.size());
        for (AuditProcessInstanceRecord record : records) {
            ids.add(record.getProcessInstanceId());
        }
        return ids;
    }

    /**
     * 更新指定流程实例的审批结果
     *
     * <p>只更新已经存在的记录；不存在时忽略。
     *
     * @param processInstanceRecords JSON 数组字符串
     * @param processInstanceId  流程实例编号
     * @param auditStatus        审批结果
     * @return 新的 JSON 数组字符串
     */
    public static String updateRecordStatus(String processInstanceRecords, String processInstanceId, Integer auditStatus) {
        List<AuditProcessInstanceRecord> records = parseRecords(processInstanceRecords);
        for (AuditProcessInstanceRecord record : records) {
            if (StrUtil.equals(record.getProcessInstanceId(), processInstanceId)) {
                record.setAuditStatus(auditStatus);
            }
        }
        return toJsonString(records);
    }

}
