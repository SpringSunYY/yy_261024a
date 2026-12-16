<script setup lang="ts">
import type { CrmBusinessApi } from '#/api/crm/business';
import type { SystemOperateLogApi } from '#/api/system/operate-log';

import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import { Page, useVbenModal } from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { useUserStore } from '@vben/stores';

import { Button, Card, Tabs } from 'ant-design-vue';

import { getBusiness } from '#/api/crm/business';
import { getOperateLogPage } from '#/api/crm/operateLog';
import {
  BizTypeEnum,
  getPermissionList,
  PermissionLevelEnum,
} from '#/api/crm/permission';
import { useDescription } from '#/components/description';
import { AsyncOperateLog } from '#/components/operate-log';
import { $t } from '#/locales';
import { CrmOwnerRecordBizType, CrmPermissionCode } from '#/utils/constants/crm';
import {
  BusinessDetailsInfo,
  BusinessForm,
  UpStatusForm,
} from '#/views/crm/business';
import { ContactDetailsList } from '#/views/crm/contact';
import { ContractDetailsList } from '#/views/crm/contract';
import { FollowUp } from '#/views/crm/followup';
import { OwnerRecordDetailsList } from '#/views/crm/ownerRecord';
import { PermissionList, TransferForm } from '#/views/crm/permission';
import { ProductDetailsList } from '#/views/crm/product';

import { useDetailSchema } from './detail-data';

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const businessId = ref(0);

const business = ref<CrmBusinessApi.Business>({} as CrmBusinessApi.Business);
const businessLogList = ref<SystemOperateLogApi.OperateLog[]>([]);

const { hasAccessByCodes } = useAccess();
const userStore = useUserStore();
// 负责人/读写校验：由当前页直接拉取权限列表得出，不依赖团队成员 Tab 是否已渲染
const validateOwnerUser = ref(false);
const validateWrite = ref(false);

/** 拉取权限列表，刷新负责人/读写状态（供顶部编辑、转移等按钮判断） */
async function refreshPermissionState() {
  // 业务管理员按负责人处理，即使没有团队成员记录也可以操作
  const canWrite = hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]);
  try {
    const list = await getPermissionList({
      bizId: businessId.value,
      bizType: BizTypeEnum.CRM_BUSINESS,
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

const [FormModal, formModalApi] = useVbenModal({
  connectedComponent: BusinessForm,
  destroyOnClose: true,
});

const [TransferModal, transferModalApi] = useVbenModal({
  connectedComponent: TransferForm,
  destroyOnClose: true,
});

const [UpStatusModal, upStatusModalApi] = useVbenModal({
  connectedComponent: UpStatusForm,
  destroyOnClose: true,
});

/** 加载详情 */
async function loadBusinessDetail() {
  loading.value = true;
  const data = await getBusiness(businessId.value);
  business.value = data;
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_BUSINESS,
    bizId: businessId.value,
  });
  businessLogList.value = logList.list;
  void refreshPermissionState();
  loading.value = false;
}

/** 返回列表页 */
function handleBack() {
  tabs.closeCurrentTab();
  router.push('/crm/business');
}

/** 编辑 */
function handleEdit() {
  formModalApi.setData({ id: businessId.value }).open();
}

/** 转移线索 */
function handleTransfer() {
  transferModalApi
    .setData({
      bizType: BizTypeEnum.CRM_BUSINESS,
      id: businessId.value,
    })
    .open();
}

/** 更新商机状态操作 */
async function handleUpdateStatus() {
  upStatusModalApi.setData(business.value).open();
}

// 加载数据
onMounted(() => {
  businessId.value = Number(route.params.id);
  loadBusinessDetail();
});
</script>

<template>
  <Page auto-content-height :title="business?.name" :loading="loading">
    <FormModal @success="loadBusinessDetail" />
    <TransferModal @success="loadBusinessDetail" />
    <UpStatusModal @success="loadBusinessDetail" />
    <template #extra>
      <div class="flex items-center gap-2">
        <Button v-if="validateWrite" type="primary" @click="handleEdit">
          {{ $t('ui.actionTitle.edit') }}
        </Button>
        <Button v-if="validateWrite" @click="handleUpdateStatus">
          {{ $t('crm.business.action.changeStatus') }}
        </Button>
        <Button v-if="validateOwnerUser" @click="handleTransfer">
          {{ $t('crm.business.action.transfer') }}
        </Button>
      </div>
    </template>
    <Card class="min-h-[10%]">
      <Description :data="business" />
    </Card>
    <Card class="mt-4 min-h-[60%]">
      <Tabs>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:business:query'])"
          :tab="$t('crm.business.tab.detail')"
          key="1"
        >
          <BusinessDetailsInfo :business="business" />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.business.tab.followUp')" key="2">
          <FollowUp :biz-id="businessId" :biz-type="BizTypeEnum.CRM_BUSINESS" />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contact:query'])"
          :tab="$t('crm.business.tab.contact')"
          key="3"
        >
          <ContactDetailsList
            :biz-id="businessId"
            :biz-type="BizTypeEnum.CRM_BUSINESS"
            :business-id="businessId"
            :customer-id="business.customerId"
            :owner-user-id="business.ownerUserId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['erp:product:query'])"
          :tab="$t('crm.business.tab.product')"
          key="4"
        >
          <ProductDetailsList
            :biz-id="businessId"
            :biz-type="BizTypeEnum.CRM_BUSINESS"
            :business="business"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contract:query'])"
          :tab="$t('crm.business.tab.contract')"
          key="5"
        >
          <ContractDetailsList
            :biz-id="businessId"
            :biz-type="BizTypeEnum.CRM_BUSINESS"
            :business-id="businessId"
            :customer-id="business.customerId"
            :owner-user-id="business.ownerUserId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:permission:query'])"
          :tab="$t('crm.business.tab.teamMember')"
          key="6"
        >
          <PermissionList
            :biz-id="businessId"
            :biz-type="BizTypeEnum.CRM_BUSINESS"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:owner-record:query'])"
          :tab="$t('crm.business.tab.ownerRecord')"
          key="7"
        >
          <OwnerRecordDetailsList
            :biz-id="businessId"
            :biz-type="CrmOwnerRecordBizType.BIZ_TYPE_4"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.business.tab.operateLog')" key="8">
          <AsyncOperateLog :log-list="businessLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
