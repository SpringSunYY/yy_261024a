-- =============================================
-- 审批改造：统一审批状态 + BPM 流程实例
-- =============================================

-- 1. 合同：新增审批流程实例历史字段
ALTER TABLE `crm_contract`
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 2. ERP 销售订单
ALTER TABLE `erp_sale_order`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 3. ERP 销售出库
ALTER TABLE `erp_sale_out`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 4. ERP 销售退货
ALTER TABLE `erp_sale_return`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 5. ERP 采购订单
ALTER TABLE `erp_purchase_order`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 6. ERP 采购入库
ALTER TABLE `erp_purchase_in`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 7. ERP 采购退货
ALTER TABLE `erp_purchase_return`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 8. ERP 库存入库
ALTER TABLE `erp_stock_in`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 9. ERP 库存出库
ALTER TABLE `erp_stock_out`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 10. ERP 库存调拨
ALTER TABLE `erp_stock_move`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 11. ERP 库存盘点
ALTER TABLE `erp_stock_check`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 12. ERP 财务收款
ALTER TABLE `erp_finance_receipt`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- 13. ERP 财务付款
ALTER TABLE `erp_finance_payment`
    ADD COLUMN `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '工作流编号，当前生效的流程实例' AFTER `status`,
    ADD COLUMN `process_instance_records` tinytext NULL DEFAULT NULL COMMENT '审批流程实例历史记录，JSON 数组' AFTER `process_instance_id`;

-- =============================================
-- 字典：ERP 审批状态统一为公共审批状态
-- 说明：公共审批状态取值参考 CommonAuditStatusEnum
--   0  = 未提交（草稿）
--   10 = 审批中
--   20 = 审核通过
--   30 = 审核不通过
--   40 = 已取消
-- =============================================

-- 14. ERP 审批状态字典：补齐缺失的 0 / 30 / 40，并修正 10 / 20 的名称
UPDATE `system_dict_data`
SET `dict_label` = '审批中', `color` = 'processing', `sort` = 2
WHERE `dict_type` = 'erp_audit_status' AND `value` = '10';

UPDATE `system_dict_data`
SET `dict_label` = '审核通过', `color` = 'success', `sort` = 3
WHERE `dict_type` = 'erp_audit_status' AND `value` = '20';

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 1, '未提交', 'dict.erp_audit_status.0', '0', 'erp_audit_status', 0, 'default', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'erp_audit_status' AND `value` = '0');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 4, '审核不通过', 'dict.erp_audit_status.30', '30', 'erp_audit_status', 0, 'danger', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'erp_audit_status' AND `value` = '30');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5, '已取消', 'dict.erp_audit_status.40', '40', 'erp_audit_status', 0, 'info', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'erp_audit_status' AND `value` = '40');

-- 15. 国际化：ERP 审批状态字典文案
INSERT INTO `infra_i18n_key` (`message_name`, `message_key`, `is_system`, `module_type`, `use_type`, `order_num`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.0', 0, 'system', 7, 7, '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_key` WHERE `message_key` = 'dict.erp_audit_status.0');

INSERT INTO `infra_i18n_key` (`message_name`, `message_key`, `is_system`, `module_type`, `use_type`, `order_num`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.30', 0, 'system', 7, 7, '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_key` WHERE `message_key` = 'dict.erp_audit_status.30');

INSERT INTO `infra_i18n_key` (`message_name`, `message_key`, `is_system`, `module_type`, `use_type`, `order_num`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.40', 0, 'system', 7, 7, '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_key` WHERE `message_key` = 'dict.erp_audit_status.40');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.0', 'zh-CN', '', 0, 'system', 7, '未提交', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.0' AND `locale` = 'zh-CN');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.0', 'en-US', '', 0, 'system', 7, 'Not submitted', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.0' AND `locale` = 'en-US');

-- 15.2 已存在的文案直接修正（10 审批中、20 审核通过）
UPDATE `infra_i18n_message`
SET `message` = '审批中', `updater` = '1', `update_time` = NOW()
WHERE `message_key` = 'dict.erp_audit_status.10' AND `locale` = 'zh-CN';

UPDATE `infra_i18n_message`
SET `message` = 'In approval', `updater` = '1', `update_time` = NOW()
WHERE `message_key` = 'dict.erp_audit_status.10' AND `locale` = 'en-US';

UPDATE `infra_i18n_message`
SET `message` = '审核通过', `updater` = '1', `update_time` = NOW()
WHERE `message_key` = 'dict.erp_audit_status.20' AND `locale` = 'zh-CN';

UPDATE `infra_i18n_message`
SET `message` = 'Approved', `updater` = '1', `update_time` = NOW()
WHERE `message_key` = 'dict.erp_audit_status.20' AND `locale` = 'en-US';

-- 15.3 新增文案（0 / 30 / 40），已存在则跳过
INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.0', 'zh-CN', '', 0, 'system', 7, '未提交', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.0' AND `locale` = 'zh-CN');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.0', 'en-US', '', 0, 'system', 7, 'Not submitted', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.0' AND `locale` = 'en-US');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.30', 'zh-CN', '', 0, 'system', 7, '审核不通过', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.30' AND `locale` = 'zh-CN');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.30', 'en-US', '', 0, 'system', 7, 'Rejected', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.30' AND `locale` = 'en-US');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.40', 'zh-CN', '', 0, 'system', 7, '已取消', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.40' AND `locale` = 'zh-CN');

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict ERP 审批状态', 'dict.erp_audit_status.40', 'en-US', '', 0, 'system', 7, 'Cancelled', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = 'dict.erp_audit_status.40' AND `locale` = 'en-US');

