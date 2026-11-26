package com.lz.module.crm.service.contract;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjUtil;
import com.lz.framework.common.biz.erp.product.ErpProductCommonApi;
import com.lz.framework.common.biz.erp.product.dto.ErpProductCommonVO;
import com.lz.framework.common.biz.erp.sale.ErpSaleOrderCommonApi;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderSaveCommonDTO;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.number.MoneyUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.common.util.object.ObjectUtils;
import com.lz.module.bpm.api.task.BpmProcessInstanceApi;
import com.lz.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractPageReqVO;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractSaveReqVO;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractTransferReqVO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractConfigDO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractDO;
import com.lz.module.crm.dal.mysql.contract.CrmContractMapper;
import com.lz.module.crm.dal.redis.no.CrmNoRedisDAO;
import com.lz.module.crm.enums.common.CrmAuditStatusEnum;
import com.lz.module.crm.enums.common.CrmBizTypeEnum;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import com.lz.module.crm.framework.permission.core.annotations.CrmPermission;
import com.lz.module.crm.service.business.CrmBusinessService;
import com.lz.module.crm.service.contact.CrmContactService;
import com.lz.module.crm.service.customer.CrmCustomerService;
import com.lz.module.crm.service.permission.CrmPermissionService;
import com.lz.module.crm.service.permission.bo.CrmPermissionCreateReqBO;
import com.lz.module.crm.service.permission.bo.CrmPermissionTransferReqBO;
import com.lz.module.crm.service.product.CrmProductService;
import com.lz.module.crm.service.receivable.CrmReceivableService;
import com.lz.module.system.api.user.AdminUserApi;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.crm.enums.ErrorCodeConstants.*;
import static com.lz.module.crm.enums.LogRecordConstants.*;
import static com.lz.module.crm.util.CrmAuditStatusUtils.convertBpmResultToAuditStatus;

/**
 * CRM 合同 Service 实现类
 *
 * @author dhb52
 */
@Service
@Validated
@Slf4j
public class CrmContractServiceImpl implements CrmContractService {

    /**
     * BPM 合同审批流程标识
     */
    public static final String BPM_PROCESS_DEFINITION_KEY = "crm-contract-audit";

    @Resource
    private CrmContractMapper contractMapper;

    @Resource
    private CrmNoRedisDAO noRedisDAO;

