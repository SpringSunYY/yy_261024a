<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmClueApi } from '#/api/crm/clue';

import { computed, ref } from 'vue';
import { useRouter } from 'vue-router';

import { useAccess } from '@vben/access';
import { DocAlert, Page, useVbenModelDrawer } from '@vben/common-ui';
import { downloadFileFromBlobPart } from '@vben/utils';

import { Button, message, Tabs } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import { deleteClue, exportClue, getCluePage } from '#/api/crm/clue';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { CrmPermissionCode, CrmSceneType } from '#/utils/constants/crm';

import { useGridColumns, useGridFormSchema } from './data';
import Form from './modules/form.vue';

const { push } = useRouter();
const { hasAccessByCodes } = useAccess();
const sceneType = ref<string>(CrmSceneType.OWNER);
const hasBusinessAdmin = computed(() => hasAccessByCodes([CrmPermissionCode.BUSINESS_ADMIN]));

const tableTitle = $t('crm.clue.list');
const exportFileName = $t('crm.clue.clue');

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: Form,
  destroyOnClose: true,
});

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

/** 创建线索 */
function handleCreate() {
  formModalDrawerApi.setData(null).open();
}

/** 编辑线索 */
function handleEdit(row: CrmClueApi.Clue) {
  formModalDrawerApi.setData(row).open();
}

/** 删除线索 */
async function handleDelete(row: CrmClueApi.Clue) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting', [row.name]),
    key: 'action_key_msg',
  });
  try {
    await deleteClue(row.id as number);
    message.success({
      content: $t('ui.actionMessage.deleteSuccess', [row.name]),
      key: 'action_key_msg',
    });
    onRefresh();
  } catch {
    hideLoading();
  }
}

/** 导出表格 */
async function handleExport() {
  const data = await exportClue({ ...(await gridApi.formApi.getValues()), sceneType: sceneType.value });
  downloadFileFromBlobPart({ fileName: `${exportFileName}.xls`, source: data });
}

/** 查看线索详情 */
function handleDetail(row: CrmClueApi.Clue) {
  setPendingExtraTitle(row.name ?? row.id);
  push({ name: 'CrmClueDetail', params: { id: row.id } });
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
          return await getCluePage({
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
  } as VxeTableGridOptions<CrmClueApi.Clue>,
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
        :title="$t('crm.clue.clue')"
        url="https://doc.iocoder.cn/crm/clue/"
      />
      <DocAlert
        title="【通用】数据权限"
        url="https://doc.iocoder.cn/crm/permission/"
      />
    </template>

    <FormModalDrawer @success="onRefresh" />
    <Grid :table-title="tableTitle">
      <template #top>
        <Tabs class="border-none" @change="onChangeSceneType">
          <Tabs.TabPane :tab="$t('crm.clue.tabPane.myResponsible')" key="1" />
          <Tabs.TabPane :tab="$t('crm.clue.tabPane.myParticipant')" key="2" />
          <Tabs.TabPane
            :tab="$t('crm.clue.tabPane.subordinateResponsible')"
            key="3"
          />
          <Tabs.TabPane
            v-if="hasBusinessAdmin"
            :tab="$t('crm.clue.tabPane.all')"
            key="4"
          />
        </Tabs>
      </template>
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('crm.clue.clue')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['crm:clue:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['crm:clue:export'],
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
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['crm:clue:update'],
              onClick: handleEdit.bind(null, row),
            },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              icon: ACTION_ICON.DELETE,
              auth: ['crm:clue:delete'],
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
