package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.purchase.ErpPurchaseInService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * PurchaseIn 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpPurchaseInAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpPurchaseInService purchaseInService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.PURCHASE_IN;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        purchaseInService.updatePurchaseInAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}