package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.purchase.ErpPurchaseReturnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * PurchaseReturn 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpPurchaseReturnAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpPurchaseReturnService purchaseReturnService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.PURCHASE_RETURN;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        purchaseReturnService.updatePurchaseReturnAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}