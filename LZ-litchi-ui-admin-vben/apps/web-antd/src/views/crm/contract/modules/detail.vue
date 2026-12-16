<script setup lang="ts">
import type { CrmContractApi } from '#/api/crm/contract';
import type { SystemOperateLogApi } from '#/api/system/operate-log';

import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import { Page, useVbenModal } from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { ArrowLeft } from '@vben/icons';
import { useUserStore } from '@vben/stores';

import { Button, Card, message, Popconfirm, Tabs } from 'ant-design-vue';

import {
  cancelContractAudit,
  getContract,
  submitContract,
} from '#/api/crm/contract';
import {
  BizTypeEnum,
  getPermissionList,
  PermissionLevelEnum,
} from '#/api/crm/permission';
import { useDescription } from '#/components/description';
import { AsyncOperateLog } from '#/components/operate-log';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import { CrmOwnerRecordBizType, CrmPermissionCode } from '#/utils/constants/crm';
import { ContractDetailsInfo } from '#/views/crm/contract';
import { FollowUp } from '#/views/crm/followup';
import { OwnerRecordDetailsList } from '#/views/crm/ownerRecord';
import { PermissionList, TransferForm } from '#/views/crm/permission';
import { ProductDetailsList } from '#/views/crm/product';
import ContractSaleOrderForm from '#/views/erp/sale/order/modules/contract-sale-order-form.vue';

import { useDetailSchema } from './detail-info';
import {getOperateLogPage} from "#/api/crm/operateLog";

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const contractId = ref(0);

const contract = ref<CrmContractApi.Contract>({} as CrmContractApi.Contract);
const contractLogList = ref<SystemOperateLogApi.OperateLog[]>([]);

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
      bizId: contractId.value,
      bizType: BizTypeEnum.CRM_CONTRACT,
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
  connectedComponent: ContractSaleOrderForm,
  destroyOnClose: true,
});

const [TransferModal, transferModalApi] = useVbenModal({
  connectedComponent: TransferForm,
  destroyOnClose: true,
});

/** 加载合同详情 */
async function loadContractDetail() {
  loading.value = true;
  contract.value = await getContract(contractId.value);
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_CONTRACT,
    bizId: contractId.value,
  });
  contractLogList.value = logList.list;
  void refreshPermissionState();
  loading.value = false;
}

/** 返回列表页 */
function handleBack() {
  tabs.closeCurrentTab();
  router.push('/crm/contract');
}

/** 编辑 */
function handleEdit() {
  formModalApi
    .setData({ entry: 'crm', type: 'edit', id: contractId.value })
    .open();
}

/** 转移 */
function handleTransfer() {
  transferModalApi
    .setData({
      bizType: BizTypeEnum.CRM_CONTRACT,
      id: contractId.value,
    })
    .open();
}

/** 提交审核 */
async function handleSubmit() {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submitting', [contract.value.name]),
    key: 'action_key_msg',
  });
  try {
    await submitContract(contractId.value);
    message.success({
      content: $t('ui.actionMessage.submitSuccess', [contract.value.name]),
      key: 'action_key_msg',
    });
    await loadContractDetail();
  } finally {
    hideLoading();
  }
}

/** 反审批（取消审核） */
async function handleAntiAudit() {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submitting', [contract.value.name]),
    key: 'action_key_msg',
  });
  try {
    await cancelContractAudit(contractId.value);
    message.success({
      content: $t('ui.actionMessage.submitSuccess', [contract.value.name]),
      key: 'action_key_msg',
    });
    await loadContractDetail();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail() {
  setPendingExtraTitle(contract.value.name ?? contract.value.processInstanceId);
  router.push({
    name: 'BpmProcessInstanceDetail',
    query: { id: contract.value.processInstanceId },
  });
}

// 加载数据
onMounted(() => {
  contractId.value = Number(route.params.id);
  loadContractDetail();
});
</script>

<template>
  <Page auto-content-height :title="contract?.name" :loading="loading">
    <FormModal entry="crm" @success="loadContractDetail" />
    <TransferModal @success="loadContractDetail" />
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
          v-access:code="['crm:contract:update']"
        >
          {{ $t('ui.actionTitle.edit') }}
        </Button>
        <Button v-if="validateOwnerUser" type="primary" @click="handleTransfer">
          {{ $t('crm.contract.action.transfer') }}
        </Button>
        <Button
          v-if="
            contract?.auditStatus === CommonAuditStatusEnum.DRAFT ||
            contract?.auditStatus === CommonAuditStatusEnum.REJECT
          "
          type="primary"
          @click="handleSubmit"
          v-access:code="['crm:contract:update']"
        >
          {{ $t('crm.contract.action.submit') }}
        </Button>
        <Button
          v-if="contract?.auditStatus !== CommonAuditStatusEnum.DRAFT"
          type="primary"
          @click="handleProcessDetail"
          v-access:code="['crm:contract:update']"
        >
          {{ $t('crm.backlog.action.viewApproval') }}
        </Button>
        <Popconfirm
          v-if="contract?.auditStatus === CommonAuditStatusEnum.APPROVE"
          :title="
            $t('erp.saleOrder.message.confirmAntiAudit', [
              $t('crm.contract.action.antiAudit'),
              contract?.name,
            ])
          "
          @confirm="handleAntiAudit"
        >
          <Button type="primary" danger v-access:code="['crm:contract:update']">
            {{ $t('crm.contract.action.antiAudit') }}
          </Button>
        </Popconfirm>
      </div>
    </template>
    <Card class="min-h-[10%]">
      <Description :data="contract" />
    </Card>
    <Card class="mt-4 min-h-[60%]">
      <Tabs>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:contract:query'])"
          :tab="$t('crm.contract.tab.detail')"
          key="1"
        >
          <ContractDetailsInfo :contract="contract" />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.contract.tab.followUp')" key="2">
          <FollowUp :biz-id="contractId" :biz-type="BizTypeEnum.CRM_CONTRACT" />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:product:query'])"
          :tab="$t('crm.contract.tab.product')"
          key="3"
        >
          <ProductDetailsList
            :biz-id="contractId"
            :biz-type="BizTypeEnum.CRM_CONTRACT"
            :contract="contract"
          />
        </Tabs.TabPane>
        <!-- 合同与销售订单为一体化数据，销售订单已在「详情」Tab 中展示 -->
        <!--        <Tabs.TabPane-->
        <!--          :tab="$t('crm.contract.tab.receivable')"-->
        <!--          key="4"-->
        <!--          :force-render="true"-->
        <!--        >-->
        <!--          <ReceivablePlanDetailsList-->
        <!--            :contract-id="contractId"-->
        <!--            :customer-id="contract.customerId"-->
        <!--          />-->
        <!--          <ReceivableDetailsList-->
        <!--            :contract-id="contractId"-->
        <!--            :customer-id="contract.customerId"-->
        <!--          />-->
        <!--        </Tabs.TabPane>-->
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:permission:query'])"
          :tab="$t('crm.contract.tab.teamMember')"
          key="5"
        >
          <PermissionList
            :biz-id="contractId"
            :biz-type="BizTypeEnum.CRM_CONTRACT"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          v-if="hasAccessByCodes(['crm:owner-record:query'])"
          :tab="$t('crm.contract.tab.ownerRecord')"
          key="6"
        >
          <OwnerRecordDetailsList
            :biz-id="contractId"
            :biz-type="CrmOwnerRecordBizType.BIZ_TYPE_3"
          />
        </Tabs.TabPane>
        <Tabs.TabPane :tab="$t('crm.contract.tab.operateLog')" key="7">
          <AsyncOperateLog :log-list="contractLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
