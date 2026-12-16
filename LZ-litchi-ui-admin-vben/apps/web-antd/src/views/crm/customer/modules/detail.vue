<script setup lang="ts">
import type { CrmCustomerApi } from '#/api/crm/customer';
import type { SystemOperateLogApi } from '#/api/system/operate-log';

import { computed, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import {
  confirm,
  Page,
  useVbenModal,
  useVbenModelDrawer,
} from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { useUserStore } from '@vben/stores';

import { Button, Card, message, Tabs } from 'ant-design-vue';

import {
  getCustomer,
  lockCustomer,
  putCustomerPool,
  receiveCustomer,
  updateCustomerDealStatus,
} from '#/api/crm/customer';
import { getOperateLogPage } from '#/api/crm/operateLog';
import {
  BizTypeEnum,
  getPermissionList,
  PermissionLevelEnum,
} from '#/api/crm/permission';
import { useDescription } from '#/components/description';
import { AsyncOperateLog } from '#/components/operate-log';
import { $t } from '#/locales';
import {
  CrmOwnerRecordBizType,
  CrmPermissionCode,
} from '#/utils/constants/crm';
import { BusinessDetailsList } from '#/views/crm/business';
import { ContactDetailsList } from '#/views/crm/contact';
import { ContractDetailsList } from '#/views/crm/contract';
import {
  CustomerDetailsInfo,
  CustomerForm,
  DistributeForm,
} from '#/views/crm/customer';
import { FollowUp } from '#/views/crm/followup';
import { OwnerRecordDetailsList } from '#/views/crm/ownerRecord';
import { PermissionList, TransferForm } from '#/views/crm/permission';

import { useDetailSchema } from './detail-data';

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const customerId = ref(0);

const customer = ref<CrmCustomerApi.Customer>({} as CrmCustomerApi.Customer);
const customerLogList = ref<SystemOperateLogApi.OperateLog[]>([]);

const { hasAccessByCodes } = useAccess();
const userStore = useUserStore();
const validateOwnerUser = ref(false);
const validateWrite = ref(false);
const validatePoolSelf = computed(() => {
  const owner = customer.value.ownerUserId;
  return (
    owner !== undefined &&
    owner !== null &&
    owner === userStore.userInfo?.id &&
    hasAccessByCodes(['crm:customer:pool:self'])
  );
});

/** 拉取权限列表，刷新负责人/读写状态（供顶部编辑、转移等按钮判断） */
async function refreshPermissionState() {
  // 业务管理员按负责人处理，即使没有团队成员记录也可以操作
  const canWrite = hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]);
  try {
    const list = await getPermissionList({
      bizId: customerId.value,
      bizType: BizTypeEnum.CRM_CUSTOMER,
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

const [Description] = useDescription({
  componentProps: {
    bordered: false,
    column: 4,
    class: 'mx-4',
  },
  schema: useDetailSchema(),
});

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: CustomerForm,
  destroyOnClose: true,
  type: 'drawer',
});

const [TransferModal, transferModalApi] = useVbenModal({
  connectedComponent: TransferForm,
  destroyOnClose: true,
});

const [DistributeModal, distributeModalApi] = useVbenModal({
  connectedComponent: DistributeForm,
  destroyOnClose: true,
});

/** 加载详情 */
async function loadCustomerDetail() {
  loading.value = true;
  customerId.value = Number(route.params.id);
  customer.value = await getCustomer(customerId.value);
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_CUSTOMER,
    bizId: customerId.value,
  });
  customerLogList.value = logList.list;
  void refreshPermissionState();
  loading.value = false;
}

/** 返回列表页 */
function handleBack() {
  tabs.closeCurrentTab();
  router.push('/crm/customer');
}

/** 编辑 */
function handleEdit() {
  formModalDrawerApi.setData({ id: customerId.value }).open();
}

/** 转移客户 */
function handleTransfer() {
  transferModalApi
    .setData({
      bizType: BizTypeEnum.CRM_CUSTOMER,
      id: customerId.value,
    })
    .open();
}

/** 锁定客户 */
async function handleLock() {
  try {
    await lockCustomer(customerId.value, true);
    message.success($t('ui.actionMessage.operationSuccess'));
    await loadCustomerDetail();
  } catch {
    // 错误提示已由 request 拦截器统一处理
  }
}

/** 解锁客户 */
async function handleUnlock() {
  try {
    await lockCustomer(customerId.value, false);
    message.success($t('ui.actionMessage.operationSuccess'));
    await loadCustomerDetail();
  } catch {
    // 错误提示已由 request 拦截器统一处理
  }
}

/** 领取客户 */
async function handleReceive() {
  try {
    await receiveCustomer([customerId.value]);
    message.success($t('ui.actionMessage.operationSuccess'));
    await loadCustomerDetail();
  } catch {
    // 错误提示已由 request 拦截器统一处理
  }
}

/** 分配客户 */
function handleDistributeForm() {
  distributeModalApi.setData({ id: customerId.value }).open();
}

/** 客户放入公海 */
async function handlePutPool() {
  try {
    await putCustomerPool(customerId.value);
    message.success($t('ui.actionMessage.operationSuccess'));
    await loadCustomerDetail();
  } catch {
    // 错误提示已由 request 拦截器统一处理
  }
}

