package com.lz.module.erp.dal.dataobject.sale;

import lombok.*;

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import com.lz.framework.mybatis.core.dataobject.BaseDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductDO;
import com.lz.module.erp.dal.dataobject.product.ErpProductUnitDO;

/**
 * 发货通知单 DO
 *
 * @author 荔枝软件
 */
@TableName("erp_sale_order_items")
@KeySequence("erp_sale_order_items_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpSaleOrderItemsDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;

    /**
     * 状态
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonAuditStatusEnum}
     */
    private Integer status;
    /**
     * 出库状态
     *
     * 枚举 {@link com.lz.module.erp.enums.sale.ErpSaleOrderItemsOutStatusEnum}
     */
    private Integer outStatus;
    /**
     * 退货状态
     *
     * 枚举 {@link com.lz.module.erp.enums.sale.ErpSaleOrderItemsReturnStatusEnum}
     */
    private Integer returnStatus;
    /**
     * CRM 合同编号
     */
    private Long crmContractId;
    /**
     * 销售订单编号
     */
    private Long orderId;
    /**
     * 产品编号
     */
    private Long productId;
    /**
     * 产品单位单位
     */
    private Long productUnitId;
    /**
     * 产品单价
     */
    private BigDecimal productPrice;
    /**
     * 数量
     */
    private BigDecimal count;
    /**
     * 总价
     */
    private BigDecimal totalPrice;
    /**
     * 税率，百分比
     */
    private BigDecimal taxPercent;
    /**
     * 税额，单位：元
     */
    private BigDecimal taxPrice;
    /**
     * 备注
     */
    private String remark;
    /**
     * 销售出库数量
     */
    private BigDecimal outCount;
    /**
     * 销售退货数量
     */
    private BigDecimal returnCount;

    /**
     * 销售订单号
     *
     * 冗余 {@link ErpSaleOrderDO#getNo()}，用于列表与导出时回显真实单号
     */
    @TableField(exist = false)
    private String orderNo;
    /**
     * CRM 合同号
     *
     * 冗余 CRM 合同的编号，用于列表与导出时回显真实单号
     */
    @TableField(exist = false)
    private String crmContractNo;
    /**
     * 产品名称
     *
     * 冗余 {@link ErpProductDO#getName()}，用于列表与导出时回显产品名称
     */
    @TableField(exist = false)
    private String productName;
    /**
     * 产品条码
     *
     * 冗余 {@link ErpProductDO#getBarCode()}，用于列表与导出时回显产品条码
     */
    @TableField(exist = false)
    private String productBarCode;
    /**
     * 产品单位名称
     *
     * 冗余 {@link ErpProductUnitDO#getName()}，用于列表与导出时回显产品单位
     */
    @TableField(exist = false)
    private String productUnitName;

}
