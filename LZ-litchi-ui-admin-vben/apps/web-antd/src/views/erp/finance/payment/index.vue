<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpFinancePaymentApi } from '#/api/erp/finance/payment';
import type { PrintTemplateSelectExpose } from '#/components/print/print';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { DocAlert, Page, useVbenModal } from '@vben/common-ui';
import { downloadFileFromBlobPart, getCurrentTime, isEmpty } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  cancelFinancePaymentAudit,
  deleteFinancePayment,
  exportFinancePayment,
  getFinancePaymentPage,
  submitFinancePaymentAudit,
} from '#/api/erp/finance/payment';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM } from '#/utils';
import { CommonAuditStatusEnum } from '#/utils/constants/common';

import { useGridColumns, useGridFormSchema } from './data';
import DetailInfo from './modules/detail-info.vue';
import Form from './modules/form.vue';

defineOptions({ name: 'ErpFinancePayment' });

/** ERP 付款单列表 */
const { push } = useRouter();

const [FormModal, formModalApi] = useVbenModal({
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
    const data = await exportFinancePayment(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.payment.payment')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 新增付款单 */
function handleCreate() {
  formModalApi.setData({ type: 'create' }).open();
}

/** 编辑付款单 */
function handleEdit(row: ErpFinancePaymentApi.FinancePayment) {
  formModalApi.setData({ type: 'edit', id: row.id }).open();
}

/** 删除付款单 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deleteFinancePayment(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpFinancePaymentApi.FinancePayment) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitFinancePaymentAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpFinancePaymentApi.FinancePayment) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelFinancePaymentAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpFinancePaymentApi.FinancePayment) {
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
  records: ErpFinancePaymentApi.FinancePayment[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情 */
function handleDetail(row: ErpFinancePaymentApi.FinancePayment) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpFinancePaymentApi.FinancePayment) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_FINANCE_PAYMENT,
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
          return await getFinancePaymentPage({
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
  } as VxeTableGridOptions<ErpFinancePaymentApi.FinancePayment>,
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
        :title="$t('erp.payment.docTitle')"
        url="https://doc.iocoder.cn/sale/finance-payment-receipt/"
      />
    </template>

    <FormModal @success="handleRefresh" />
    <DetailInfoModal />

    <PrintTemplateSelect ref="printRef" />
    <Grid :table-title="$t('erp.payment.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('erp.payment.payment')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:finance-payment:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:finance-payment:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('erp.payment.action.batchDelete'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:finance-payment:delete'],
              popConfirm: {
                title: $t('ui.actionMessage.deleteCascadeConfirm'),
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
              auth: ['erp:finance-payment:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:finance-payment:update'],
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
              auth: ['erp:finance-payment:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:finance-payment:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:finance-payment:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:finance-payment:update-status'],
              popConfirm: {
                title: $t('erp.payment.message.confirmAntiAudit', [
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
              auth: ['erp:finance-payment:delete'],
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
