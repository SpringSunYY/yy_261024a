package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.stock.ErpStockMoveService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * StockMove 审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpStockMoveAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpStockMoveService stockMoveService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.STOCK_MOVE;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        stockMoveService.updateStockMoveAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}