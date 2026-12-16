<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmCustomerApi } from '#/api/crm/customer';

import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import {
  DocAlert,
  Page,
  useVbenModal,
  useVbenModelDrawer,
} from '@vben/common-ui';
import { downloadFileFromBlobPart } from '@vben/utils';

import { Button, message, Tabs } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  deleteCustomer,
  exportCustomer,
  getCustomerPage,
} from '#/api/crm/customer';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { CrmPermissionCode, CrmSceneType } from '#/utils/constants/crm';

import { useGridColumns, useGridFormSchema } from './data';
import DuplicateModal from './modules/duplicate-modal.vue';
import Form from './modules/form.vue';
import ImportForm from './modules/import-form.vue';

const { push } = useRouter();
const { hasAccessByCodes } = useAccess();
const sceneType = ref<string>(CrmSceneType.OWNER);
const hasBusinessAdmin = computed(() =>
  hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]),
);
const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: Form,
  destroyOnClose: true,
});

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

const [ImportModal, importModalApi] = useVbenModal({
  connectedComponent: ImportForm,
  destroyOnClose: true,
});

/** 客户查重弹窗 */
const [CustomerDuplicateModal, duplicateModalApi] = useVbenModal({
  connectedComponent: DuplicateModal,
  destroyOnClose: true,
});

/** 打开客户查重弹窗 */
function handleDuplicate() {
  duplicateModalApi.open();
}

/** 导入客户 */
function handleImport() {
  importModalApi.open();
}

/** 导出表格 */
const exportLoading = ref(false);

async function handleExport() {
  try {
    exportLoading.value = true;
    const data = await exportCustomer({ ...(await gridApi.formApi.getValues()), sceneType: sceneType.value });
    downloadFileFromBlobPart({
      fileName: `${$t('crm.customer.customer')}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 创建客户 */
function handleCreate() {
  formModalDrawerApi.setData(null).open();
}

/** 编辑客户 */
function handleEdit(row: CrmCustomerApi.Customer) {
  formModalDrawerApi.setData(row).open();
}

/** 删除客户 */
async function handleDelete(row: CrmCustomerApi.Customer) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting', [row.name]),
    key: 'action_key_msg',
  });
  try {
    await deleteCustomer(row.id as number);
    message.success({
      content: $t('ui.actionMessage.deleteSuccess', [row.name]),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看客户详情 */
function handleDetail(row: CrmCustomerApi.Customer) {
  setPendingExtraTitle(row.name ?? row.id);
  push({ name: 'CrmCustomerDetail', params: { id: row.id } });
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
          return await getCustomerPage({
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
  } as VxeTableGridOptions<CrmCustomerApi.Customer>,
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
        :title="$t('crm.customer.list')"
        url="https://doc.iocoder.cn/crm/customer/"
      />
      <DocAlert
        title="【通用】数据权限"
        url="https://doc.iocoder.cn/crm/permission/"
      />
    </template>

    <FormModalDrawer @success="onRefresh" />
    <ImportModal @success="onRefresh" />
    <CustomerDuplicateModal />
    <Grid>
      <template #top>
        <Tabs class="border-none" @change="onChangeSceneType">
          <Tabs.TabPane
            :tab="$t('crm.customer.tabPane.myResponsible')"
            key="1"
          />
          <Tabs.TabPane
            :tab="$t('crm.customer.tabPane.myParticipant')"
            key="2"
          />
          <Tabs.TabPane
            :tab="$t('crm.customer.tabPane.subordinateResponsible')"
            key="3"
          />
          <Tabs.TabPane
            v-if="hasBusinessAdmin"
            :tab="$t('crm.customer.tabPane.all')"
            key="4"
          />
        </Tabs>
      </template>
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('crm.customer.customer')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['crm:customer:create'],
              onClick: handleCreate,
            },
            {
              label: $t('crm.customer.message.duplicate'),
              type: 'primary',
              icon: ACTION_ICON.SEARCH,
              auth: ['crm:customer:create'],
              onClick: handleDuplicate,
            },
            {
              label: $t('ui.actionTitle.import'),
              type: 'primary',
              icon: ACTION_ICON.UPLOAD,
              auth: ['crm:customer:import'],
              onClick: handleImport,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['crm:customer:export'],
              onClick: handleExport,
              loading: exportLoading,
            },
          ]"
        />
      </template>
      <template #name="{ row }">
        <Button type="link" @click="handleDetail(row)">
          {{ row.name }}
        </Button>
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['crm:customer:update'],
              onClick: handleEdit.bind(null, row),
            },
            {
              label: $t('common.detail'),
              type: 'link',
              icon: ACTION_ICON.VIEW,
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              icon: ACTION_ICON.DELETE,
              auth: ['crm:customer:delete'],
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
