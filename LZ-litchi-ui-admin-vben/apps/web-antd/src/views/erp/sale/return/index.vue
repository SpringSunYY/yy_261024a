<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpSaleReturnApi } from '#/api/erp/sale/return';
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
  cancelSaleReturnAudit,
  deleteSaleReturn,
  exportSaleReturn,
  getSaleReturnPage,
  submitSaleReturnAudit,
} from '#/api/erp/sale/return';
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

defineOptions({ name: 'ErpSaleReturn' });

/** ERP 销售退货列表 */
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

/** 绑定应收单弹窗 */
const receivableBindRef = ref();

/**
 * 快捷新增应收单：带入业务信息、客户与金额
 *
 * 应收总额 = 退货单总额（负数）；已收金额 = 退货单已退款金额（负数）；
 * 本次收款 = 应收总额 - 已收金额。
 */
function handleQuickCreateReceivable(row: ErpSaleReturnApi.SaleReturn) {
  // 注意：这里只传业务编号与类型，金额由弹窗回查后端详情获取最新值，
  // 避免列表页的旧数据被写进应收单（脏数据）
  receivableFormModalApi
    .setData({
      bizType: ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3,
      bizId: row.id,
      type: ErpFinanceType.TYPE_4,
    })
    .open();
}

/** 绑定应收单 */
function handleBindReceivable(row: ErpSaleReturnApi.SaleReturn) {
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
    const data = await exportSaleReturn(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.saleReturn.saleReturn')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 新增销售退货 */
function handleCreate() {
  formModalDrawerApi.setData({ type: 'create' }).open();
}

/** 编辑销售退货 */
function handleEdit(row: ErpSaleReturnApi.SaleReturn) {
  formModalDrawerApi.setData({ type: 'edit', id: row.id }).open();
}

/** 删除销售退货 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deleteSaleReturn(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpSaleReturnApi.SaleReturn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitSaleReturnAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpSaleReturnApi.SaleReturn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelSaleReturnAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpSaleReturnApi.SaleReturn) {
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
  records: ErpSaleReturnApi.SaleReturn[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情 */
function handleDetail(row: ErpSaleReturnApi.SaleReturn) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpSaleReturnApi.SaleReturn) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_SALE_RETURN,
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
          return await getSaleReturnPage({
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
  } as VxeTableGridOptions<ErpSaleReturnApi.SaleReturn>,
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
        :title="$t('erp.saleReturn.docTitle')"
        url="https://doc.iocoder.cn/erp/sale/"
      />
    </template>

    <FormModalDrawer @success="handleRefresh" />
    <DetailInfoModal />
    <ReceivableFormModal @success="handleRefresh" />
    <ReceivableBind
      ref="receivableBindRef"
      :biz-type="ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3"
      @success="handleRefresh"
    />
    <PrintTemplateSelect ref="printRef" />
    <Grid :table-title="$t('erp.saleReturn.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [
                $t('erp.saleReturn.saleReturn'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:sale-return:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:sale-return:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('erp.saleReturn.action.batchDelete'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:sale-return:delete'],
              popConfirm: {
                title: $t('erp.saleReturn.message.deleteSelectedData'),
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
              auth: ['erp:sale-return:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:sale-return:update'],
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
              auth: ['erp:sale-return:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:sale-return:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:sale-return:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:sale-return:update-status'],
              popConfirm: {
                title: $t('erp.saleReturn.message.confirmAntiAudit', [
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
              auth: ['erp:sale-return:delete'],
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
