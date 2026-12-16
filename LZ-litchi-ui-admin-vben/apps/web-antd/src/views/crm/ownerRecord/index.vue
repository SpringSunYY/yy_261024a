<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { OwnerRecordApi } from '#/api/crm/ownerRecord';

import { ref } from 'vue';

import { Page, useVbenModelDrawer } from '@vben/common-ui';
import { downloadFileFromBlobPart, getCurrentTime } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  deleteOwnerRecord,
  deleteOwnerRecordList,
  exportOwnerRecord,
  getOwnerRecordPage,
} from '#/api/crm/ownerRecord';
import { $t } from '#/locales';
import { pickSort } from '#/utils';

import { useGridColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: Form,
  destroyOnClose: true,
  type: 'drawer',
});

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

/** 创建CRM 负责人流转记录 */
// @ts-ignore
function handleCreate() {
  formModalDrawerApi.setData({}).open();
}

/** 编辑CRM 负责人流转记录 */
// @ts-ignore
function handleEdit(row: OwnerRecordApi.OwnerRecord) {
  formModalDrawerApi.setData(row).open();
}

/** 删除CRM 负责人流转记录 */
async function handleDelete(row: OwnerRecordApi.OwnerRecord) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting', [row.id]),
    key: 'action_key_msg',
  });
  try {
    await deleteOwnerRecord(row.id as number);
    message.success({
      content: $t('ui.actionMessage.deleteSuccess', [row.id]),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

/** 批量删除CRM 负责人流转记录 */
// @ts-ignore
async function handleDeleteBatch() {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    key: 'action_key_msg',
  });
  try {
    await deleteOwnerRecordList(checkedIds.value);
    message.success({
      content: $t('ui.actionMessage.deleteSuccess'),
      key: 'action_key_msg',
    });
    onRefresh();
  } finally {
    hideLoading();
  }
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: OwnerRecordApi.OwnerRecord[];
}) {
  checkedIds.value = records.map((item) => item.id);
}

/** 导出CRM 负责人流转记录 */
const exportLoading = ref(false);
async function handleExport() {
  try {
    exportLoading.value = true;
    message.loading({
      content: $t('ui.actionMessage.exporting'),
      key: 'action_key_msg',
    });
    const data = await exportOwnerRecord(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('crm.ownerRecord.ownerRecord')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useGridFormSchema(),
  },
  gridOptions: {
    columns: useGridColumns(),
    height: 'auto',
    pagerConfig: {
      enabled: true,
    },
    proxyConfig: {
      ajax: {
        query: async (ctx, formValues) => {
          const { page } = ctx || {};
          const { sortBy, sort } = pickSort(ctx);
          return await getOwnerRecordPage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
            ...(sortBy?.length ? { sortBy, sort } : {}),
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    toolbarConfig: {
      refresh: { code: 'query' },
      search: true,
    },
    sortConfig: {
      remote: true,
      multiple: true,
    },
  } as VxeTableGridOptions<OwnerRecordApi.OwnerRecord>,
  gridEvents: {
    checkboxAll: handleRowCheckboxChange,
    checkboxChange: handleRowCheckboxChange,
    sortChange: () => gridApi.query(),
  },
});
</script>

<template>
  <Page auto-content-height>
    <FormModalDrawer @success="onRefresh" />

    <Grid :table-title="$t('crm.ownerRecord.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            // {
            //   label: $t('ui.actionTitle.create', [
            //     $t('crm.ownerRecord.ownerRecord'),
            //   ]),
            //   type: 'primary',
            //   icon: ACTION_ICON.ADD,
            //   auth: ['crm:owner-record:create'],
            //   onClick: handleCreate,
            // },
            {
              label: $t('ui.actionTitle.export', [
                $t('crm.ownerRecord.ownerRecord'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['crm:owner-record:export'],
              onClick: handleExport,
              loading: exportLoading,
            },
            // {
            //   label: $t('ui.actionTitle.deleteBatch', [
            //     $t('crm.ownerRecord.ownerRecord'),
            //   ]),
            //   type: 'primary',
            //   danger: true,
            //   icon: ACTION_ICON.DELETE,
            //   disabled: isEmpty(checkedIds),
            //   auth: ['crm:owner-record:delete'],
            //   onClick: handleDeleteBatch,
            // },
          ]"
        />
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            // {
            //   label: $t('common.edit'),
            //   type: 'link',
            //   icon: ACTION_ICON.EDIT,
            //   auth: ['crm:owner-record:update'],
            //   onClick: handleEdit.bind(null, row),
            // },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              icon: ACTION_ICON.DELETE,
              auth: ['crm:owner-record:delete'],
              popConfirm: {
                title: $t('ui.actionMessage.deleteConfirm', [
                  row.id,
                  $t('crm.ownerRecord.ownerRecord'),
                ]),
                confirm: handleDelete.bind(null, row),
              },
            },
          ]"
        />
      </template>
    </Grid>
  </Page>
</template>