/** 更新成交状态操作 */
async function handleUpdateDealStatus(): Promise<boolean> {
  const dealStatus = !customer.value.dealStatus;
  const dealStatusText = dealStatus
    ? $t('crm.customer.message.dealYes')
    : $t('crm.customer.message.dealNo');
  try {
    await confirm({
      content: $t('crm.customer.message.updateDealStatusConfirm', [
        dealStatusText,
      ]),
    });
  } catch {
    // 用户取消，不做任何处理
    return false;
  }
  try {
    await updateCustomerDealStatus(customerId.value, dealStatus);
    message.success($t('crm.customer.message.updateDealStatusSuccess'));
    await loadCustomerDetail();
    return true;
  } catch {
    // 错误提示已由 request 拦截器统一处理
    return false;
  }
}

// 加载数据
onMounted(() => {
  customerId.value = Number(route.params.id);
  loadCustomerDetail();
});
</script>

<template>
  <Page auto-content-height :title="customer?.name" :loading="loading">
    <FormModalDrawer @success="loadCustomerDetail" />
    <TransferModal @success="loadCustomerDetail" />
    <DistributeModal @success="loadCustomerDetail" />
    <template #extra>
      <div class="flex items-center gap-2">
        <Button
          v-if="validateWrite"
          type="primary"
          @click="handleEdit"
          v-access:code="['crm:customer:update']"
        >
          {{ $t('common.edit') }}
        </Button>
        <Button
          v-if="validateOwnerUser"
          type="primary"
          @click="handleTransfer"
          v-access:code="['crm:customer:update']"
        >
          {{ $t('crm.customer.action.transfer') }}
        </Button>
        <Button v-if="validateWrite" @click="handleUpdateDealStatus">
          {{ $t('crm.customer.action.updateDealStatus') }}
        </Button>
        <Button
          v-if="customer.lockStatus && validateOwnerUser"
          @click="handleUnlock"
          v-access:code="['crm:customer:update']"
        >
          {{ $t('crm.customer.action.unlock') }}
        </Button>
        <Button
          v-if="!customer.lockStatus && validateOwnerUser"
          @click="handleLock"
          v-access:code="['crm:customer:update']"
        >
          {{ $t('crm.customer.action.lock') }}
        </Button>
        <Button
          v-if="
            customer.pool &&
            (hasAccessByCodes(['crm:customer:pool:all']) || validatePoolSelf)
          "
          type="primary"
          @click="handleReceive"
          v-access:code="['crm:customer:receive']"
        >
          {{ $t('crm.customer.action.receive') }}
        </Button>
        <Button
          v-if="
            customer.pool &&
            (hasAccessByCodes(['crm:customer:pool:all']) || validatePoolSelf)
          "
          type="primary"
          @click="handleDistributeForm"
          v-access:code="['crm:customer:distribute']"
        >
          {{ $t('crm.customer.action.distribute') }}
        </Button>
        <Button
          v-if="!customer.pool && validateOwnerUser"
          @click="handlePutPool"
          v-access:code="['crm:customer:update']"
        >
          {{ $t('crm.customer.action.putPool') }}
        </Button>
      </div>
    </template>
    <Card class="min-h-[10%]">
      <Description :data="customer" />
    </Card>
    <Card class="mt-4 min-h-[60%]">
      <Tabs>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:customer:query'])"
          :tab="$t('crm.customer.tab.detail')"
          key="1"
        >
          <CustomerDetailsInfo :customer="customer" />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.customer.tab.followUp')" key="2">
          <FollowUp :biz-id="customerId" :biz-type="BizTypeEnum.CRM_CUSTOMER" />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contact:query'])"
          :tab="$t('crm.customer.tab.contact')"
          key="3"
        >
          <ContactDetailsList
            :biz-id="customerId"
            :biz-type="BizTypeEnum.CRM_CUSTOMER"
            :customer-id="customerId"
            :owner-user-id="customer.ownerUserId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.customer.tab.teamMember')" key="4">
          <PermissionList
            :biz-id="customerId"
            :biz-type="BizTypeEnum.CRM_CUSTOMER"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:business:query'])"
          :tab="$t('crm.customer.tab.business')"
          key="5"
        >
          <BusinessDetailsList
            :biz-id="customerId"
            :biz-type="BizTypeEnum.CRM_CUSTOMER"
            :customer-id="customerId"
            :owner-user-id="customer.ownerUserId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contract:query'])"
          :tab="$t('crm.customer.tab.contract')"
          key="6"
        >
          <ContractDetailsList
            :biz-id="customerId"
            :biz-type="BizTypeEnum.CRM_CUSTOMER"
            :customer-id="customerId"
            :owner-user-id="customer.ownerUserId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:owner-record:query'])"
          :tab="$t('crm.customer.tab.ownerRecord')"
          key="8"
        >
          <OwnerRecordDetailsList
            :biz-id="customerId"
            :biz-type="CrmOwnerRecordBizType.BIZ_TYPE_1"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.customer.tab.operateLog')" key="9">
          <AsyncOperateLog :log-list="customerLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
