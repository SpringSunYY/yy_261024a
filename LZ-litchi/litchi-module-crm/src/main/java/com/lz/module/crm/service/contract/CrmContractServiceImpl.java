package com.lz.module.crm.service.contract;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjUtil;
import com.lz.framework.common.biz.erp.product.ErpProductCommonApi;
import com.lz.framework.common.biz.erp.sale.ErpSaleOrderCommonApi;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderCommonVO;
import com.lz.framework.common.biz.erp.sale.dto.ErpSaleOrderSaveCommonDTO;
import com.lz.framework.common.enums.CommonAuditStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.common.util.object.ObjectUtils;
import com.lz.module.bpm.api.audit.AuditProcessInstanceUtils;
import com.lz.module.bpm.api.task.BpmProcessInstanceApi;
import com.lz.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import com.lz.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractPageReqVO;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractSaveReqVO;
import com.lz.module.crm.controller.admin.contract.vo.contract.CrmContractTransferReqVO;
import com.lz.module.crm.dal.dataobject.business.CrmBusinessDO;
import com.lz.module.crm.dal.dataobject.clue.CrmClueDO;
import com.lz.module.crm.dal.dataobject.contact.CrmContactDO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractConfigDO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractDO;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.dal.mysql.contract.CrmContractMapper;
import com.lz.module.crm.dal.redis.no.CrmNoRedisDAO;
import com.lz.module.crm.enums.common.CrmBizTypeEnum;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import com.lz.module.crm.framework.permission.core.annotations.CrmPermission;
import com.lz.module.crm.service.business.CrmBusinessService;
import com.lz.module.crm.service.clue.CrmClueService;
import com.lz.module.crm.service.contact.CrmContactService;
import com.lz.module.crm.service.customer.CrmCustomerService;
import com.lz.module.crm.service.permission.CrmPermissionService;
import com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordActionTypeEnum;
import com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordAssignTypeEnum;
import com.lz.module.crm.enums.ownerRecord.CrmOwnerRecordBizTypeEnum;
import com.lz.module.crm.service.ownerRecord.CrmOwnerRecordService;

