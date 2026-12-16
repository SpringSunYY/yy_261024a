<script setup lang="ts">
import type { CrmClueApi } from '#/api/crm/clue';
import type { SystemOperateLogApi } from '#/api/system/operate-log';

import { defineAsyncComponent, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import {
  confirm,
  Page,
  useVbenModal,
  useVbenModelDrawer,
} from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { ArrowLeft } from '@vben/icons';
import { useUserStore } from '@vben/stores';

import { Button, Card, message, Tabs } from 'ant-design-vue';

import { getClue, transformClue } from '#/api/crm/clue';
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
import { FollowUp } from '#/views/crm/followup';
import { OwnerRecordDetailsList } from '#/views/crm/ownerRecord';
import { PermissionList, TransferForm } from '#/views/crm/permission';

import { useDetailSchema } from './detail-data';
import ClueForm from './form.vue';

const ClueDetailsInfo = defineAsyncComponent(() => import('./detail-info.vue'));

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const clueId = ref(0);

const clue = ref<CrmClueApi.Clue>({} as CrmClueApi.Clue);
const clueLogList = ref<SystemOperateLogApi.OperateLog[]>([]);

const { hasAccessByCodes } = useAccess();
const userStore = useUserStore();
const isBusinessAdmin = ref(false);
// 负责人/读写校验：由当前页直接拉取权限列表得出，不依赖团队成员 Tab 是否已渲染
const validateOwnerUser = ref(false);
const validateWrite = ref(false);

/** 拉取权限列表，刷新负责人/读写状态（供顶部编辑、转移等按钮判断） */
async function refreshPermissionState() {
  // 业务管理员按负责人处理，即使线索没有团队成员记录也可以操作
  isBusinessAdmin.value = hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]);
  const canWrite = isBusinessAdmin.value;
  try {
    const list = await getPermissionList({
      bizId: clueId.value,
      bizType: BizTypeEnum.CRM_CLUE,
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

const [FormModal, formModalApi] = useVbenModelDrawer({
  connectedComponent: ClueForm,
  destroyOnClose: true,
});

const [TransferModal, transferModalApi] = useVbenModal({
  connectedComponent: TransferForm,
  destroyOnClose: true,
});

/** 加载线索详情 */
async function loadClueDetail() {
  loading.value = true;
  const data = await getClue(clueId.value);
  clue.value = data;
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_CLUE,
    bizId: clueId.value,
  });
  clueLogList.value = logList.list;
  void refreshPermissionState();
  loading.value = false;
}

/** 返回列表页 */
function handleBack() {
  tabs.closeCurrentTab();
  router.push('/crm/clue');
}

/** 编辑线索 */
function handleEdit() {
  formModalApi.setData({ id: clueId.value }).open();
}

/** 转移线索 */
function handleTransfer() {
  transferModalApi
    .setData({
      bizType: BizTypeEnum.CRM_CLUE,
      id: clueId.value,
    })
    .open();
}

/** 转化为客户 */
async function handleTransform(): Promise<boolean> {
  try {
    await confirm({
      content: $t('crm.clue.message.transformConfirm'),
    });
  } catch {
    // 用户取消，不做任何处理
    return false;
  }
  try {
    const res = await transformClue(clueId.value);
    if (!res) {
      message.error($t('crm.clue.message.transformFailed'));
      return false;
    }
    message.success($t('crm.clue.message.transformSuccess'));
    await loadClueDetail();
    return true;
  } catch {
    return false;
  }
}

// 加载数据
onMounted(() => {
  clueId.value = Number(route.params.id);
  loadClueDetail();
});
</script>

<template>
  <Page auto-content-height :title="clue?.name" :loading="loading">
    <FormModal @success="loadClueDetail" />
    <TransferModal @success="loadClueDetail" />
    <template #extra>
      <div class="flex items-center gap-2">
        <Button @click="handleBack">
          <ArrowLeft class="size-5" />
          {{ $t('common.back') }}
        </Button>
        <Button
          v-if="validateWrite"
          type="primary"
          @click="handleEdit"
          v-access:code="['crm:clue:update']"
        >
          {{ $t('ui.actionTitle.edit') }}
        </Button>
        <Button v-if="validateOwnerUser" type="primary" @click="handleTransfer">
          {{ $t('crm.clue.action.transfer') }}
        </Button>
        <Button
          v-if="validateOwnerUser && !clue?.transformStatus"
          type="primary"
          @click="handleTransform"
        >
          {{ $t('crm.clue.action.transform') }}
        </Button>
      </div>
    </template>
    <Card class="min-h-[10%]">
      <Description :data="clue" />
    </Card>
    <Card class="mt-4 min-h-[60%]">
      <Tabs>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:clue:query'])"
          :tab="$t('crm.clue.tab.detail')"
          key="1"
        >
          <ClueDetailsInfo :clue="clue" />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.clue.tab.followUp')" key="2">
          <FollowUp
            :biz-id="clueId"
            :biz-type="BizTypeEnum.CRM_CLUE"
            :can-write="validateWrite"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.clue.tab.teamMember')" key="3">
          <PermissionList
            :biz-id="clueId"
            :biz-type="BizTypeEnum.CRM_CLUE"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:owner-record:query'])"
          :tab="$t('crm.clue.tab.ownerRecord')"
          key="4"
        >
          <OwnerRecordDetailsList
            :biz-id="clueId"
            :biz-type="CrmOwnerRecordBizType.BIZ_TYPE_5"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.clue.tab.operateLog')" key="5">
          <AsyncOperateLog :log-list="clueLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
