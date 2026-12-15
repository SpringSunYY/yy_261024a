<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpSaleOutApi } from '#/api/erp/sale/out';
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
  cancelSaleOutAudit,
  deleteSaleOut,
  exportSaleOut,
  getSaleOutPage,
  submitSaleOutAudit,
} from '#/api/erp/sale/out';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM } from '#/utils';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import {
  ErpFinanceReceiptBizType,
  ErpFinanceType,
} from '#/utils/constants/erp';
import ReceivableForm from '#/views/erp/finance/receivable/modules/form.vue';
import ReceivableBind from '#/views/erp/finance/receivable/modules/receivable-bind.vue';

import { useGridColumns, useGridFormSchema } from './data';
import DetailInfo from './modules/detail-info.vue';
import Form from './modules/form.vue';

defineOptions({ name: 'ErpSaleOut' });

/** ERP 销售出库列表*/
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

/** 快捷新增应收单弹窗 */
const [ReceivableFormModal, receivableFormModalApi] = useVbenModelDrawer({
  connectedComponent: ReceivableForm,
  destroyOnClose: true,
});

/** 绑定应收单弹窗*/
const receivableBindRef = ref();

/** 快捷新增应收单：带入业务信息与客户，其余（类型、金额等）用户自行填写 */
function handleQuickCreateReceivable(row: ErpSaleOutApi.SaleOut) {
  // 注意：这里只传业务编号与类型，金额由弹窗回查后端详情获取最新值，
  // 避免列表页的旧数据被写进应收单（脏数据）
  receivableFormModalApi
    .setData({
      bizType: ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2,
      bizId: row.id,
      type: ErpFinanceType.TYPE_3,
    })
    .open();
}

/** 绑定应收单*/
function handleBindReceivable(row: ErpSaleOutApi.SaleOut) {
  receivableBindRef.value?.open({
    bizId: row.id!,
    customerId: row.customerId,
  });
}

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
    const data = await exportSaleOut(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.saleOut.saleOut')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 新增销售出库*/
function handleCreate() {
  formModalDrawerApi.setData({ type: 'create' }).open();
}

/** 编辑销售出库*/
function handleEdit(row: ErpSaleOutApi.SaleOut) {
  formModalDrawerApi.setData({ type: 'edit', id: row.id }).open();
}

/** 删除销售出库*/
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deleteSaleOut(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpSaleOutApi.SaleOut) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitSaleOutAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** fansheng*/
async function handleAntiAudit(row: ErpSaleOutApi.SaleOut) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelSaleOutAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpSaleOutApi.SaleOut) {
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
  records: ErpSaleOutApi.SaleOut[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情 */
function handleDetail(row: ErpSaleOutApi.SaleOut) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpSaleOutApi.SaleOut) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_SALE_OUT,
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
          return await getSaleOutPage({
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
  } as VxeTableGridOptions<ErpSaleOutApi.SaleOut>,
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
        :title="$t('erp.saleOut.docTitle')"
        url="https://doc.iocoder.cn/erp/sale/"
      />
    </template>

    <FormModalDrawer @success="handleRefresh" />
    <DetailInfoModal />
    <ReceivableFormModal @success="handleRefresh" />
    <ReceivableBind
      ref="receivableBindRef"
      :biz-type="ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2"
      @success="handleRefresh"
    />
    <PrintTemplateSelect ref="printRef" />

    <Grid :table-title="$t('erp.saleOut.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('erp.saleOut.saleOut')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:sale-out:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:sale-out:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('erp.saleOut.action.batchDelete'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:sale-out:delete'],
              popConfirm: {
                title: $t('erp.saleOut.message.deleteSelectedData'),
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
              auth: ['erp:sale-out:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:sale-out:update'],
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
              onClick: handleEdit.bind(null, row),
            },
          ]"
          :drop-down-actions="[
            {
              label: $t('erp.financeReceivable.message.quickCreateReceivable'),
              type: 'link',
              auth: ['erp:finance-receivable:create'],
              onClick: handleQuickCreateReceivable.bind(null, row),
              ifShow: row.status === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('erp.financeReceivable.message.bindReceivable'),
              type: 'link',
              auth: ['erp:finance-receivable:update'],
              onClick: handleBindReceivable.bind(null, row),
              ifShow: row.status === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('crm.contract.action.submit'),
              type: 'link',
              auth: ['erp:sale-out:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:sale-out:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:sale-out:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:sale-out:update-status'],
              popConfirm: {
                title: $t('erp.saleOut.message.confirmAntiAudit', [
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
              auth: ['erp:sale-out:delete'],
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
