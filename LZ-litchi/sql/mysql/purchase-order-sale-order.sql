-- ERP 采购订单关联销售订单

ALTER TABLE `erp_purchase_order`
    ADD COLUMN `sale_order_id` bigint NULL DEFAULT NULL COMMENT '销售订单编号，关联 erp_sale_order.id' AFTER `status`,
    ADD COLUMN `sale_order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '销售订单号' AFTER `sale_order_id`;
