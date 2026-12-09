package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.finance.ErpFinancePayableService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * FinancePayable 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpFinancePayableAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpFinancePayableService payableService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.FINANCE_PAYABLE;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        payableService.updateFinancePayableAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}
