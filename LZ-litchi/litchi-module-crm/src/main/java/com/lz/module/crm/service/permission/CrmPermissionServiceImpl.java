package com.lz.module.crm.service.permission;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.lz.framework.common.util.collection.CollectionUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.module.crm.controller.admin.permission.vo.CrmPermissionSaveReqVO;
import com.lz.module.crm.controller.admin.permission.vo.CrmPermissionUpdateReqVO;
import com.lz.module.crm.dal.dataobject.business.CrmBusinessDO;
import com.lz.module.crm.dal.dataobject.clue.CrmClueDO;
import com.lz.module.crm.dal.dataobject.contact.CrmContactDO;
import com.lz.module.crm.dal.dataobject.contract.CrmContractDO;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.dal.dataobject.permission.CrmPermissionDO;
import com.lz.module.crm.dal.mysql.clue.CrmClueMapper;
import com.lz.module.crm.dal.mysql.permission.CrmPermissionMapper;
import com.lz.module.crm.enums.common.CrmBizTypeEnum;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import com.lz.module.crm.framework.permission.core.annotations.CrmPermission;
import com.lz.module.crm.service.business.CrmBusinessService;
import com.lz.module.crm.service.contact.CrmContactService;
import com.lz.module.crm.service.contract.CrmContractService;
import com.lz.module.crm.service.customer.CrmCustomerService;
import com.lz.module.crm.service.permission.bo.CrmPermissionCreateReqBO;
import com.lz.module.crm.service.permission.bo.CrmPermissionTransferReqBO;
import com.lz.module.crm.util.CrmPermissionUtils;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.framework.common.util.collection.CollectionUtils.*;
import static com.lz.module.crm.enums.ErrorCodeConstants.*;
import static com.lz.module.crm.enums.permission.CrmPermissionLevelEnum.isOwner;

/**
 * CRM 数据权限 Service 接口实现类
 *
 * @author HUIHUI
 */
@Service
@Validated
public class CrmPermissionServiceImpl implements CrmPermissionService {

    @Resource
    private CrmPermissionMapper permissionMapper;
    @Resource
    @Lazy // 解决依赖循环
    private CrmContactService contactService;
    @Resource
    @Lazy // 解决依赖循环
    private CrmBusinessService businessService;
    @Resource
    @Lazy // 解决依赖循环
    private CrmContractService contractService;
    @Resource
    @Lazy // 解决依赖循环
    private CrmCustomerService customerService;
    @Resource
    @Lazy // 解决依赖循环
    private CrmClueMapper clueMapper;
    @Resource
    private AdminUserApi adminUserApi;


    @Override
    @Transactional(rollbackFor = Exception.class)
    @CrmPermission(bizTypeValue = "#reqVO.bizType", bizId = "#reqVO.bizId", level = CrmPermissionLevelEnum.OWNER)
    public void createPermission(CrmPermissionSaveReqVO reqVO, Long userId) {
        // 1. 创建数据权限
        createPermission0(BeanUtils.toBean(reqVO, CrmPermissionCreateReqBO.class));

        // 2. 处理【同时添加至】的权限
        if (CollUtil.isEmpty(reqVO.getToBizTypes())) {
            return;
        }
        List<CrmPermissionCreateReqBO> createPermissions = new ArrayList<>();
        buildContactPermissions(reqVO, userId, createPermissions);
        buildBusinessPermissions(reqVO, userId, createPermissions);
        buildContractPermissions(reqVO, userId, createPermissions);
        if (CollUtil.isEmpty(createPermissions)) {
            return;
        }
        createPermissionBatch(createPermissions);
    }

    /**
     * 处理同时添加至联系人
     *
     * @param reqVO             请求
     * @param userId            操作人
     * @param createPermissions 待添加权限列表
     */
    private void buildContactPermissions(CrmPermissionSaveReqVO reqVO, Long userId, List<CrmPermissionCreateReqBO> createPermissions) {
        // 1. 校验是否被同时添加
        Integer type = CrmBizTypeEnum.CRM_CONTACT.getType();
        if (!reqVO.getToBizTypes().contains(type)) {
            return;
        }
        // 2. 添加数据权限
        List<CrmContactDO> contactList = contactService.getContactListByCustomerIdOwnerUserId(reqVO.getBizId(), userId);
        contactList.forEach(item -> createBizTypePermissions(reqVO, type, item.getId(), item.getName(), createPermissions));
    }

