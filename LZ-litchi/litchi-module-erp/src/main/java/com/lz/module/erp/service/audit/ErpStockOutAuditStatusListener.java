package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.stock.ErpStockOutService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * StockOut 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpStockOutAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpStockOutService stockOutService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.STOCK_OUT;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        stockOutService.updateStockOutAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}