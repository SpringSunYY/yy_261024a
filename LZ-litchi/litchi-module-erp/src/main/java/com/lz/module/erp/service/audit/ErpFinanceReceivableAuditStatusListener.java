package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.finance.ErpFinanceReceivableService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * FinanceReceivable 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpFinanceReceivableAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpFinanceReceivableService receivableService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.FINANCE_RECEIVABLE;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        receivableService.updateFinanceReceivableAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}