    /**
     * 处理同时添加至商机
     *
     * @param reqVO             请求
     * @param userId            操作人
     * @param createPermissions 待添加权限列表
     */
    private void buildBusinessPermissions(CrmPermissionSaveReqVO reqVO, Long userId, List<CrmPermissionCreateReqBO> createPermissions) {
        // 1. 校验是否被同时添加
        Integer type = CrmBizTypeEnum.CRM_BUSINESS.getType();
        if (!reqVO.getToBizTypes().contains(type)) {
            return;
        }
        // 2. 添加数据权限
        List<CrmBusinessDO> businessList = businessService.getBusinessListByCustomerIdOwnerUserId(reqVO.getBizId(), userId);
        businessList.forEach(item -> createBizTypePermissions(reqVO, type, item.getId(), item.getName(), createPermissions));
    }

    /**
     * 处理同时添加至合同
     *
     * @param reqVO             请求
     * @param userId            操作人
     * @param createPermissions 待添加权限列表
     */
    private void buildContractPermissions(CrmPermissionSaveReqVO reqVO, Long userId, List<CrmPermissionCreateReqBO> createPermissions) {
        // 1. 校验是否被同时添加
        Integer type = CrmBizTypeEnum.CRM_CONTRACT.getType();
        if (!reqVO.getToBizTypes().contains(type)) {
            return;
        }
        // 2. 添加数据权限
        List<CrmContractDO> contractList = contractService.getContractListByCustomerIdOwnerUserId(reqVO.getBizId(), userId);
        contractList.forEach(item -> createBizTypePermissions(reqVO, type, item.getId(), item.getName(), createPermissions));
    }

