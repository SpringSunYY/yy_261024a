<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpPurchaseReturnApi } from '#/api/erp/purchase/return';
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
  cancelPurchaseReturnAudit,
  deletePurchaseReturn,
  exportPurchaseReturn,
  getPurchaseReturnPage,
  submitPurchaseReturnAudit,
} from '#/api/erp/purchase/return';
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

defineOptions({ name: 'ErpPurchaseReturn' });

/** ERP 采购退货列表 */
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

/** 绑定应付单弹窗 */
const payableBindRef = ref();

/** 绑定应付单 */
function handleBindPayable(row: ErpPurchaseReturnApi.PurchaseReturn) {
  payableBindRef.value?.open({
    bizId: row.id!,
    supplierId: row.supplierId,
  });
}

/** 快捷新增应付单弹窗 */
const [PayableFormModal, payableFormModalApi] = useVbenModelDrawer({
  connectedComponent: PayableForm,
  destroyOnClose: true,
});

/**
 * 快捷新增应付单：带入业务信息、供应商与金额
 *
 * 应付总额 = 入库单总额；已付金额 = 入库单已支付金额；
 * 本次付款 = 应付总额 - 已付金额，由表单自动计算。
 */
function handleQuickCreatePayable(row: ErpPurchaseReturnApi.PurchaseReturn) {
  // 注意：这里只传业务编号与类型，金额由弹窗回查后端详情获取最新值，
  // 避免列表页的旧数据被写进应付单（脏数据）
  payableFormModalApi
    .setData({
      bizType: ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3,
      bizId: row.id,
      type: ErpFinanceType.TYPE_4,
    })
    .open();
}

/** 刷新表格 */
function handleRefresh() {
  gridApi.query();
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: ErpPurchaseReturnApi.PurchaseReturn[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 新增采购退货 */
function handleCreate() {
  formModalDrawerApi.setData({ type: 'create' }).open();
}

/** 编辑采购退货 */
function handleEdit(row: ErpPurchaseReturnApi.PurchaseReturn) {
  formModalDrawerApi.setData({ type: 'edit', id: row.id }).open();
}

/** 查看详情 */
function handleDetail(row: ErpPurchaseReturnApi.PurchaseReturn) {
  detailInfoModalApi.setData({ id: row.id }).open();
}

/** 删除采购退货 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deletePurchaseReturn(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批 */
async function handleSubmit(row: ErpPurchaseReturnApi.PurchaseReturn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitPurchaseReturnAudit(row.id!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpPurchaseReturnApi.PurchaseReturn) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：回到「未提交」状态
    await cancelPurchaseReturnAudit(row.id!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpPurchaseReturnApi.PurchaseReturn) {
  setPendingExtraTitle(row.no ?? row.processInstanceId);
  push({
    name: 'BpmProcessInstanceDetail',
    query: { id: row.processInstanceId },
  });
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
    const data = await exportPurchaseReturn(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.purchaseReturn.purchaseReturn')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 只传业务编号，由打印页按模板配置的 sourceTarget / sourceConfig 取数。
 */
function handlePrint(row: ErpPurchaseReturnApi.PurchaseReturn) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_PURCHASE_RETURN,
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
          return await getPurchaseReturnPage({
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
  } as VxeTableGridOptions<ErpPurchaseReturnApi.PurchaseReturn>,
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
        :title="$t('erp.purchaseReturn.docTitle')"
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
    <Grid :table-title="$t('erp.purchaseReturn.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [
                $t('erp.purchaseReturn.purchaseReturn'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:purchase-return:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:purchase-return:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('ui.actionTitle.deleteBatch'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:purchase-return:delete'],
              popConfirm: {
                title: $t('erp.purchaseReturn.message.deleteSelectedData'),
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
              auth: ['erp:purchase-return:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:purchase-return:update'],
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
              auth: ['erp:purchase-return:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:purchase-return:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:purchase-return:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:purchase-return:update-status'],
              popConfirm: {
                title: $t('erp.purchaseRenturn.message.confirmAntiAudit', [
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
              auth: ['erp:purchase-return:delete'],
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
