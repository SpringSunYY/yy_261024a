package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.sale.ErpSaleReturnService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * SaleReturn 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpSaleReturnAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpSaleReturnService saleReturnService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.SALE_RETURN;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        saleReturnService.updateSaleReturnAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}