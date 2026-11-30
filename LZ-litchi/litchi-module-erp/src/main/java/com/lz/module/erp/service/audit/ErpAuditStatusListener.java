package com.lz.module.erp.service.audit;

import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import com.lz.module.bpm.api.event.BpmProcessInstanceStatusEventListener;

/**
 * ERP 单据审批结果监听器基类
 *
 * <p>ERP 各单据的审批流程定义 Key 与业务处理，由子类实现。
 *
 * @author YY
 */
public abstract class ErpAuditStatusListener extends BpmProcessInstanceStatusEventListener {

    @Override
    protected abstract void onEvent(BpmProcessInstanceStatusEvent event);

}
