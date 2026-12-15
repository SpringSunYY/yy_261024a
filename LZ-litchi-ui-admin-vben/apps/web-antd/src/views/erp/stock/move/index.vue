<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpStockMoveApi } from '#/api/erp/stock/move';
import type { PrintTemplateSelectExpose } from '#/components/print/print';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import {
  DocAlert,
  Page,
  useVbenModal,
  useVbenModelDrawer,
} from '@vben/common-ui';
import { downloadFileFromBlobPart, getCurrentTime, isEmpty } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  cancelStockMoveAudit,
  deleteStockMove,
  exportStockMove,
  getStockMovePage,
  submitStockMoveAudit,
} from '#/api/erp/stock/move';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM } from '#/utils';
import { CommonAuditStatusEnum } from '#/utils/constants/common';

import { useGridColumns, useGridFormSchema } from './data';
import DetailInfo from './modules/detail-info.vue';
import Form from './modules/form.vue';

defineOptions({ name: 'ErpStockMove' });

/** ERP 库存调拨单列表 */
const { push } = useRouter();

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: Form,
  destroyOnClose: true,
});

/** 只读详情弹窗 */
const [DetailInfoModal, detailInfoModalApi] = useVbenModal({
  connectedComponent: DetailInfo,
  destroyOnClose: true,
  externalCloseConfirm: false,
});

/** 刷新表格 */
function handleRefresh() {
  gridApi.query();
}

/** 导出表格 */
const exportLoading = ref(false);
async function handleExport() {
  try {
    exportLoading.value = true;
    message.loading({
      content: $t('ui.actionMessage.exporting'),
      key: 'action_key_msg',
    });
    const data = await exportStockMove(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.stockMove.stockMove')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 新增库存调拨单 */
function handleCreate() {
  formModalDrawerApi.setData({ type: 'create' }).open();
}

/** 编辑库存调拨单 */
function handleEdit(row: ErpStockMoveApi.StockMove) {
  formModalDrawerApi.setData({ type: 'edit', id: row.id }).open();
}

/** 删除库存调拨单 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deleteStockMove(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpStockMoveApi.StockMove) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitStockMoveAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpStockMoveApi.StockMove) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelStockMoveAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpStockMoveApi.StockMove) {
  setPendingExtraTitle(row.no ?? row.processInstanceId);
  push({
    name: 'BpmProcessInstanceDetail',
    query: { id: row.processInstanceId },
  });
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: ErpStockMoveApi.StockMove[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情 */
function handleDetail(row: ErpStockMoveApi.StockMove) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpStockMoveApi.StockMove) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_STOCK_MOVE,
    bizId: row.id,
    bizNo: row.no,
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
          return await getStockMovePage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    toolbarConfig: {
      refresh: true,
      search: true,
    },
  } as VxeTableGridOptions<ErpStockMoveApi.StockMove>,
  gridEvents: {
    checkboxAll: handleRowCheckboxChange,
    checkboxChange: handleRowCheckboxChange,
  },
});
</script>

<template>
  <Page auto-content-height>
    <template #doc>
      <DocAlert
        :title="$t('erp.stockMove.docTitle')"
        url="https://doc.iocoder.cn/erp/stock-move-check/"
      />
    </template>

    <FormModalDrawer @success="handleRefresh" />
    <DetailInfoModal />

    <PrintTemplateSelect ref="printRef" />
    <Grid :table-title="$t('erp.stockMove.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [
                $t('erp.stockMove.stockMove'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:stock-move:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:stock-move:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('ui.actionTitle.deleteBatch', [
                $t('erp.stockMove.stockMove'),
              ]),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:stock-move:delete'],
              popConfirm: {
                title: $t('erp.stockMove.message.deleteSelectedData'),
                confirm: handleDelete.bind(null, checkedIds),
              },
            },
          ]"
        />
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.detail'),
              type: 'link',
              icon: ACTION_ICON.VIEW,
              auth: ['erp:stock-move:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:stock-move:update'],
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
              onClick: handleEdit.bind(null, row),
            },
          ]"
          :drop-down-actions="[
            {
              label: $t('crm.contract.action.submit'),
              type: 'link',
              auth: ['erp:stock-move:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:stock-move:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:stock-move:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:stock-move:update-status'],
              popConfirm: {
                title: $t('erp.stockMove.message.confirmAntiAudit', [
                  $t('crm.contract.action.antiAudit'),
                  row.no,
                ]),
                confirm: handleAntiAudit.bind(null, row),
              },
              ifShow: row.status === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              icon: ACTION_ICON.DELETE,
              auth: ['erp:stock-move:delete'],
              popConfirm: {
                title: $t('ui.actionMessage.deleteConfirm', [row.no]),
                confirm: handleDelete.bind(null, [row.id!]),
              },
            },
          ]"
        />
      </template>
    </Grid>
  </Page>
</template>
