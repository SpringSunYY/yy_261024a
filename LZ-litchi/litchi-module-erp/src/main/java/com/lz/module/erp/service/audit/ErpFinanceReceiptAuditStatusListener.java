package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.finance.ErpFinanceReceiptService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * FinanceReceipt 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpFinanceReceiptAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpFinanceReceiptService receiptService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.FINANCE_RECEIPT;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        receiptService.updateFinanceReceiptAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}