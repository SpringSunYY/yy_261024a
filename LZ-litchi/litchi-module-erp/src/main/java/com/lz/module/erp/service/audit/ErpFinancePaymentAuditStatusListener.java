package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.finance.ErpFinancePaymentService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * FinancePayment 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpFinancePaymentAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpFinancePaymentService paymentService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.FINANCE_PAYMENT;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        paymentService.updateFinancePaymentAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}