    @Resource
    private CrmPermissionService crmPermissionService;
    @Resource
    private CrmProductService productService;
    @Resource
    private CrmCustomerService customerService;
    @Resource
    private CrmBusinessService businessService;
    @Resource
    private CrmContactService contactService;
    @Resource
    private CrmContractConfigService contractConfigService;
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private CrmReceivableService receivableService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private BpmProcessInstanceApi bpmProcessInstanceApi;
    /**
     * ERP 产品 API：合同的产品使用 ERP 产品
     */
    @Resource
    private ErpProductCommonApi erpProductApi;
    /**
     * ERP 销售订单 API：合同与销售订单一体化，共用 ERP 销售订单项
     */
    @Resource
    private ErpSaleOrderCommonApi erpSaleOrderApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_CREATE_SUB_TYPE, bizNo = "{{#contract.id}}",
            success = CRM_CONTRACT_CREATE_SUCCESS)
    public Long createContract(CrmContractSaveReqVO createReqVO, Long userId) {
        // 1.1 校验关联字段
        validateRelationDataExists(createReqVO);
        // 1.2 校验产品项的有效性
        validateContractProducts(createReqVO.getProducts());
        // 1.3 生成序号
        String no = noRedisDAO.generate(CrmNoRedisDAO.CONTRACT_NO_PREFIX);
        if (contractMapper.selectByNo(no) != null) {
            throw exception(CONTRACT_NO_EXISTS);
        }

        // 2.1 插入合同
        CrmContractDO contract = BeanUtils.toBean(createReqVO, CrmContractDO.class).setNo(no);
        contractMapper.insert(contract);
        // 2.2 创建关联的 ERP 销售订单（同时创建其订单项），并回写销售订单编号
        Long saleOrderId = createOrUpdateSaleOrder(createReqVO, contract.getId(), null);
        contractMapper.updateById(new CrmContractDO().setId(contract.getId()).setErpSaleOrderId(saleOrderId));
        contract.setErpSaleOrderId(saleOrderId);
        // 2.3 计算合同金额
        calculateTotalPrice(contract, createReqVO.getProducts());
        contractMapper.updateById(new CrmContractDO().setId(contract.getId())
                .setTotalProductPrice(contract.getTotalProductPrice()).setTotalPrice(contract.getTotalPrice()));

        // 3. 创建数据权限
        crmPermissionService.createPermission(new CrmPermissionCreateReqBO().setUserId(contract.getOwnerUserId())
                .setBizType(CrmBizTypeEnum.CRM_CONTRACT.getType()).setBizId(contract.getId())
                .setLevel(CrmPermissionLevelEnum.OWNER.getLevel()));

        // 4. 记录操作日志上下文
        LogRecordContext.putVariable("contract", contract);
        return contract.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = CRM_CONTRACT_UPDATE_SUCCESS)
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#updateReqVO.id", level = CrmPermissionLevelEnum.WRITE)
    public void updateContract(CrmContractSaveReqVO updateReqVO) {
        Assert.notNull(updateReqVO.getId(), "合同编号不能为空");
        updateReqVO.setOwnerUserId(null); // 不允许更新的字段
        // 1.1 校验存在
        CrmContractDO contract = validateContractExists(updateReqVO.getId());
        // 1.2 只有草稿、审批中，可以编辑；
        if (!ObjectUtils.equalsAny(contract.getAuditStatus(), CrmAuditStatusEnum.DRAFT.getStatus(),
                CrmAuditStatusEnum.PROCESS.getStatus())) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }
        // 1.3 校验产品项的有效性
        validateContractProducts(updateReqVO.getProducts());
        // 1.4 校验关联字段
        validateRelationDataExists(updateReqVO);

        // 2.1 更新关联的 ERP 销售订单（同时更新其订单项）
        createOrUpdateSaleOrder(updateReqVO, contract.getId(), contract.getErpSaleOrderId());
        // 2.2 更新合同
        CrmContractDO updateObj = BeanUtils.toBean(updateReqVO, CrmContractDO.class);
        calculateTotalPrice(updateObj, updateReqVO.getProducts());
        contractMapper.updateById(updateObj);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(contract, CrmContractSaveReqVO.class));
        LogRecordContext.putVariable("contractName", contract.getName());
    }

    /**
     * 创建或更新关联的 ERP 销售订单
     *
     * <p>合同与销售订单为「同时创建、同时修改」的一体化数据：
     * <ul>
     *     <li>创建场景：不存在销售订单编号时，创建销售订单；</li>
     *     <li>更新场景：已存在销售订单编号时，更新销售订单。</li>
     * </ul>
     * 销售订单项（erp_sale_order_items）通过 crm_contract_id 与合同关联，合同与订单项共用。
     *
     * @param reqVO            请求信息
     * @param crmContractId   CRM 合同编号
     * @param erpSaleOrderId  ERP 销售订单编号，为空表示需要新建
     * @return ERP 销售订单编号
     */
    private Long createOrUpdateSaleOrder(CrmContractSaveReqVO reqVO, Long crmContractId, Long erpSaleOrderId) {
        ErpSaleOrderSaveCommonDTO saleOrderDTO = buildSaleOrderDTO(reqVO, crmContractId);
        if (erpSaleOrderId != null) {
            // 1. 更新场景
            saleOrderDTO.setId(erpSaleOrderId);
            erpSaleOrderApi.updateSaleOrder(saleOrderDTO);
            return erpSaleOrderId;
        }
        // 2. 创建场景
        return erpSaleOrderApi.createSaleOrder(saleOrderDTO);
    }

    /**
     * 构建 ERP 销售订单保存 DTO
     *
     * @param reqVO          合同请求信息
     * @param crmContractId  CRM 合同编号
     * @return ERP 销售订单保存 DTO
     */
    private ErpSaleOrderSaveCommonDTO buildSaleOrderDTO(CrmContractSaveReqVO reqVO, Long crmContractId) {
        ErpSaleOrderSaveCommonDTO saleOrderDTO = new ErpSaleOrderSaveCommonDTO();
        saleOrderDTO.setCrmContractId(crmContractId);
        saleOrderDTO.setCustomerId(reqVO.getCustomerId());
        saleOrderDTO.setOrderTime(reqVO.getOrderDate());
        saleOrderDTO.setSaleUserId(reqVO.getSaleUserId());
        saleOrderDTO.setAccountId(reqVO.getAccountId());
        saleOrderDTO.setDiscountPercent(reqVO.getDiscountPercent());
        saleOrderDTO.setDepositPrice(reqVO.getDepositPrice());
        saleOrderDTO.setFileUrl(reqVO.getFileUrl());
        saleOrderDTO.setRemark(reqVO.getRemark());
        // 订单项：与合同的产品列表一一对应
        if (CollUtil.isNotEmpty(reqVO.getProducts())) {
            saleOrderDTO.setItems(convertList(reqVO.getProducts(), product -> {
                ErpSaleOrderSaveCommonDTO.Item item = new ErpSaleOrderSaveCommonDTO.Item();
                item.setId(product.getId());
                item.setCrmContractId(crmContractId);
                item.setProductId(product.getProductId());
                item.setProductUnitId(product.getProductUnitId());
                item.setProductPrice(product.getProductPrice());
                item.setCount(product.getCount());
                item.setTaxPercent(product.getTaxPercent());
                item.setRemark(product.getRemark());
                return item;
            }));
        }
        return saleOrderDTO;
    }

    /**
     * 校验关联数据是否存在
     *
     * @param reqVO 请求
     */
    private void validateRelationDataExists(CrmContractSaveReqVO reqVO) {
        // 1. 校验客户
        if (reqVO.getCustomerId() != null) {
            customerService.validateCustomer(reqVO.getCustomerId());
        }
        // 2. 校验负责人
        if (reqVO.getOwnerUserId() != null) {
            adminUserApi.validateUser(reqVO.getOwnerUserId());
        }
        // 3. 如果有关联商机，则需要校验存在
        if (reqVO.getBusinessId() != null) {
            businessService.validateBusiness(reqVO.getBusinessId());
        }
        // 4. 校验签约相关字段
        if (reqVO.getSignContactId() != null) {
            contactService.validateContact(reqVO.getSignContactId());
        }
        if (reqVO.getSignUserId() != null) {
            adminUserApi.validateUser(reqVO.getSignUserId());
        }
    }

    /**
     * 校验合同产品的有效性
     *
     * <p>合同的产品使用 ERP 产品（erp_product）
     *
     * @param list 产品列表
     */
    private void validateContractProducts(List<CrmContractSaveReqVO.Product> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        // 1. 校验 ERP 产品存在
        erpProductApi.validateProductList(convertSet(list, CrmContractSaveReqVO.Product::getProductId));
    }

    /**
     * 计算合同金额
     *
     * <p>合同金额 = 产品总额 - 折扣金额，与 ERP 销售订单保持一致的口径
     *
     * @param contract 合同
     * @param products 产品列表
     */
    private void calculateTotalPrice(CrmContractDO contract, List<CrmContractSaveReqVO.Product> products) {
        if (CollUtil.isEmpty(products)) {
            contract.setTotalProductPrice(BigDecimal.ZERO);
            contract.setTotalPrice(BigDecimal.ZERO);
            return;
        }
        // 1. 产品总金额
        BigDecimal totalProductPrice = getSumValue(products, product ->
                MoneyUtils.priceMultiply(product.getProductPrice(), product.getCount()), BigDecimal::add, BigDecimal.ZERO);
        contract.setTotalProductPrice(totalProductPrice);
        // 2. 折扣金额
        BigDecimal discountPrice = contract.getDiscountPercent() == null ? BigDecimal.ZERO
                : MoneyUtils.priceMultiplyPercent(totalProductPrice, contract.getDiscountPercent());
        // 3. 合同金额
        contract.setTotalPrice(totalProductPrice.subtract(discountPrice));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = CRM_CONTRACT_DELETE_SUCCESS)
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#id", level = CrmPermissionLevelEnum.OWNER)
    public void deleteContract(Long id) {
        // 1.1 校验存在
        CrmContractDO contract = validateContractExists(id);
        // 1.2 如果被 CrmReceivableDO 所使用，则不允许删除
        if (receivableService.getReceivableCountByContractId(contract.getId()) > 0) {
            throw exception(CONTRACT_DELETE_FAIL);
        }

        // 2.1 删除合同
        contractMapper.deleteById(id);
        // 2.2 删除数据权限
        crmPermissionService.deletePermission(CrmBizTypeEnum.CRM_CONTRACT.getType(), id);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("contractName", contract.getName());
    }

    private CrmContractDO validateContractExists(Long id) {
        CrmContractDO contract = contractMapper.selectById(id);
        if (contract == null) {
            throw exception(CONTRACT_NOT_EXISTS);
        }
        return contract;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_TRANSFER_SUB_TYPE, bizNo = "{{#reqVO.id}}",
            success = CRM_CONTRACT_TRANSFER_SUCCESS)
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#reqVO.id", level = CrmPermissionLevelEnum.OWNER)
    public void transferContract(CrmContractTransferReqVO reqVO, Long userId) {
        // 1. 校验合同是否存在
        CrmContractDO contract = validateContractExists(reqVO.getId());

        // 2.1 数据权限转移
        crmPermissionService.transferPermission(new CrmPermissionTransferReqBO(userId, CrmBizTypeEnum.CRM_CONTRACT.getType(),
                reqVO.getId(), reqVO.getNewOwnerUserId(), reqVO.getOldOwnerPermissionLevel()));
        // 2.2 设置负责人
        contractMapper.updateById(new CrmContractDO().setId(reqVO.getId()).setOwnerUserId(reqVO.getNewOwnerUserId()));

        // 3. 记录转移日志
        LogRecordContext.putVariable("contract", contract);
    }

    @Override
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_FOLLOW_UP_SUB_TYPE, bizNo = "{{#id}}",
            success = CRM_CONTRACT_FOLLOW_UP_SUCCESS)
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#id", level = CrmPermissionLevelEnum.WRITE)
    public void updateContractFollowUp(Long id, LocalDateTime contactNextTime, String contactLastContent) {
        // 1. 校验存在
        CrmContractDO contract = validateContractExists(id);

        // 2. 更新联系人的跟进信息
        contractMapper.updateById(new CrmContractDO().setId(id).setContactLastTime(LocalDateTime.now()));

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("contractName", contract.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_SUBMIT_SUB_TYPE, bizNo = "{{#id}}",
            success = CRM_CONTRACT_SUBMIT_SUCCESS)
    public void submitContract(Long id, Long userId) {
        // 1. 校验合同是否在审批
        CrmContractDO contract = validateContractExists(id);
        if (ObjUtil.notEqual(contract.getAuditStatus(), CrmAuditStatusEnum.DRAFT.getStatus())) {
            throw exception(CONTRACT_SUBMIT_FAIL_NOT_DRAFT);
        }

        // 2. 创建合同审批流程实例
        String processInstanceId = bpmProcessInstanceApi.createProcessInstance(userId, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey(BPM_PROCESS_DEFINITION_KEY).setBusinessKey(String.valueOf(id)));

        // 3. 更新合同工作流编号
        contractMapper.updateById(new CrmContractDO().setId(id).setProcessInstanceId(processInstanceId)
                .setAuditStatus(CrmAuditStatusEnum.PROCESS.getStatus()));

        // 3. 记录日志
        LogRecordContext.putVariable("contractName", contract.getName());
    }

    @Override
    public void updateContractAuditStatus(Long id, Integer bpmResult) {
        // 1.1 校验合同是否存在
        CrmContractDO contract = validateContractExists(id);
        // 1.2 只有审批中，可以更新审批结果
        if (ObjUtil.notEqual(contract.getAuditStatus(), CrmAuditStatusEnum.PROCESS.getStatus())) {
            log.error("[updateContractAuditStatus][contract({}) 不处于审批中，无法更新审批结果({})]",
                    contract.getId(), bpmResult);
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 更新合同审批结果
        Integer auditStatus = convertBpmResultToAuditStatus(bpmResult);
        contractMapper.updateById(new CrmContractDO().setId(id).setAuditStatus(auditStatus));
    }

    @Override
    public void updateContractAuditStatusByAuditStatus(Long id, Integer auditStatus) {
        // 1.1 校验合同是否存在
        validateContractExists(id);
        // 1.2 更新合同审批状态
        contractMapper.updateById(new CrmContractDO().setId(id).setAuditStatus(auditStatus));
    }

    // ======================= 查询相关 =======================

    @Override
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#id", level = CrmPermissionLevelEnum.READ)
    public CrmContractDO getContract(Long id) {
        return contractMapper.selectById(id);
    }

    @Override
    public CrmContractDO validateContract(Long id) {
        return validateContractExists(id);
    }

    @Override
    public List<CrmContractDO> getContractList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return ListUtil.empty();
        }
        return contractMapper.selectByIds(ids);
    }

    @Override
    public PageResult<CrmContractDO> getContractPage(CrmContractPageReqVO pageReqVO, Long userId) {
        // 1. 即将到期，需要查询合同配置
        CrmContractConfigDO config = null;
        if (CrmContractPageReqVO.EXPIRY_TYPE_ABOUT_TO_EXPIRE.equals(pageReqVO.getExpiryType())) {
            config = contractConfigService.getContractConfig();
            if (config != null && Boolean.FALSE.equals(config.getNotifyEnabled())) {
                config = null;
            }
            if (config == null) {
                return PageResult.empty();
            }
        }
        // 2. 查询分页
        return contractMapper.selectPage(pageReqVO, userId, config);
    }

    @Override
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CUSTOMER, bizId = "#pageReqVO.customerId", level = CrmPermissionLevelEnum.READ)
    public PageResult<CrmContractDO> getContractPageByCustomerId(CrmContractPageReqVO pageReqVO) {
        return contractMapper.selectPageByCustomerId(pageReqVO);
    }

    @Override
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_BUSINESS, bizId = "#pageReqVO.businessId", level = CrmPermissionLevelEnum.READ)
    public PageResult<CrmContractDO> getContractPageByBusinessId(CrmContractPageReqVO pageReqVO) {
        return contractMapper.selectPageByBusinessId(pageReqVO);
    }

    @Override
    public Long getContractCountByContactId(Long contactId) {
        return contractMapper.selectCountByContactId(contactId);
    }

    @Override
    public Long getContractCountByCustomerId(Long customerId) {
        return contractMapper.selectCount(CrmContractDO::getCustomerId, customerId);
    }

    @Override
    public Long getContractCountByBusinessId(Long businessId) {
        return contractMapper.selectCountByBusinessId(businessId);
    }

    @Override
    public List<ErpSaleOrderCommonVO.Item> getContractProductListByContractId(Long contractId) {
        return erpSaleOrderApi.getSaleOrderItemListByContractId(contractId);
    }

    @Override
    public Long getAuditContractCount(Long userId) {
        return contractMapper.selectCountByAudit(userId);
    }

    @Override
    public Long getRemindContractCount(Long userId) {
        CrmContractConfigDO config = contractConfigService.getContractConfig();
        if (config == null || Boolean.FALSE.equals(config.getNotifyEnabled())) {
            return 0L;
        }
        return contractMapper.selectCountByRemind(userId, config);
    }

    @Override
    public List<CrmContractDO> getContractListByCustomerIdOwnerUserId(Long customerId, Long ownerUserId) {
        return contractMapper.selectListByCustomerIdOwnerUserId(customerId, ownerUserId);
    }

}
