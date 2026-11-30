package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.purchase.ErpPurchaseOrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * PurchaseOrder 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpPurchaseOrderAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpPurchaseOrderService purchaseOrderService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.PURCHASE_ORDER;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        purchaseOrderService.updatePurchaseOrderAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}