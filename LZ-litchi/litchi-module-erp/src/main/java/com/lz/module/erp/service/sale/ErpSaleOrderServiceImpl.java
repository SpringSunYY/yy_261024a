package com.lz.module.erp.service.sale;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.biz.crm.customer.CrmCustomerCommonApi;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderPageReqVO;
import com.lz.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderDO;
import com.lz.module.erp.dal.dataobject.sale.ErpSaleOrderItemsDO;
import com.lz.module.erp.dal.mysql.sale.ErpSaleOrderMapper;
import com.lz.module.erp.dal.redis.no.ErpNoRedisDAO;
import com.lz.module.erp.service.finance.ErpAccountService;
import com.lz.module.system.api.user.AdminUserApi;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.erp.enums.ErrorCodeConstants.*;

// TODO YY：记录操作日志

/**
 * ERP 销售订单 Service 实现类
 *
 * @author 荔枝源码
 */
@Service
@Validated
public class ErpSaleOrderServiceImpl implements ErpSaleOrderService {

    @Resource
    private ErpSaleOrderMapper saleOrderMapper;

    @Resource
    private ErpNoRedisDAO noRedisDAO;

    @Resource
    private CrmCustomerCommonApi crmCustomerApi;
    @Resource
    private ErpAccountService accountService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private ErpSaleOrderItemsService saleOrderItemsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleOrder(ErpSaleOrderSaveReqVO createReqVO) {
        // 1.1 构建订单项（发货通知单）
        List<ErpSaleOrderItemsDO> saleOrderItems = saleOrderItemsService.buildSaleOrderItems(createReqVO.getItems());
        // 1.2 校验客户
        crmCustomerApi.validateCustomer(createReqVO.getCustomerId());
        // 1.3 校验结算账户
        if (createReqVO.getAccountId() != null) {
            accountService.validateAccount(createReqVO.getAccountId());
        }
        // 1.4 校验销售人员
        if (createReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(createReqVO.getSaleUserId());
        }
        // 1.5 生成订单号，并校验唯一性
        String no = noRedisDAO.generate(ErpNoRedisDAO.SALE_ORDER_NO_PREFIX);
        if (saleOrderMapper.selectByNo(no) != null) {
            throw exception(SALE_ORDER_NO_EXISTS);
        }

        // 2.1 插入订单
        //     注意：合同与销售订单一体化，订单的审核状态即合同的审批状态，
        //     所以初始状态为「未提交」（草稿），与合同保持一致
        ErpSaleOrderDO saleOrder = BeanUtils.toBean(createReqVO, ErpSaleOrderDO.class, in -> in
                .setNo(no).setStatus(CommonAuditStatusEnum.DRAFT.getStatus()));
        calculateTotalPrice(saleOrder, saleOrderItems);
        saleOrderMapper.insert(saleOrder);
        // 2.2 插入订单项（发货通知单）
        saleOrderItemsService.createSaleOrderItems(saleOrder.getId(), saleOrderItems);
        return saleOrder.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrder(ErpSaleOrderSaveReqVO updateReqVO) {
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(updateReqVO.getId());
        if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOrder.getStatus())) {
            throw exception(SALE_ORDER_UPDATE_FAIL_APPROVE, saleOrder.getNo());
        }
        // 1.2 校验客户
        crmCustomerApi.validateCustomer(updateReqVO.getCustomerId());
        // 1.3 校验结算账户
        if (updateReqVO.getAccountId() != null) {
            accountService.validateAccount(updateReqVO.getAccountId());
        }
        // 1.4 校验销售人员
        if (updateReqVO.getSaleUserId() != null) {
            adminUserApi.validateUser(updateReqVO.getSaleUserId());
        }
        // 1.5 构建订单项（发货通知单）
        List<ErpSaleOrderItemsDO> saleOrderItems = saleOrderItemsService.buildSaleOrderItems(updateReqVO.getItems());

