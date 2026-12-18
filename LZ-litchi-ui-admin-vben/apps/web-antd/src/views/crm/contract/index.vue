<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmContractApi } from '#/api/crm/contract';

import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import { DocAlert, Page, useVbenModelDrawer } from '@vben/common-ui';
import { downloadFileFromBlobPart } from '@vben/utils';

import { Button, message, Tabs } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  cancelContractAudit,
  deleteContract,
  exportContract,
  getContractPage,
  submitContract,
} from '#/api/crm/contract';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import { CrmPermissionCode, CrmSceneType } from '#/utils/constants/crm';
import ContractSaleOrderForm from '#/views/erp/sale/order/modules/contract-sale-order-form.vue';

import { useGridColumns, useGridFormSchema } from './data';

const { push } = useRouter();
const { hasAccessByCodes } = useAccess();
const sceneType = ref<string>(CrmSceneType.OWNER);
const hasBusinessAdmin = computed(() =>
  hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]),
);

const exportFileName = $t('crm.contract.contract');

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: ContractSaleOrderForm,
  destroyOnClose: true,
});

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

/** 导出表格 */
async function handleExport() {
  const data = await exportContract({
    ...(await gridApi.formApi.getValues()),
    sceneType: sceneType.value,
  });
  downloadFileFromBlobPart({ fileName: `${exportFileName}.xls`, source: data });
}

/** 创建合同 */
function handleCreate() {
  formModalDrawerApi.setData({ entry: 'crm', type: 'create' }).open();
}

/** 编辑合同 */
function handleEdit(row: CrmContractApi.Contract) {
  formModalDrawerApi.setData({ entry: 'crm', type: 'edit', id: row.id }).open();
}

/** 删除合同 */
async function handleDelete(row: CrmContractApi.Contract) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting', [row.name]),
    key: 'action_key_msg',
  });
  try {
    await deleteContract(row.id as number);
    message.success({
      content: $t('ui.actionMessage.deleteSuccess', [row.name]),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审核 */
async function handleSubmit(row: CrmContractApi.Contract) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.name]),
    key: 'action_key_msg',
  });
  try {
    await submitContract(row.id as number);
    message.success({
      content: $t('ui.actionMessage.submitAuditSuccess', [row.name]),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批（取消审核） */
async function handleAntiAudit(row: CrmContractApi.Contract) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.name]),
    key: 'action_key_msg',
  });
  try {
    await cancelContractAudit(row.id as number);
    message.success({
      content: $t('ui.actionMessage.antiAuditSuccess', [row.name]),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看合同详情 */
function handleDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.name);
  push({ name: 'CrmContractDetail', params: { id: row.id } });
}

/** 查看客户详情 */
function handleCustomerDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.customerName ?? row.customerId);
  push({ name: 'CrmCustomerDetail', params: { id: row.customerId } });
}

/** 查看联系人详情 */
function handleContactDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.contactName || row.signContactId);
  push({ name: 'CrmContactDetail', params: { id: row.signContactId } });
}

/** 查看商机详情 */
function handleBusinessDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.businessName ?? row.businessId);
  push({ name: 'CrmBusinessDetail', params: { id: row.businessId } });
}

/** 查看审批详情 */
function handleProcessDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.name ?? row.processInstanceId);
  push({
    name: 'BpmProcessInstanceDetail',
    query: { id: row.processInstanceId },
  });
}

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useGridColumns(),
    height: 'auto',
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          return await getContractPage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            sceneType: sceneType.value,
            ...formValues,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    toolbarConfig: {
      refresh: { code: 'query' },
      search: true,
    },
  } as VxeTableGridOptions<CrmContractApi.Contract>,
});

function onChangeSceneType(key: number | string) {
  sceneType.value = key.toString();
  gridApi.query();
}
</script>

<template>
  <Page auto-content-height>
    <template #doc>
      <DocAlert
        :title="$t('crm.contract.contract')"
        url="https://doc.iocoder.cn/crm/contract/"
      />
      <DocAlert
        title="【通用】数据权限"
        url="https://doc.iocoder.cn/crm/permission/"
      />
    </template>

    <FormModalDrawer entry="crm" @success="onRefresh" />
    <Grid>
      <template #top>
        <Tabs class="border-none" @change="onChangeSceneType">
          <Tabs.TabPane
            :tab="$t('crm.contract.tabPane.myResponsible')"
            key="1"
          />
          <Tabs.TabPane
            :tab="$t('crm.contract.tabPane.myParticipant')"
            key="2"
          />
          <Tabs.TabPane
            :tab="$t('crm.contract.tabPane.subordinateResponsible')"
            key="3"
          />
          <Tabs.TabPane
            v-if="hasBusinessAdmin"
            :tab="$t('crm.contract.tabPane.all')"
            key="4"
          />
        </Tabs>
      </template>
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('crm.contract.contract')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['crm:contract:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['crm:contract:export'],
              onClick: handleExport,
            },
          ]"
        />
      </template>
      <template #name="{ row }">
        <Button type="link" @click="handleDetail(row)">
          {{ row.name }}
        </Button>
      </template>
      <template #customerName="{ row }">
        <Button type="link" @click="handleCustomerDetail(row)">
          {{ row.customerName }}
        </Button>
      </template>
      <template #businessName="{ row }">
        <Button type="link" @click="handleBusinessDetail(row)">
          {{ row.businessName }}
        </Button>
      </template>
      <template #signContactName="{ row }">
        <Button type="link" @click="handleContactDetail(row)">
          {{ row.signContactName }}
        </Button>
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['crm:contract:update'],
              onClick: handleEdit.bind(null, row),
              ifShow:
                row.auditStatus === CommonAuditStatusEnum.DRAFT ||
                row.auditStatus === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('common.detail'),
              type: 'link',
              icon: ACTION_ICON.VIEW,
              auth: ['crm:contract:query'],
              onClick: handleDetail.bind(null, row),
            },
          ]"
          :drop-down-actions="[
            {
              label: $t('crm.contract.action.submit'),
              type: 'link',
              auth: ['crm:contract:update'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.auditStatus === CommonAuditStatusEnum.DRAFT ||
                row.auditStatus === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['crm:contract:update'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.auditStatus !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['crm:contract:update'],
              popConfirm: {
                title: $t('erp.saleOrder.message.confirmAntiAudit', [
                  $t('crm.contract.action.antiAudit'),
                  row.name,
                ]),
                confirm: handleAntiAudit.bind(null, row),
              },
              ifShow: row.auditStatus === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              auth: ['crm:contract:delete'],
              popConfirm: {
                title: $t('ui.actionMessage.deleteConfirm', [row.name]),
                confirm: handleDelete.bind(null, row),
              },
            },
          ]"
        />
      </template>
    </Grid>
  </Page>
</template>
