<script setup lang="ts">
import type {CrmContactApi} from '#/api/crm/contact';
import {getContact} from '#/api/crm/contact';
import type {SystemOperateLogApi} from '#/api/system/operate-log';

import {onMounted, ref} from 'vue';
import {useRoute, useRouter} from 'vue-router';

import {useAccess} from '@vben/access';
import {Page, useVbenModal} from '@vben/common-ui';
import {useTabs} from '@vben/hooks';
import {useUserStore} from '@vben/stores';

import {Button, Card, Tabs} from 'ant-design-vue';
import {BizTypeEnum, getPermissionList, PermissionLevelEnum,} from '#/api/crm/permission';
import {useDescription} from '#/components/description';
import {AsyncOperateLog} from '#/components/operate-log';
import {$t} from '#/locales';
import { CrmOwnerRecordBizType, CrmPermissionCode } from '#/utils/constants/crm';
import {BusinessDetailsList} from '#/views/crm/business';
import {ContactDetailsInfo, ContactForm} from '#/views/crm/contact';
import {FollowUp} from '#/views/crm/followup';
import {OwnerRecordDetailsList} from '#/views/crm/ownerRecord';
import {PermissionList, TransferForm} from '#/views/crm/permission';

import {useDetailSchema} from './detail-data';
import {getOperateLogPage} from "#/api/crm/operateLog";

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const contactId = ref(0);

const contact = ref<CrmContactApi.Contact>({} as CrmContactApi.Contact);
const contactLogList = ref<SystemOperateLogApi.OperateLog[]>([]);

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
      bizId: contactId.value,
      bizType: BizTypeEnum.CRM_CONTACT,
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
  connectedComponent: ContactForm,
  destroyOnClose: true,
});

const [TransferModal, transferModalApi] = useVbenModal({
  connectedComponent: TransferForm,
  destroyOnClose: true,
});

/** 加载详情 */
async function loadContactDetail() {
  loading.value = true;
  contactId.value = Number(route.params.id);
  contact.value = await getContact(contactId.value);
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_CONTACT,
    bizId: contactId.value,
  });
  contactLogList.value = logList.list;
  void refreshPermissionState();
  loading.value = false;
}

/** 返回列表页 */
function handleBack() {
  tabs.closeCurrentTab();
  router.push('/crm/contact');
}

/** 编辑 */
function handleEdit() {
  formModalApi.setData({ id: contactId.value }).open();
}

/** 转移 */
function handleTransfer() {
  transferModalApi
    .setData({
      bizType: BizTypeEnum.CRM_CONTACT,
      id: contactId.value,
    })
    .open();
}

// 加载数据
onMounted(() => {
  contactId.value = Number(route.params.id);
  loadContactDetail();
});
</script>

<template>
  <Page auto-content-height :title="contact?.name" :loading="loading">
    <FormModal @success="loadContactDetail" />
    <TransferModal @success="loadContactDetail" />
    <template #extra>
      <div class="flex items-center gap-2">
        <Button v-if="validateWrite" type="primary" @click="handleEdit">
          {{ $t('ui.actionTitle.edit') }}
        </Button>
        <Button v-if="validateOwnerUser" type="primary" @click="handleTransfer">
          {{ $t('crm.contact.action.transfer') }}
        </Button>
      </div>
    </template>
    <Card class="min-h-[10%]">
      <Description :data="contact" />
    </Card>
    <Card class="mt-4 min-h-[60%]">
      <Tabs>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contact:query'])"
          :tab="$t('crm.contact.tab.detail')"
          key="1"
        >
          <ContactDetailsInfo :contact="contact" />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.contact.tab.followUp')" key="2">
          <FollowUp :biz-id="contactId" :biz-type="BizTypeEnum.CRM_CONTACT" />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:permission:query'])"
          :tab="$t('crm.contact.tab.teamMember')"
          key="3"
        >
          <PermissionList
            :biz-id="contactId"
            :biz-type="BizTypeEnum.CRM_CONTACT"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:business:query'])"
          :tab="$t('crm.contact.tab.business')"
          key="4"
        >
          <BusinessDetailsList
            :biz-id="contactId"
            :biz-type="BizTypeEnum.CRM_CONTACT"
            :contact-id="contactId"
            :customer-id="contact.customerId"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:owner-record:query'])"
          :tab="$t('crm.contact.tab.ownerRecord')"
          key="5"
        >
          <OwnerRecordDetailsList
            :biz-id="contactId"
            :biz-type="CrmOwnerRecordBizType.BIZ_TYPE_2"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.contact.tab.operateLog')" key="6">
          <AsyncOperateLog :log-list="contactLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
