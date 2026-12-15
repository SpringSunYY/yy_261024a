<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpPurchaseInApi } from '#/api/erp/purchase/in';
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
  cancelPurchaseInAudit,
  deletePurchaseIn,
  exportPurchaseIn,
  getPurchaseInPage,
  submitPurchaseInAudit,
} from '#/api/erp/purchase/in';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM } from '#/utils';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import {
  ErpFinancePaymentBizType,
  ErpFinanceType,
} from '#/utils/constants/erp';
import PayableForm from '#/views/erp/finance/payable/modules/form.vue';
import PayableBind from '#/views/erp/finance/payable/modules/payable-bind.vue';

import { useGridColumns, useGridFormSchema } from './data';
import DetailInfo from './modules/detail-info.vue';
import Form from './modules/form.vue';

defineOptions({ name: 'ErpPurchaseIn' });

/** ERP 采购入库列表 */
const { push } = useRouter();

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: Form,
  destroyOnClose: true,
});

/** 快捷新增应付单弹窗 */
const [PayableFormModal, payableFormModalApi] = useVbenModelDrawer({
  connectedComponent: PayableForm,
  destroyOnClose: true,
});

/** 只读详情弹窗 */
const [DetailInfoModal, detailInfoModalApi] = useVbenModal({
  connectedComponent: DetailInfo,
  destroyOnClose: true,
  externalCloseConfirm: false,
});

/** 绑定应付单弹窗 */
const payableBindRef = ref();

/**
 * 快捷新增应付单：带入业务信息、供应商与金额
 *
 * 应付总额 = 入库单总额；已付金额 = 入库单已支付金额；
 * 本次付款 = 应付总额 - 已付金额，由表单自动计算。
 */
function handleQuickCreatePayable(row: ErpPurchaseInApi.PurchaseIn) {
  // 注意：这里只传业务编号与类型，金额由弹窗回查后端详情获取最新值，
  // 避免列表页的旧数据被写进应付单（脏数据）
  payableFormModalApi
    .setData({
      bizType: ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2,
      bizId: row.id,
      type: ErpFinanceType.TYPE_3,
    })
    .open();
}

/** 绑定应付单 */
function handleBindPayable(row: ErpPurchaseInApi.PurchaseIn) {
  payableBindRef.value?.open({
    bizId: row.id!,
    supplierId: row.supplierId,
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
    const data = await exportPurchaseIn(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.purchaseIn.purchaseIn')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 新增采购入库 */
function handleCreate() {
  formModalDrawerApi.setData({ type: 'create' }).open();
}

/** 编辑采购入库 */
function handleEdit(row: ErpPurchaseInApi.PurchaseIn) {
  formModalDrawerApi.setData({ type: 'edit', id: row.id }).open();
}

/** 删除采购入库 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deletePurchaseIn(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpPurchaseInApi.PurchaseIn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitPurchaseInAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpPurchaseInApi.PurchaseIn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelPurchaseInAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpPurchaseInApi.PurchaseIn) {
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
  records: ErpPurchaseInApi.PurchaseIn[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情 */
function handleDetail(row: ErpPurchaseInApi.PurchaseIn) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpPurchaseInApi.PurchaseIn) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_PURCHASE_IN,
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
          return await getPurchaseInPage({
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
  } as VxeTableGridOptions<ErpPurchaseInApi.PurchaseIn>,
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
        :title="$t('erp.purchaseIn.docTitle')"
        url="https://doc.iocoder.cn/erp/purchase/"
      />
    </template>

    <FormModalDrawer @success="handleRefresh" />
    <DetailInfoModal />
    <PayableFormModal @success="handleRefresh" />
    <PayableBind
      ref="payableBindRef"
      :biz-type="ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2"
      @success="handleRefresh"
    />

    <PrintTemplateSelect ref="printRef" />
    <Grid :table-title="$t('erp.purchaseIn.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [
                $t('erp.purchaseIn.purchaseIn'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:purchase-in:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:purchase-in:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('ui.actionTitle.deleteBatch'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:purchase-in:delete'],
              popConfirm: {
                title: $t('erp.purchaseIn.message.deleteSelectedData'),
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
              auth: ['erp:purchase-in:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:purchase-in:update'],
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
              onClick: handleEdit.bind(null, row),
            },
          ]"
          :drop-down-actions="[
            {
              label: $t('erp.financePayable.message.quickCreatePayable'),
              type: 'link',
              auth: ['erp:finance-payable:create'],
              onClick: handleQuickCreatePayable.bind(null, row),
              ifShow: row.status === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('erp.financePayable.message.bindPayable'),
              type: 'link',
              auth: ['erp:finance-payable:update'],
              onClick: handleBindPayable.bind(null, row),
              ifShow: row.status === CommonAuditStatusEnum.APPROVE,
            },
            {
              label: $t('crm.contract.action.submit'),
              type: 'link',
              auth: ['erp:purchase-in:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:purchase-in:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:purchase-in:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:purchase-in:update-status'],
              popConfirm: {
                title: $t('erp.purchaseIn.message.confirmAntiAudit', [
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
              auth: ['erp:purchase-in:delete'],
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
