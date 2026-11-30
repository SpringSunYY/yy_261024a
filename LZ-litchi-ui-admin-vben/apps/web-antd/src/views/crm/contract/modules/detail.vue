<script setup lang="ts">
import type { CrmContractApi } from '#/api/crm/contract';
import type { SystemOperateLogApi } from '#/api/system/operate-log';

import { computed, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { Page, useVbenModal } from '@vben/common-ui';
import { useTabs } from '@vben/hooks';
import { ArrowLeft } from '@vben/icons';

import { Button, Card, message, Popconfirm, Tabs } from 'ant-design-vue';

import {
  cancelContractAudit,
  getContract,
  submitContract,
} from '#/api/crm/contract';
import { getOperateLogPage } from '#/api/crm/operateLog';
import { BizTypeEnum } from '#/api/crm/permission';
import { useDescription } from '#/components/description';
import { AsyncOperateLog } from '#/components/operate-log';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import { ContractDetailsInfo } from '#/views/crm/contract';
import { FollowUp } from '#/views/crm/followup';
import { PermissionList, TransferForm } from '#/views/crm/permission';
import { ProductDetailsList } from '#/views/crm/product';
import ContractSaleOrderForm from '#/views/erp/sale/order/modules/contract-sale-order-form.vue';

import { useDetailSchema } from './detail-data';
import DetailSaleOrder from './detail-sale-order.vue';

const loading = ref(false);

const route = useRoute();
const router = useRouter();
const tabs = useTabs();

const contractId = ref(0);

const contract = ref<CrmContractApi.Contract>({} as CrmContractApi.Contract);
const contractLogList = ref<SystemOperateLogApi.OperateLog[]>([]);
const permissionListRef = ref<InstanceType<typeof PermissionList>>();

// 校验负责人权限和编辑权限
const validateOwnerUser = computed(
  () => permissionListRef.value?.validateOwnerUser,
);
const validateWrite = computed(() => permissionListRef.value?.validateWrite);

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
  // 操作日志
  const logList = await getOperateLogPage({
    bizType: BizTypeEnum.CRM_CONTRACT,
    bizId: contractId.value,
  });
  contractLogList.value = logList.list;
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
          <Button
            type="primary"
            danger
            v-access:code="['crm:contract:update']"
          >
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
          :tab="$t('crm.contract.tab.detail')"
          key="1"
          :force-render="true"
        >
          <ContractDetailsInfo :contract="contract" />
        </Tabs.TabPane>
        <Tabs.TabPane
          :tab="$t('crm.contract.tab.followUp')"
          key="2"
          :force-render="true"
        >
          <FollowUp :biz-id="contractId" :biz-type="BizTypeEnum.CRM_CONTRACT" />
        </Tabs.TabPane>
        <Tabs.TabPane
          :tab="$t('crm.contract.tab.product')"
          key="3"
          :force-render="true"
        >
          <ProductDetailsList
            :biz-id="contractId"
            :biz-type="BizTypeEnum.CRM_CONTRACT"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          :tab="$t('crm.contract.tab.saleOrder')"
          key="3-1"
          :force-render="true"
        >
          <DetailSaleOrder :crm-contract-id="contractId" />
        </Tabs.TabPane>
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
          :tab="$t('crm.contract.tab.teamMember')"
          key="5"
          :force-render="true"
        >
          <PermissionList
            ref="permissionListRef"
            :biz-id="contractId"
            :biz-type="BizTypeEnum.CRM_CONTRACT"
            :show-action="true"
            @quit-team="handleBack"
          />
        </Tabs.TabPane>
        <Tabs.TabPane
          :tab="$t('crm.contract.tab.operateLog')"
          key="6"
          :force-render="true"
        >
          <AsyncOperateLog :log-list="contractLogList" />
        </Tabs.TabPane>
      </Tabs>
    </Card>
  </Page>
</template>