import com.lz.module.crm.service.permission.bo.CrmPermissionCreateReqBO;
import com.lz.module.crm.service.permission.bo.CrmPermissionTransferReqBO;
import com.lz.module.system.api.user.AdminUserApi;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static com.lz.module.crm.enums.ErrorCodeConstants.*;
import static com.lz.module.crm.enums.LogRecordConstants.*;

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
    private CrmCustomerService customerService;
    @Resource
    private CrmBusinessService businessService;
    @Resource
    private CrmClueService clueService;
    @Resource
    private CrmContactService contactService;
    @Resource
    private CrmContractConfigService contractConfigService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private CrmOwnerRecordService ownerRecordService;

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
        // 1.2 校验客户团队写权限（客户负责人 / 读写权限 / CRM 管理员）
        crmPermissionService.validateCustomerWritePermission(createReqVO.getCustomerId(), userId);
        // 1.3 校验产品项的有效性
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
        // 2.3 同步合同金额（以 ERP 销售订单的金额为准，保证两者口径一致）
        syncContractAmount(contract, saleOrderId);

        // 记录负责人流转：新增，老负责人为空，手动分配
        ownerRecordService.recordOwnerRecord(CrmOwnerRecordBizTypeEnum.BIZ_TYPE_3.getStatus(), contract.getId(),
                CrmOwnerRecordActionTypeEnum.ACTION_TYPE_1.getStatus(), CrmOwnerRecordAssignTypeEnum.ASSIGN_TYPE_1.getStatus(),
                null, contract.getOwnerUserId(), null);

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
        if (!ObjectUtils.equalsAny(contract.getAuditStatus(), CommonAuditStatusEnum.DRAFT.getStatus(),
                CommonAuditStatusEnum.PROCESS.getStatus())) {
            throw exception(CONTRACT_UPDATE_FAIL_NOT_DRAFT);
        }
        // 1.3 校验产品项的有效性
        validateContractProducts(updateReqVO.getProducts());
        // 1.4 校验关联字段
        validateRelationDataExists(updateReqVO);
        // 1.5 校验客户团队写权限（客户负责人 / 读写权限 / CRM 管理员）
        crmPermissionService.validateCustomerWritePermission(contract.getCustomerId(), getLoginUserId());

        // 2.1 更新关联的 ERP 销售订单（同时更新其订单项）
        createOrUpdateSaleOrder(updateReqVO, contract.getId(), contract.getErpSaleOrderId());
        // 2.2 更新合同
        CrmContractDO updateObj = BeanUtils.toBean(updateReqVO, CrmContractDO.class);
        contractMapper.updateById(updateObj);
        // 2.3 同步合同金额（以 ERP 销售订单的金额为准，保证两者口径一致）
        //     注意：必须在更新合同之后同步，避免请求里的金额覆盖订单算出的金额
        syncContractAmount(contract, contract.getErpSaleOrderId());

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
     * @param reqVO          请求信息
     * @param crmContractId  CRM 合同编号
     * @param erpSaleOrderId ERP 销售订单编号，为空表示需要新建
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
     * @param reqVO         合同请求信息
     * @param crmContractId CRM 合同编号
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
     * 校验关联数据是否存在，并校验关联关系的一致性
     *
     * @param reqVO 请求
     */
    private void validateRelationDataExists(CrmContractSaveReqVO reqVO) {
        // 1. 校验客户
        CrmCustomerDO customer = null;
        if (reqVO.getCustomerId() != null) {
            customerService.validateCustomer(reqVO.getCustomerId());
            // 注意：使用 getCustomerList 而非 getCustomer，避免数据权限校验影响合同保存
            customer = getCustomerWithoutPermission(reqVO.getCustomerId());
        }
        // 2. 校验负责人
        if (reqVO.getOwnerUserId() != null) {
            adminUserApi.validateUser(reqVO.getOwnerUserId());
        }
        // 3. 如果有关联商机，则需要校验存在
        CrmBusinessDO business = null;
        if (reqVO.getBusinessId() != null) {
            business = businessService.validateBusiness(reqVO.getBusinessId());
        }
        // 4. 校验签约相关字段
        CrmContactDO signContact = null;
        if (reqVO.getSignContactId() != null) {
            contactService.validateContact(reqVO.getSignContactId());
            // 注意：使用 getContactList 而非 getContact，避免数据权限校验影响合同保存
            List<CrmContactDO> contacts = contactService.getContactList(singleton(reqVO.getSignContactId()));
            signContact = CollUtil.isEmpty(contacts) ? null : contacts.get(0);
        }
        if (reqVO.getSignUserId() != null) {
            adminUserApi.validateUser(reqVO.getSignUserId());
        }
        // 5. 校验关联关系的一致性
        validateRelationConsistency(reqVO, customer, business, signContact);
    }

    /**
     * 校验合同与客户、商机、联系人之间的关联关系一致性
     *
     * <ul>
     *     <li>负责人必须是所选客户的负责人；</li>
     *     <li>关联的商机必须属于所选客户；</li>
     *     <li>签约人必须是所选客户的联系人；</li>
     *     <li>客户由线索转化而来时，线索必须属于该客户。</li>
     * </ul>
     *
     * @param reqVO       请求
     * @param customer    客户，为 null 时跳过校验
     * @param business    商机，为 null 时跳过校验
     * @param signContact 签约人，为 null 时跳过校验
     */
    private void validateRelationConsistency(CrmContractSaveReqVO reqVO, CrmCustomerDO customer,
                                           CrmBusinessDO business, CrmContactDO signContact) {
        if (customer == null) {
            return;
        }
        // 1. 负责人必须是客户的负责人
        if (reqVO.getOwnerUserId() != null && !Objects.equals(customer.getOwnerUserId(), reqVO.getOwnerUserId())) {
            throw exception(CONTRACT_OWNER_NOT_MATCH_CUSTOMER);
        }
        // 2. 商机必须属于该客户
        if (business != null && !Objects.equals(business.getCustomerId(), reqVO.getCustomerId())) {
            throw exception(CONTRACT_BUSINESS_NOT_MATCH_CUSTOMER);
        }
        // 3. 签约人必须是该客户的联系人
        if (signContact != null && !Objects.equals(signContact.getCustomerId(), reqVO.getCustomerId())) {
            throw exception(CONTRACT_SIGN_CONTACT_NOT_MATCH_CUSTOMER);
        }
        // 4. 关联线索必须属于该客户
        validateClueRelation(reqVO.getCustomerId());
    }

    /**
     * 校验客户的关联线索
     *
     * <p>客户可能由线索转化而来，此时线索的归属必须与客户一致。
     *
     * @param customerId 客户编号
     */
    private void validateClueRelation(Long customerId) {
        List<CrmClueDO> clues = clueService.getClueListByCustomerId(customerId);
        if (CollUtil.isEmpty(clues)) {
            // 该客户没有关联线索，无需校验
            return;
        }
        // 客户的关联线索必须都是转化到该客户的（即 customerId 一致）
        boolean allMatch = clues.stream().allMatch(clue -> Objects.equals(clue.getCustomerId(), customerId));
        if (!allMatch) {
            throw exception(CONTRACT_CLUE_NOT_MATCH_CUSTOMER);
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
     * 同步合同金额
     *
     * <p>合同与销售订单为一体化数据，合同的金额以 ERP 销售订单的金额为准，
     * 保证合同金额与订单金额（含税、扣折后）口径一致。
     *
     * @param contract       合同
     * @param erpSaleOrderId ERP 销售订单编号
     */
    private void syncContractAmount(CrmContractDO contract, Long erpSaleOrderId) {
        if (erpSaleOrderId == null) {
            return;
        }
        ErpSaleOrderCommonVO saleOrder = erpSaleOrderApi.getSaleOrder(erpSaleOrderId);
        if (saleOrder == null) {
            return;
        }
        contractMapper.updateById(new CrmContractDO().setId(contract.getId())
                .setTotalProductPrice(saleOrder.getTotalProductPrice())
                .setTotalPrice(saleOrder.getTotalPrice())
                .setTotalReceivablePrice(saleOrder.getReceiptPrice())
                .setTotalUnReceivablePrice(calculateTotalUnReceivablePrice(
                        saleOrder.getTotalPrice(), saleOrder.getReceiptPrice())));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = CRM_CONTRACT_TYPE, subType = CRM_CONTRACT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = CRM_CONTRACT_DELETE_SUCCESS)
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#id", level = CrmPermissionLevelEnum.OWNER)
    public void deleteContract(Long id) {
        // 1.1 校验存在
        CrmContractDO contract = validateContractExists(id);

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
    @CrmPermission(bizType = CrmBizTypeEnum.CRM_CONTRACT, bizId = "#reqVO.id", level = CrmPermissionLevelEnum.OWNER,
            validate = "#validatePermission")
    public void transferContract(CrmContractTransferReqVO reqVO, Long userId, boolean validatePermission) {
        // 1. 校验合同是否存在
        CrmContractDO contract = validateContractExists(reqVO.getId());

        // 2.1 数据权限转移
        crmPermissionService.transferPermission(new CrmPermissionTransferReqBO(userId, contract.getOwnerUserId(), CrmBizTypeEnum.CRM_CONTRACT.getType(),
                reqVO.getId(), reqVO.getNewOwnerUserId(), reqVO.getOldOwnerPermissionLevel())
                .setValidatePermission(validatePermission));
        // 2.2 设置负责人
        contractMapper.updateById(new CrmContractDO().setId(reqVO.getId()).setOwnerUserId(reqVO.getNewOwnerUserId()));

        // 记录负责人流转：转移；客户连带转入时跟随客户的分配类型，独立转移按手动分配
        ownerRecordService.recordOwnerRecord(CrmOwnerRecordBizTypeEnum.BIZ_TYPE_3.getStatus(), reqVO.getId(),
                CrmOwnerRecordActionTypeEnum.ACTION_TYPE_2.getStatus(),
                reqVO.getAssignType() != null ? reqVO.getAssignType() : CrmOwnerRecordAssignTypeEnum.ASSIGN_TYPE_1.getStatus(),
                contract.getOwnerUserId(), reqVO.getNewOwnerUserId(), null);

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
        // 2. 校验客户团队写权限（客户负责人 / 读写权限 / CRM 管理员）
        crmPermissionService.validateCustomerWritePermission(contract.getCustomerId(), getLoginUserId());

        // 3. 更新合同的跟进信息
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
        if (!ObjectUtils.equalsAny(contract.getAuditStatus(), CommonAuditStatusEnum.DRAFT.getStatus(),
                CommonAuditStatusEnum.REJECT.getStatus())) {
            throw exception(CONTRACT_SUBMIT_FAIL_NOT_DRAFT);
        }

        // 2. 创建合同审批流程实例
        String processInstanceId = bpmProcessInstanceApi.createProcessInstance(userId, new BpmProcessInstanceCreateReqDTO()
                .setProcessDefinitionKey(BPM_PROCESS_DEFINITION_KEY).setBusinessKey(String.valueOf(id)));

        // 3. 更新合同工作流编号
        //    注意：反审批后再次提交，会创建新的流程实例，并追加到流程实例历史中（不覆盖历史记录）
        String processInstanceRecords = AuditProcessInstanceUtils.appendRecord(contract.getProcessInstanceRecords(),
                processInstanceId, BPM_PROCESS_DEFINITION_KEY, BpmProcessInstanceStatusEnum.RUNNING.getStatus());
        contractMapper.updateById(new CrmContractDO().setId(id).setProcessInstanceId(processInstanceId)
                .setProcessInstanceRecords(processInstanceRecords)
                .setAuditStatus(CommonAuditStatusEnum.PROCESS.getStatus()));

        // 4. 合同与销售订单共用同一审批：提交后同步销售订单状态为「审批中」
        //    注意：同时把流程实例编号与审批历史同步过去，销售订单自身也保留一份审批记录
        syncSaleOrderAuditStatus(id, CommonAuditStatusEnum.PROCESS.getStatus(),
                processInstanceId, processInstanceRecords);

        // 5. 记录日志
        LogRecordContext.putVariable("contractName", contract.getName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelContractAudit(Long id) {
        // 1.1 校验合同是否存在
        CrmContractDO contract = validateContractExists(id);
        // 1.2 只有审批中、审核通过，才允许反审批
        if (!Objects.equals(contract.getAuditStatus(), CommonAuditStatusEnum.PROCESS.getStatus())
                && !Objects.equals(contract.getAuditStatus(), CommonAuditStatusEnum.APPROVE.getStatus())) {
            throw exception(CONTRACT_CANCEL_AUDIT_FAIL_STATUS_INVALID);
        }
        // 1.3 合同与销售订单共用审批状态，反审批前必须校验关联销售订单是否已出库/退货
        erpSaleOrderApi.validateSaleOrderCanCancelAuditByContractId(id);

        // 2. 反审批：状态回退到「未提交」
        //    注意：流程实例历史保留，不删除，方便后续查看审批记录
        contractMapper.updateById(new CrmContractDO().setId(id)
                .setAuditStatus(CommonAuditStatusEnum.DRAFT.getStatus()));

        // 3. 同步销售订单的审批状态（合同与销售订单一体化）
        //    注意：反审批不删除审批历史，只把状态回退，因此审批历史原样同步过去
        syncSaleOrderAuditStatus(id, CommonAuditStatusEnum.DRAFT.getStatus(),
                contract.getProcessInstanceId(), contract.getProcessInstanceRecords());
    }

    @Override
    public void updateContractAuditStatus(Long id, Integer bpmResult) {
        // 1.1 校验合同是否存在
        CrmContractDO contract = validateContractExists(id);
        // 1.2 只有审批中，可以更新审批结果
        if (ObjUtil.notEqual(contract.getAuditStatus(), CommonAuditStatusEnum.PROCESS.getStatus())) {
            log.error("[updateContractAuditStatus][contract({}) 不处于审批中，无法更新审批结果({})]",
                    contract.getId(), bpmResult);
            throw exception(CONTRACT_UPDATE_AUDIT_STATUS_FAIL_NOT_PROCESS);
        }

        // 2. 更新合同审批结果
        Integer auditStatus = bpmResult;
        // 2.1 同步更新流程实例历史中对应记录的审批结果
        String processInstanceRecords = AuditProcessInstanceUtils.updateRecordStatus(contract.getProcessInstanceRecords(),
                contract.getProcessInstanceId(), auditStatus);
        contractMapper.updateById(new CrmContractDO().setId(id).setAuditStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));

        // 3. 审批通过后，更新客户的初次成交时间
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateCustomerFirstTransactionTime(contract);
        }
        // 4. 同步销售订单的审批状态（合同与销售订单一体化，订单的审核状态即合同的审批状态）
        syncSaleOrderAuditStatus(id, auditStatus, contract.getProcessInstanceId(), processInstanceRecords);
    }

    @Override
    public void updateContractAuditStatusByAuditStatus(Long id, Integer auditStatus) {
        // 1.1 校验合同是否存在
        CrmContractDO contract = validateContractExists(id);
        // 1.2 更新合同审批状态
        String processInstanceRecords = AuditProcessInstanceUtils.updateRecordStatus(contract.getProcessInstanceRecords(),
                contract.getProcessInstanceId(), auditStatus);
        contractMapper.updateById(new CrmContractDO().setId(id).setAuditStatus(auditStatus)
                .setProcessInstanceRecords(processInstanceRecords));

        // 2. 审批通过后，更新客户的初次成交时间
        if (Objects.equals(auditStatus, CommonAuditStatusEnum.APPROVE.getStatus())) {
            updateCustomerFirstTransactionTime(contract);
        }
        // 3. 同步销售订单的审批状态（合同与销售订单一体化，订单的审核状态即合同的审批状态）
        syncSaleOrderAuditStatus(id, auditStatus, contract.getProcessInstanceId(), processInstanceRecords);
    }

    /**
     * 更新合同的已回款金额
     *
     * <p>合同与销售订单一体化，销售订单的已收金额变化时，需要同步到合同的已回款金额。
     *
     * @param id                   合同编号
     * @param totalReceivablePrice 已回款金额，单位：元
     */
    @Override
    public void updateContractTotalReceivablePrice(Long id, BigDecimal totalReceivablePrice) {
        if (id == null) {
            return;
        }
        CrmContractDO contract = contractMapper.selectById(id);
        if (contract == null) {
            return;
        }
        contractMapper.updateById(new CrmContractDO().setId(id)
                .setTotalReceivablePrice(totalReceivablePrice)
                .setTotalUnReceivablePrice(calculateTotalUnReceivablePrice(
                        contract.getTotalPrice(), totalReceivablePrice)));
    }

    @Override
    public void updateContractAmount(Long id, BigDecimal totalProductPrice, BigDecimal discountPercent,
                                     BigDecimal totalPrice) {
        if (id == null) {
            return;
        }
        CrmContractDO contract = contractMapper.selectById(id);
        if (contract == null) {
            return;
        }
        contractMapper.updateById(new CrmContractDO().setId(id)
                .setTotalProductPrice(totalProductPrice)
                .setDiscountPercent(discountPercent)
                .setTotalPrice(totalPrice)
                .setTotalUnReceivablePrice(calculateTotalUnReceivablePrice(
                        totalPrice, contract.getTotalReceivablePrice())));
    }

    /**
     * 计算未回款金额 = 合同总金额 - 已回款金额，小于 0 时取 0
     */
    private static BigDecimal calculateTotalUnReceivablePrice(BigDecimal totalPrice, BigDecimal totalReceivablePrice) {
        BigDecimal total = totalPrice == null ? BigDecimal.ZERO : totalPrice;
        BigDecimal receivable = totalReceivablePrice == null ? BigDecimal.ZERO : totalReceivablePrice;
        BigDecimal unreceivable = total.subtract(receivable);
        return unreceivable.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : unreceivable;
    }

    /**
     * 同步销售订单的审批状态
     *
     * <p>合同与销售订单一体化，销售订单的审核状态即合同的审批状态。
     *
     * <p>注意：同时会把审批流程实例编号与审批历史一起同步过去，
     * 这样销售订单自身也有一份审批记录，可以用于判断「是不是首次审批通过」。
     *
     * @param contractId            合同编号
     * @param auditStatus           审批状态
     * @param processInstanceId     流程实例编号
     * @param processInstanceRecords 流程实例历史（JSON 数组）
     */
    private void syncSaleOrderAuditStatus(Long contractId, Integer auditStatus,
                                         String processInstanceId, String processInstanceRecords) {
        try {
            erpSaleOrderApi.updateSaleOrderAuditStatusByContractId(contractId, auditStatus,
                    processInstanceId, processInstanceRecords);
        } catch (Exception e) {
            // 注意：销售订单不存在或同步失败时，不影响合同的审批流程
            log.warn("[syncSaleOrderAuditStatus][contract({}) 同步销售订单审批状态({}) 失败]",
                    contractId, auditStatus, e);
        }
    }

    /**
     * 审批通过后，更新客户的初次成交时间
     *
     * <p>只有当客户的初次成交时间为空时，才会被更新，避免覆盖已有的初次成交时间。
     *
     * @param contract 合同
     */
    private void updateCustomerFirstTransactionTime(CrmContractDO contract) {
        if (contract.getCustomerId() == null) {
            return;
        }
        CrmCustomerDO customer = getCustomerWithoutPermission(contract.getCustomerId());
        if (customer == null || customer.getFirstTransactionTime() != null) {
            // 客户不存在，或初次成交时间已存在，则不更新
            return;
        }
        //同时更新成交状态
        customer.setDealStatus(true);
        customerService.updateCustomerFirstTransactionTime(customer.getId(), LocalDateTime.now());
    }

    /**
     * 获得客户（不做数据权限校验）
     *
     * <p>用于合同的关联关系校验与初次成交时间更新，避免审批人等无客户读权限时无法操作。
     *
     * @param customerId 客户编号
     * @return 客户，不存在时返回 null
     */
    private CrmCustomerDO getCustomerWithoutPermission(Long customerId) {
        List<CrmCustomerDO> customers = customerService.getCustomerList(singleton(customerId));
        return CollUtil.isEmpty(customers) ? null : customers.get(0);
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
