package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.stock.ErpStockInService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * StockIn 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpStockInAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpStockInService stockInService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.STOCK_IN;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        stockInService.updateStockInAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}