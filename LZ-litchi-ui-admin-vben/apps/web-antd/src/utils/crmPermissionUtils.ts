import { ref, type Ref } from 'vue';

import { useAccess } from '@vben/access';
import { useUserStore } from '@vben/stores';

import {
  BizTypeEnum,
  getPermissionList,
  PermissionLevelEnum,
} from '#/api/crm/permission';
import { CrmPermissionCode } from '#/utils/constants/crm';

export interface CrmDetailPermissionState {
  /** 是否业务管理员 */
  isBusinessAdmin: Ref<boolean>;
  /** 是否负责人 */
  validateOwnerUser: Ref<boolean>;
  /** 是否可写 */
  validateWrite: Ref<boolean>;
  /** 刷新权限状态 */
  refreshPermissionState: () => Promise<void>;
}

/**
 * 详情页权限状态：业务管理员按负责人处理，可管理全部 CRM 业务；
 * 其他用户根据当前用户的团队成员权限判断。
 */
export function useCrmDetailPermission(
  bizId: Ref<number>,
  bizType: BizTypeEnum,
): CrmDetailPermissionState {
  const { hasAccessByCodes } = useAccess();
  const userStore = useUserStore();

  const isBusinessAdmin = ref(false);
  const validateOwnerUser = ref(false);
  const validateWrite = ref(false);

  async function refreshPermissionState() {
    isBusinessAdmin.value = hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]);
    const canWrite = isBusinessAdmin.value;
    try {
      const list = await getPermissionList({
        bizId: bizId.value,
        bizType,
      });
      const mine = list.find((item) => item.userId === userStore.userInfo?.id);
      validateOwnerUser.value =
        canWrite || mine?.level === PermissionLevelEnum.OWNER;
      validateWrite.value =
        validateOwnerUser.value ||
        canWrite ||
        mine?.level === PermissionLevelEnum.WRITE;
    } catch {
      validateOwnerUser.value = canWrite;
      validateWrite.value = canWrite;
    }
  }

  return {
    isBusinessAdmin,
    validateOwnerUser,
    validateWrite,
    refreshPermissionState,
  };
}
