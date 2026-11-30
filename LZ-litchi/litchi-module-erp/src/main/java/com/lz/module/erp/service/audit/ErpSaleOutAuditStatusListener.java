package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.erp.enums.ErpAuditConstants;
import com.lz.module.erp.service.sale.ErpSaleOutService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 销售出库审批结果监听器
 *
 * @author YY
 */
@Component
public class ErpSaleOutAuditStatusListener extends ErpAuditStatusListener {

    @Resource
    private ErpSaleOutService saleOutService;

    @Override
    public String getProcessDefinitionKey() {
        return ErpAuditConstants.SALE_OUT;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
        saleOutService.updateSaleOutAuditStatus(Long.parseLong(event.getBusinessKey()),
                event.getStatus(), event.getId());
    }

}
