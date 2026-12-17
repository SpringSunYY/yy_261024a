package com.lz.module.crm.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.lz.framework.common.util.collection.CollectionUtils;
import com.lz.framework.security.core.util.SecurityFrameworkUtils;
import com.lz.module.crm.dal.dataobject.business.CrmBusinessDO;
import com.lz.module.crm.dal.dataobject.contact.CrmContactDO;
import com.lz.module.crm.dal.dataobject.customer.CrmCustomerDO;
import com.lz.module.crm.dal.dataobject.permission.CrmPermissionDO;
import com.lz.module.crm.enums.CrmPermissionConstants;
import com.lz.module.crm.enums.common.CrmBizTypeEnum;
import com.lz.module.crm.enums.common.CrmSceneTypeEnum;
import com.lz.module.crm.enums.permission.CrmPermissionLevelEnum;
import com.lz.module.system.api.permission.PermissionApi;
import com.lz.module.system.api.user.AdminUserApi;
import com.lz.module.system.api.user.dto.AdminUserRespDTO;

import java.util.Collection;
import java.util.List;

/**
 * 数据权限工具类
 *
 * @author HUIHUI
 */
public class CrmPermissionUtils {

    private CrmPermissionUtils() {
    }

    /**
     * 校验用户是否是 CRM 管理员
     *
     * @return 是/否
     */
    public static boolean isCrmAdmin() {
        PermissionApi permissionApi = SpringUtil.getBean(PermissionApi.class);
        return permissionApi.hasAnyPermissions(SecurityFrameworkUtils.getLoginUserId(), CrmPermissionConstants.BUSINESS_ADMIN);
    }

    /**
     * 构造客户下拉选择器权限条件：
     * 业务管理员可查看全部；普通用户可查看自己负责的，以及自己在客户团队中拥有写权限的客户。
     */
    public static <T extends MPJLambdaWrapper<?>> void appendCustomerSelectPermissionCondition(
            T query, Long userId) {
        if (isCrmAdmin()) {
            return;
        }
        query.leftJoin(CrmPermissionDO.class, on -> on
                .eq(CrmPermissionDO::getBizType, CrmBizTypeEnum.CRM_CUSTOMER.getType())
                .eq(CrmPermissionDO::getBizId, CrmCustomerDO::getId)
                .eq(CrmPermissionDO::getUserId, userId)
                .eq(CrmPermissionDO::getLevel, CrmPermissionLevelEnum.WRITE.getLevel()));
        query.and(w -> w
                .eq(CrmCustomerDO::getOwnerUserId, userId)
                .or()
                .isNotNull(CrmPermissionDO::getId));
    }

    /**
     * 构造商机下拉选择器权限条件：
     * 业务管理员可查看全部；普通用户可查看自己负责的，以及自己在关联客户团队中拥有写权限的商机。
     */
    public static <T extends MPJLambdaWrapper<?>> void appendBusinessSelectPermissionCondition(
            T query, Long userId) {
        if (isCrmAdmin()) {
            return;
        }
        query.leftJoin(CrmPermissionDO.class, on -> on
                .eq(CrmPermissionDO::getBizType, CrmBizTypeEnum.CRM_CUSTOMER.getType())
                .eq(CrmPermissionDO::getBizId, CrmBusinessDO::getCustomerId)
                .eq(CrmPermissionDO::getUserId, userId)
                .eq(CrmPermissionDO::getLevel, CrmPermissionLevelEnum.WRITE.getLevel()));
        query.and(w -> w
                .eq(CrmBusinessDO::getOwnerUserId, userId)
                .or()
                .isNotNull(CrmPermissionDO::getId));
    }

    /**
     * 构造联系人下拉选择器权限条件：
     * 业务管理员可查看全部；普通用户可查看自己负责的，以及自己在关联客户团队中拥有写权限的联系人。
     */
    public static <T extends MPJLambdaWrapper<?>> void appendContactSelectPermissionCondition(
            T query, Long userId) {
        if (isCrmAdmin()) {
            return;
        }
        query.leftJoin(CrmPermissionDO.class, on -> on
                .eq(CrmPermissionDO::getBizType, CrmBizTypeEnum.CRM_CUSTOMER.getType())
                .eq(CrmPermissionDO::getBizId, CrmContactDO::getCustomerId)
                .eq(CrmPermissionDO::getUserId, userId)
                .eq(CrmPermissionDO::getLevel, CrmPermissionLevelEnum.WRITE.getLevel()));
        query.and(w -> w
                .eq(CrmContactDO::getOwnerUserId, userId)
                .or()
                .isNotNull(CrmPermissionDO::getId));
    }