    private void createBizTypePermissions(CrmPermissionSaveReqVO reqVO, Integer type, Long bizId, String name,
                                          List<CrmPermissionCreateReqBO> createPermissions) {
        AdminUserRespDTO user = adminUserApi.getUser(reqVO.getUserId());
        // 1. 需要考虑，被添加人，是不是应该有对应的权限了；
        CrmPermissionDO permission = hasAnyPermission(type, bizId, reqVO.getUserId());
        if (ObjUtil.isNotNull(permission)) {
            throw exception(CRM_PERMISSION_CREATE_FAIL_EXISTS, user.getNickname(), CrmBizTypeEnum.getNameByType(type),
                    name, CrmPermissionLevelEnum.getNameByLevel(permission.getLevel()));
        }
        // 2. 添加数据权限
        createPermissions.add(new CrmPermissionCreateReqBO().setBizType(type)
                .setBizId(bizId).setUserId(reqVO.getUserId()).setLevel(reqVO.getLevel()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(CrmPermissionCreateReqBO createReqBO) {
        return createPermission0(createReqBO);
    }

    private Long createPermission0(CrmPermissionCreateReqBO createReqBO) {
        validatePermissionNotExists(Collections.singletonList(createReqBO));
        // 1. 校验用户是否存在
        adminUserApi.validateUserList(Collections.singletonList(createReqBO.getUserId()));
        // 2. 插入权限
        CrmPermissionDO permission = BeanUtils.toBean(createReqBO, CrmPermissionDO.class);
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    public void createPermissionBatch(List<CrmPermissionCreateReqBO> createReqBOs) {
        validatePermissionNotExists(createReqBOs);
        // 1. 校验用户是否存在
        adminUserApi.validateUserList(convertSet(createReqBOs, CrmPermissionCreateReqBO::getUserId));

        // 2. 创建
        List<CrmPermissionDO> permissions = BeanUtils.toBean(createReqBOs, CrmPermissionDO.class);
        permissionMapper.insertBatch(permissions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(CrmPermissionUpdateReqVO updateReqVO) {
        // 1. 校验存在
        validatePermissionExists(updateReqVO.getIds());
        // 2. 更新
        List<CrmPermissionDO> updateList = CollectionUtils.convertList(updateReqVO.getIds(),
                id -> new CrmPermissionDO().setId(id).setLevel(updateReqVO.getLevel()));
        permissionMapper.updateBatch(updateList);
    }

    private void validatePermissionExists(Collection<Long> ids) {
        List<CrmPermissionDO> permissionList = permissionMapper.selectByIds(ids);
        if (ObjUtil.notEqual(permissionList.size(), ids.size())) {
            throw exception(CRM_PERMISSION_NOT_EXISTS);
        }
    }

    private void validatePermissionNotExists(Collection<CrmPermissionCreateReqBO> createReqBOs) {
        Set<Integer> bizTypes = convertSet(createReqBOs, CrmPermissionCreateReqBO::getBizType);
        Set<Long> bizIds = convertSet(createReqBOs, CrmPermissionCreateReqBO::getBizId);
        Set<Long> userIds = convertSet(createReqBOs, CrmPermissionCreateReqBO::getUserId);
        Long count = permissionMapper.selectListByBiz(bizTypes, bizIds, userIds);
        if (count > 0) {
            throw exception(CRM_PERMISSION_CREATE_FAIL);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferPermission(CrmPermissionTransferReqBO transferReqBO) {
        // 1. 校验当前操作人的权限：只有负责人或者超管才能转移
        String bizDisplayName = getBizDisplayName(transferReqBO.getBizType(), transferReqBO.getBizId());
        CrmPermissionDO operatorPermission = null;
        if (transferReqBO.isValidatePermission() && !CrmPermissionUtils.isCrmAdmin()) {
            operatorPermission = permissionMapper.selectByBizTypeAndBizIdByUserId(
                    transferReqBO.getBizType(), transferReqBO.getBizId(), transferReqBO.getUserId());
            if (operatorPermission == null || !isOwner(operatorPermission.getLevel())) {
                throw exception(CRM_PERMISSION_DENIED, bizDisplayName);
            }
        }

        // 1.1 老负责人就是当前操作人时，直接复用已查询到的权限；只有不是同一人才额外查询。
        //     注意：超管操作时 operatorPermission 可能为空，此时仍按 oldOwnerUserId 查询。
        CrmPermissionDO oldPermission;
        if (ObjUtil.equal(transferReqBO.getUserId(), transferReqBO.getOldOwnerUserId())
                && operatorPermission != null) {
            oldPermission = operatorPermission;
        } else {
            oldPermission = permissionMapper.selectByBizTypeAndBizIdByUserId(
                    transferReqBO.getBizType(), transferReqBO.getBizId(), transferReqBO.getOldOwnerUserId());
        }

        // 1.2 校验新负责人是否存在
        adminUserApi.validateUserList(Collections.singletonList(transferReqBO.getNewOwnerUserId()));

        // 2. 修改新负责人的权限
        List<CrmPermissionDO> permissions = permissionMapper.selectByBizTypeAndBizId(
                transferReqBO.getBizType(), transferReqBO.getBizId()); // 获得所有数据权限
        CrmPermissionDO permission = CollUtil.findOne(permissions,
                item -> ObjUtil.equal(item.getUserId(), transferReqBO.getNewOwnerUserId()));
        // 2.1 目标用户已在团队中时，无论当前是什么级别，都必须升级为负责人
        if (permission == null) {
            permissionMapper.insert(new CrmPermissionDO().setBizType(transferReqBO.getBizType())
                    .setBizId(transferReqBO.getBizId()).setUserId(transferReqBO.getNewOwnerUserId())
                    .setLevel(CrmPermissionLevelEnum.OWNER.getLevel()));
        } else {
            permissionMapper.updateById(new CrmPermissionDO().setId(permission.getId())
                    .setLevel(CrmPermissionLevelEnum.OWNER.getLevel()));
        }

        // 3. 修改老负责人的权限
        if (oldPermission == null || ObjUtil.equal(transferReqBO.getOldOwnerUserId(), transferReqBO.getNewOwnerUserId())) {
            return;
        }
        if (transferReqBO.getOldOwnerPermissionLevel() != null) {
            permissionMapper.updateById(new CrmPermissionDO().setId(oldPermission.getId())
                    .setLevel(transferReqBO.getOldOwnerPermissionLevel()));
        } else {
            permissionMapper.deleteById(oldPermission.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Integer bizType, Long bizId, Long level) {
        // 校验存在
        List<CrmPermissionDO> permissions = permissionMapper.selectListByBizTypeAndBizIdAndLevel(
                bizType, bizId, level);
        if (CollUtil.isEmpty(permissions)) {
            throw exception(CRM_PERMISSION_NOT_EXISTS);
        }

        // 删除数据权限
        permissionMapper.deleteByIds(convertSet(permissions, CrmPermissionDO::getId));
    }

    @Override
    public void deletePermission(Integer bizType, Long bizId) {
        int deletedCount = permissionMapper.deletePermission(bizType, bizId);
        if (deletedCount == 0) {
            throw exception(CRM_PERMISSION_NOT_EXISTS);
        }
    }

    @Override
    public void deletePermissionBatch(Collection<Long> ids, Long userId) {
        List<CrmPermissionDO> permissions = permissionMapper.selectByIds(ids);
        if (CollUtil.isEmpty(permissions)) {
            throw exception(CRM_PERMISSION_NOT_EXISTS);
        }
        // 校验：数据权限的模块数据编号是一致的不可能存在两个
        if (convertSet(permissions, CrmPermissionDO::getBizId).size() > 1) {
            throw exception(CRM_PERMISSION_DELETE_FAIL);
        }
        // 校验操作人是否为负责人
        CrmPermissionDO permission = permissionMapper.selectByBizAndUserId(permissions.get(0).getBizType(), permissions.get(0).getBizId(), userId);
        if (permission == null) {
            throw exception(CRM_PERMISSION_DELETE_DENIED);
        }
        if (!CrmPermissionLevelEnum.isOwner(permission.getLevel())) {
            throw exception(CRM_PERMISSION_DELETE_DENIED);
        }

        // 删除数据权限
        permissionMapper.deleteByIds(ids);
    }

    @Override
    public void deleteSelfPermission(Long id, Long userId) {
        // 校验数据存在且是自己
        CrmPermissionDO permission = permissionMapper.selectByIdAndUserId(id, userId);
        if (permission == null) {
            throw exception(CRM_PERMISSION_NOT_EXISTS);
        }
        // 校验是否是负责人
        if (CrmPermissionLevelEnum.isOwner(permission.getLevel())) {
            throw exception(CRM_PERMISSION_DELETE_SELF_PERMISSION_FAIL_EXIST_OWNER);
        }

        // 删除
        permissionMapper.deleteById(id);
    }

    @Override
    public List<CrmPermissionDO> getPermissionListByBiz(Integer bizType, Long bizId) {
        return permissionMapper.selectByBizTypeAndBizId(bizType, bizId);
    }

    @Override
    public List<CrmPermissionDO> getPermissionListByBiz(Integer bizType, Collection<Long> bizIds) {
        return permissionMapper.selectByBizTypeAndBizIds(bizType, bizIds);
    }

    @Override
    public List<CrmPermissionDO> getPermissionListByBizTypeAndUserId(Integer bizType, Long userId) {
        return permissionMapper.selectListByBizTypeAndUserId(bizType, userId);
    }

    @Override
    public boolean hasPermission(Integer bizType, Long bizId, Long userId, CrmPermissionLevelEnum level) {
        List<CrmPermissionDO> permissionList = permissionMapper.selectByBizTypeAndBizId(bizType, bizId);
        return anyMatch(permissionList, permission ->
                ObjUtil.equal(permission.getUserId(), userId) && ObjUtil.equal(permission.getLevel(), level.getLevel()));
    }

    @Override
    public String getBizDisplayName(Integer bizType, Long bizId) {
        String bizTypeName = CrmBizTypeEnum.getNameByType(bizType);
        if (StrUtil.isBlank(bizTypeName)) {
            return "数据";
        }
        if (bizId == null) {
            return bizTypeName;
        }
        CrmBizTypeEnum bizTypeEnum = CrmBizTypeEnum.getByType(bizType);
        String name = bizTypeEnum == null ? null : switch (bizTypeEnum) {
            case CRM_CUSTOMER -> getCustomerName(bizId);
            case CRM_CONTACT -> getContactName(bizId);
            case CRM_BUSINESS -> getBusinessName(bizId);
            case CRM_CONTRACT -> getContractName(bizId);
            case CRM_CLUE -> getClueName(bizId);
            default -> null;
        };
        return StrUtil.isBlank(name) ? bizTypeName : bizTypeName + "【" + name + "】";
    }

    private String getCustomerName(Long customerId) {
        CrmCustomerDO customer = customerService.getCustomerList(Collections.singleton(customerId))
                .stream().findFirst().orElse(null);
        return customer == null ? null : customer.getName();
    }

    private String getContactName(Long contactId) {
        CrmContactDO contact = contactService.getContactList(Collections.singleton(contactId))
                .stream().findFirst().orElse(null);
        return contact == null ? null : contact.getName();
    }

    private String getBusinessName(Long businessId) {
        CrmBusinessDO business = businessService.getBusinessList(Collections.singleton(businessId))
                .stream().findFirst().orElse(null);
        return business == null ? null : business.getName();
    }

    private String getContractName(Long contractId) {
        CrmContractDO contract = contractService.getContractList(Collections.singleton(contractId))
                .stream().findFirst().orElse(null);
        return contract == null ? null : contract.getName();
    }

    private String getClueName(Long clueId) {
        CrmClueDO clue = clueMapper.selectById(clueId);
        return clue == null ? null : clue.getName();
    }

    @Override
    public void validateCustomerWritePermission(Long customerId, Long userId) {
        if (customerId == null || CrmPermissionUtils.isCrmAdmin()) {
            return;
        }
        CrmPermissionDO permission = permissionMapper.selectByBizTypeAndBizIdByUserId(
                CrmBizTypeEnum.CRM_CUSTOMER.getType(), customerId, userId);
        if (permission == null
                || (!CrmPermissionLevelEnum.isOwner(permission.getLevel())
                && !CrmPermissionLevelEnum.isWrite(permission.getLevel()))) {
            throw exception(CRM_PERMISSION_DENIED, getBizDisplayName(CrmBizTypeEnum.CRM_CUSTOMER.getType(), customerId));
        }
    }

    public CrmPermissionDO hasAnyPermission(Integer bizType, Long bizId, Long userId) {
        List<CrmPermissionDO> permissionList = permissionMapper.selectByBizTypeAndBizId(bizType, bizId);
        return findFirst(permissionList, permission -> ObjUtil.equal(permission.getUserId(), userId));
    }

}