        // 2.1 更新订单
        ErpSaleOrderDO updateObj = BeanUtils.toBean(updateReqVO, ErpSaleOrderDO.class);
        calculateTotalPrice(updateObj, saleOrderItems);
        saleOrderMapper.updateById(updateObj);
        // 2.2 更新订单项（发货通知单）
        saleOrderItemsService.updateSaleOrderItems(updateReqVO.getId(), saleOrderItems);
        // 2.3 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(updateReqVO.getId(), saleOrder.getStatus());
    }

    private void calculateTotalPrice(ErpSaleOrderDO saleOrder, List<ErpSaleOrderItemsDO> saleOrderItems) {
        saleOrder.setTotalCount(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getCount, BigDecimal::add));
        saleOrder.setTotalProductPrice(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getTotalPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOrder.setTotalTaxPrice(getSumValue(saleOrderItems, ErpSaleOrderItemsDO::getTaxPrice, BigDecimal::add, BigDecimal.ZERO));
        saleOrder.setTotalPrice(saleOrder.getTotalProductPrice().add(saleOrder.getTotalTaxPrice()));
        // 计算优惠价格
        if (saleOrder.getDiscountPercent() == null) {
            saleOrder.setDiscountPercent(BigDecimal.ZERO);
        }
        saleOrder.setDiscountPrice(MoneyUtils.priceMultiplyPercent(saleOrder.getTotalPrice(), saleOrder.getDiscountPercent()));
        saleOrder.setTotalPrice(saleOrder.getTotalPrice().subtract(saleOrder.getDiscountPrice()));
    }

    @Override
    public void validateSaleOrderCanCancelAudit(Long id) {
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 存在销售出库单，无法反审批
        if (saleOrder.getOutCount() != null
                && saleOrder.getOutCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_OUT);
        }
        // 存在销售退货单，无法反审批
        if (saleOrder.getReturnCount() != null
                && saleOrder.getReturnCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_RETURN);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderAuditStatus(Long id, Integer auditStatus, String processInstanceId) {
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 1.2 更新订单状态
        //     注意：合同的审批结果由 CRM 侧统一同步过来（合同与销售订单一体化），
        //     这里不再反向回调合同，避免循环调用
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(auditStatus));
        // 1.3 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, auditStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderStatus(Long id, Integer status) {
        boolean approve = CommonAuditStatusEnum.APPROVE.getStatus().equals(status);
        // 1.1 校验存在
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        // 1.2 校验状态
        if (saleOrder.getStatus().equals(status)) {
            throw exception(approve ? SALE_ORDER_APPROVE_FAIL : SALE_ORDER_PROCESS_FAIL);
        }
        // 1.3 存在销售出库单，无法反审核
        if (!approve && saleOrder.getOutCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_OUT);
        }
        // 1.4 存在销售退货单，无法反审核
        if (!approve && saleOrder.getReturnCount().compareTo(BigDecimal.ZERO) > 0) {
            throw exception(SALE_ORDER_PROCESS_FAIL_EXISTS_RETURN);
        }

        // 2. 更新状态
        int updateCount = saleOrderMapper.updateByIdAndStatus(id, saleOrder.getStatus(),
                new ErpSaleOrderDO().setStatus(status));
        if (updateCount == 0) {
            throw exception(approve ? SALE_ORDER_APPROVE_FAIL : SALE_ORDER_PROCESS_FAIL);
        }
        // 3. 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, status);
        // 4. 注意：合同与销售订单共用同一审批状态，该状态由合同侧统一同步。
        //    这里不再反向回调合同，避免出现循环调用或两个审批入口。
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSaleOrderStatusOnly(Long id, Integer status) {
        // 1. 校验存在
        validateSaleOrderExists(id);
        // 2. 更新状态
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setStatus(status));
        // 3. 同步发货通知单的审核状态，与订单审核状态保持一致
        saleOrderItemsService.updateSaleOrderItemsStatus(id, status);
    }

    @Override
    public void updateSaleOrderOutCount(Long id, Map<Long, BigDecimal> outCountMap) {
        // 1. 更新发货通知单的出库数量与出库状态
        saleOrderItemsService.updateSaleOrderItemsOutCount(id, outCountMap);
        // 2. 更新销售订单
        BigDecimal totalOutCount = getSumValue(outCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(id).setOutCount(totalOutCount));
    }

    @Override
    public void updateSaleOrderReturnCount(Long orderId, Map<Long, BigDecimal> returnCountMap) {
        // 1. 更新发货通知单的退货数量与退货状态
        saleOrderItemsService.updateSaleOrderItemsReturnCount(orderId, returnCountMap);
        // 2. 更新销售订单
        BigDecimal totalReturnCount = getSumValue(returnCountMap.values(), value -> value, BigDecimal::add, BigDecimal.ZERO);
        saleOrderMapper.updateById(new ErpSaleOrderDO().setId(orderId).setReturnCount(totalReturnCount));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSaleOrder(List<Long> ids) {
        // 1. 校验不处于已审批
        List<ErpSaleOrderDO> saleOrders = saleOrderMapper.selectByIds(ids);
        if (CollUtil.isEmpty(saleOrders)) {
            return;
        }
        saleOrders.forEach(saleOrder -> {
            if (CommonAuditStatusEnum.APPROVE.getStatus().equals(saleOrder.getStatus())) {
                throw exception(SALE_ORDER_DELETE_FAIL_APPROVE, saleOrder.getNo());
            }
        });

        // 2. 遍历删除，并记录操作日志
        saleOrders.forEach(saleOrder -> {
            // 2.1 删除订单
            saleOrderMapper.deleteById(saleOrder.getId());
            // 2.2 删除订单项（发货通知单）
            saleOrderItemsService.deleteSaleOrderItemsByOrderId(saleOrder.getId());
        });
    }

    private ErpSaleOrderDO validateSaleOrderExists(Long id) {
        ErpSaleOrderDO saleOrder = saleOrderMapper.selectById(id);
        if (saleOrder == null) {
            throw exception(SALE_ORDER_NOT_EXISTS);
        }
        return saleOrder;
    }

    @Override
    public ErpSaleOrderDO getSaleOrder(Long id) {
        return saleOrderMapper.selectById(id);
    }

    @Override
    public ErpSaleOrderDO validateSaleOrder(Long id) {
        ErpSaleOrderDO saleOrder = validateSaleOrderExists(id);
        if (ObjectUtil.notEqual(saleOrder.getStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(SALE_ORDER_NOT_APPROVE);
        }
        return saleOrder;
    }

    @Override
    public PageResult<ErpSaleOrderDO> getSaleOrderPage(ErpSaleOrderPageReqVO pageReqVO) {
        return saleOrderMapper.selectPage(pageReqVO);
    }

}