-- =============================================
-- 16. 公共审批状态字典（common_audit_status）
-- 说明：与 CommonAuditStatusEnum 保持一致
--   0  = 未提交（草稿）
--   10 = 审批中
--   20 = 审核通过
--   30 = 审核不通过
--   40 = 已取消
-- =============================================

INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT '公共审批状态', 'common_audit_status', 0, '', '1', NOW(), '1', NOW(), b'0', 0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_type` WHERE `type` = 'common_audit_status');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 1, '未提交', 'dict.common_audit_status.0', '0', 'common_audit_status', 0, 'default', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'common_audit_status' AND `value` = '0');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2, '审批中', 'dict.common_audit_status.10', '10', 'common_audit_status', 0, 'processing', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'common_audit_status' AND `value` = '10');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 3, '审核通过', 'dict.common_audit_status.20', '20', 'common_audit_status', 0, 'success', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'common_audit_status' AND `value` = '20');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 4, '审核不通过', 'dict.common_audit_status.30', '30', 'common_audit_status', 0, 'danger', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'common_audit_status' AND `value` = '30');

INSERT INTO `system_dict_data` (`sort`, `dict_label`, `dict_key`, `value`, `dict_type`, `status`, `color`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 5, '已取消', 'dict.common_audit_status.40', '40', 'common_audit_status', 0, 'info', '', '1', NOW(), '1', NOW(), b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `system_dict_data` WHERE `dict_type` = 'common_audit_status' AND `value` = '40');

-- 16.2 国际化文案
INSERT INTO `infra_i18n_key` (`message_name`, `message_key`, `is_system`, `module_type`, `use_type`, `order_num`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict 公共审批状态', CONCAT('dict.common_audit_status.', v.value), 0, 'system', 7, 7, '', '1', NOW(), '1', NOW(), b'0'
FROM (SELECT '0' AS value UNION ALL SELECT '10' UNION ALL SELECT '20' UNION ALL SELECT '30' UNION ALL SELECT '40') v
WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_key` WHERE `message_key` = CONCAT('dict.common_audit_status.', v.value));

INSERT INTO `infra_i18n_message` (`message_name`, `message_key`, `locale`, `locale_target`, `is_system`, `module_type`, `use_type`, `message`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 'dict 公共审批状态', CONCAT('dict.common_audit_status.', v.value), v.locale, '', 0, 'system', 7, v.message, '', '1', NOW(), '1', NOW(), b'0'
FROM (
    SELECT '0' AS value, 'zh-CN' AS locale, '未提交' AS message
    UNION ALL SELECT '0', 'en-US', 'Not submitted'
    UNION ALL SELECT '10', 'zh-CN', '审批中'
    UNION ALL SELECT '10', 'en-US', 'In approval'
    UNION ALL SELECT '20', 'zh-CN', '审核通过'
    UNION ALL SELECT '20', 'en-US', 'Approved'
    UNION ALL SELECT '30', 'zh-CN', '审核不通过'
    UNION ALL SELECT '30', 'en-US', 'Rejected'
    UNION ALL SELECT '40', 'zh-CN', '已取消'
    UNION ALL SELECT '40', 'en-US', 'Cancelled'
) v
WHERE NOT EXISTS (SELECT 1 FROM `infra_i18n_message` WHERE `message_key` = CONCAT('dict.common_audit_status.', v.value) AND `locale` = v.locale);

-- =============================================
-- 17. BPM 流程模型：业务表单的「表单查看路由」配置参考
-- 说明：在 [工作流程 -> 流程管理 -> 流程模型] 中新建/编辑流程时，
--       表单类型选择「业务表单」，表单查看路由填写下面对应的值。
--       注意：路径是相对 src/views 开始的 Vue 文件路径。
-- =============================================
--   流程标识                  表单查看路由
--   crm-contract-audit        crm/contract/modules/detail-info.vue
--   erp-sale-order-audit      erp/sale/order/modules/detail-info.vue
--   erp-sale-out-audit        erp/sale/out/modules/detail-info.vue
--   erp-sale-return-audit     erp/sale/return/modules/detail-info.vue
--   erp-purchase-order-audit  erp/purchase/order/modules/detail-info.vue
--   erp-purchase-in-audit     erp/purchase/in/modules/detail-info.vue
--   erp-purchase-return-audit erp/purchase/return/modules/detail-info.vue
--   erp-stock-in-audit        erp/stock/in/modules/detail-info.vue
--   erp-stock-out-audit       erp/stock/out/modules/detail-info.vue
--   erp-stock-move-audit      erp/stock/move/modules/detail-info.vue
--   erp-stock-check-audit     erp/stock/check/modules/detail-info.vue
--   erp-finance-receipt-audit erp/finance/receipt/modules/detail-info.vue
--   erp-finance-payment-audit erp/finance/payment/modules/detail-info.vue
