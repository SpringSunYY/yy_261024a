package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.stock.ErpStockCheckService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * StockCheck 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpStockCheckAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpStockCheckService stockCheckService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.STOCK_CHECK;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        stockCheckService.updateStockCheckAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}