    /**
     * 构造 CRM 数据类型【分页】查询条件
     *
     * 场景定义：
     * 1. 我负责的：owner_user_id = 当前用户
     * 2. 我参与的：当前用户加入了业务团队，且不是负责人
     * 3. 下属负责的：owner_user_id 是当前用户的下属
     * 4. 全部：仅业务管理员可见
     *
     * @param query     连表查询对象
     * @param bizType   数据类型 {@link CrmBizTypeEnum}
     * @param bizId     数据编号
     * @param userId    用户编号
     * @param sceneType 场景类型
     */
    public static <T extends MPJLambdaWrapper<?>, S> void appendPermissionCondition(
            T query, Integer bizType, SFunction<S, ?> bizId, Long userId, Integer sceneType) {
        appendPermissionCondition(query, bizType, bizId, null, userId, sceneType);
    }

    /**
     * 构造 CRM 数据类型【分页】查询条件，支持通过关联客户推导团队权限
     *
     * @param query           连表查询对象
     * @param bizType         数据类型 {@link CrmBizTypeEnum}
     * @param bizId           数据编号
     * @param customerIdField 关联客户编号；联系人/商机/合同传本表 customer_id，其余传 null
     * @param userId          用户编号
     * @param sceneType       场景类型
     */
    public static <T extends MPJLambdaWrapper<?>, S, C> void appendPermissionCondition(
            T query, Integer bizType, SFunction<S, ?> bizId, SFunction<C, ?> customerIdField,
            Long userId, Integer sceneType) {
        if (CrmSceneTypeEnum.isAll(sceneType)) {
            // 全部：仅业务管理员可见；非管理员返回空结果
            if (!isCrmAdmin()) {
                query.eq(true, "owner_user_id", -1);
            }
            return;
        }
        if (CrmSceneTypeEnum.isOwner(sceneType)) {
            query.eq(true, "owner_user_id", userId);
            return;
        }
        if (CrmSceneTypeEnum.isInvolved(sceneType)) {
            appendInvolvedCondition(query, bizType, bizId, customerIdField, userId);
            return;
        }
        if (CrmSceneTypeEnum.isSubordinate(sceneType)) {
            appendSubordinateCondition(query, userId);
            return;
        }
        // 未传或未知场景统一按“我负责的”处理，避免 simple-list、导出等接口泄漏全量数据
        query.eq(true, "owner_user_id", userId);
    }

    /**
     * 追加“我参与的”条件：
     * - 客户/线索：业务自身有团队，直接查业务对应的 crm_permission
     * - 联系人/商机/合同：自身没有团队，按关联客户的团队权限推导
     *
     * 当前用户是负责人时不算“我参与的”，管理员也一样按团队数据过滤。
     */
    private static <T extends MPJLambdaWrapper<?>, S, C> void appendInvolvedCondition(
            T query, Integer bizType, SFunction<S, ?> bizId, SFunction<C, ?> customerIdField, Long userId) {
        Integer permissionBizType = customerIdField == null ? bizType : CrmBizTypeEnum.CRM_CUSTOMER.getType();
        SFunction<?, ?> permissionBizId = customerIdField == null ? bizId : customerIdField;
        query.leftJoin(CrmPermissionDO.class, on -> on
                .eq(CrmPermissionDO::getBizType, permissionBizType)
                .eq(CrmPermissionDO::getBizId, permissionBizId)
                .eq(CrmPermissionDO::getUserId, userId)
                .in(CrmPermissionDO::getLevel,
                        CrmPermissionLevelEnum.READ.getLevel(), CrmPermissionLevelEnum.WRITE.getLevel()));
        // 团队条件必须落到 WHERE，避免只靠 ON 条件导致分页 COUNT 与数据列表不一致
        query.isNotNull(CrmPermissionDO::getId);
        query.ne(true, "owner_user_id", userId);
    }

    /**
     * 追加下属负责人条件：owner_user_id 属于当前用户的下属。
     */
    private static <T extends MPJLambdaWrapper<?>> void appendSubordinateCondition(
            T query, Long userId) {
        AdminUserApi adminUserApi = SpringUtil.getBean(AdminUserApi.class);
        List<AdminUserRespDTO> subordinateUsers = adminUserApi.getUserListBySubordinate(userId);
        if (CollUtil.isEmpty(subordinateUsers)) {
            query.eq(true, "owner_user_id", -1); // 无下属，不返回任何数据
            return;
        }
        Collection<Long> subordinateUserIds = CollectionUtils.convertSet(subordinateUsers, AdminUserRespDTO::getId);
        query.in(true, "owner_user_id", subordinateUserIds);
    }

}
