<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmContractApi } from '#/api/crm/contract';
import type { ErpSaleOrderApi } from '#/api/erp/sale/order';
import type { PrintTemplateSelectExpose } from '#/components/print/print';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { DocAlert, Page, useVbenModelDrawer } from '@vben/common-ui';
import { downloadFileFromBlobPart, getCurrentTime, isEmpty } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  cancelContractAudit,
  getContract,
  submitContract,
} from '#/api/crm/contract';
import { exportSaleOrderItemsBySaleOrder } from '#/api/erp/sale/oderItems';
import {
  deleteSaleOrder,
  exportSaleOrder,
  getSaleOrderDetailInfo,
  getSaleOrderPage,
} from '#/api/erp/sale/order';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM } from '#/utils';
import { CommonAuditStatusEnum } from '#/utils/constants/common';
import { ErpFinanceReceiptBizType } from '#/utils/constants/erp';
import ReceivableBind from '#/views/erp/finance/receivable/modules/receivable-bind.vue';

import { useGridColumns, useGridFormSchema } from './data';
import ContractSaleOrderForm from './modules/contract-sale-order-form.vue';

/** ERP 销售订单列表 */
defineOptions({ name: 'ErpSaleOrder' });

const { push } = useRouter();

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: ContractSaleOrderForm,
  destroyOnClose: true,
});

/** 绑定应收单弹窗 */
const receivableBindRef = ref();

/** 绑定应收单 */
function handleBindReceivable(row: ErpSaleOrderApi.SaleOrder) {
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
    const data = await exportSaleOrder(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.saleOrder.saleOrder')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportLoading.value = false;
  }
}

/** 导出明细（按当前销售订单列表查询条件导出订单项明细） */
const exportItemsLoading = ref(false);
async function handleExportItems() {
  try {
    exportItemsLoading.value = true;
    message.loading({
      content: $t('ui.actionMessage.exporting'),
      key: 'action_key_msg',
    });
    const params: Record<string, any> = await gridApi.formApi.getValues();
    // 列表搜索表单的客户字段为 supplierId，后端销售订单查询参数为 customerId
    if (params.supplierId && !params.customerId) {
      params.customerId = params.supplierId;
    }
    delete params.supplierId;
    const data = await exportSaleOrderItemsBySaleOrder(params);
    downloadFileFromBlobPart({
      fileName: `${$t('erp.saleOrder.saleOrderItems')}-${getCurrentTime()}.xls`,
      source: data,
    });
  } finally {
    exportItemsLoading.value = false;
  }
}

/** 新增销售订单 */
function handleCreate() {
  formModalDrawerApi.setData({ entry: 'erp', type: 'create' }).open();
}

/** 编辑销售订单 */
function handleEdit(row: ErpSaleOrderApi.SaleOrder) {
  formModalDrawerApi.setData({ entry: 'erp', type: 'edit', id: row.id }).open();
}

/** 删除销售订单 */
async function handleDelete(ids: number[]) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.deleting'),
    duration: 0,
  });
  try {
    await deleteSaleOrder(ids);
    message.success($t('ui.actionMessage.deleteSuccess'));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 提交审批（走 CRM 合同的审批流程） */
async function handleSubmit(row: ErpSaleOrderApi.SaleOrder) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.submittingAudit', [row.no]),
    duration: 0,
  });
  try {
    await submitContract(row.crmContractId!);
    message.success($t('ui.actionMessage.submitAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 反审批 */
async function handleAntiAudit(row: ErpSaleOrderApi.SaleOrder) {
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.antiAuditing', [row.no]),
    duration: 0,
  });
  try {
    // 反审批：直接走合同反审批，合同侧会校验销售订单是否已出库/退货
    await cancelContractAudit(row.crmContractId!);
    message.success($t('ui.actionMessage.antiAuditSuccess', [row.no]));
    handleRefresh();
  } finally {
    hideLoading();
  }
}

/** 查看审批详情 */
function handleProcessDetail(row: ErpSaleOrderApi.SaleOrder) {
  setPendingExtraTitle(row.no ?? row.crmContractProcessInstanceId);
  push({
    name: 'BpmProcessInstanceDetail',
    query: { id: row.crmContractProcessInstanceId },
  });
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: ErpSaleOrderApi.SaleOrder[];
}) {
  checkedIds.value = records.map((item) => item.id!);
}

/** 查看详情：路由新开页面 */
function handleDetail(row: ErpSaleOrderApi.SaleOrder) {
  setPendingExtraTitle(row.no ?? row.id);
  push({
    name: 'ErpSaleOrderDetailInfo',
    params: { id: String(row.id) },
  });
}

/** 打印选择器 */
const printRef = ref<PrintTemplateSelectExpose>();

/**
 * 打印
 *
 * 销售订单详情要同时展示订单与合同信息（两个接口），
 * 因此这里先取好数据、合并成一份，再交给打印组件直接使用。
 */
async function handlePrint(row: ErpSaleOrderApi.SaleOrder) {
  if (!row.id) {
    return;
  }
  const hideLoading = message.loading({
    content: $t('infra.printTemplate.message.printDataLoading'),
    duration: 0,
  });
  try {
    const detail = await getSaleOrderDetailInfo(row.id);
    // 合同信息拼进 contract，模板里用 contract.xxx 引用
    let contract: CrmContractApi.Contract | undefined;
    if (detail.order?.crmContractId) {
      contract = await getContract(detail.order.crmContractId);
    }
    printRef.value?.open({
      moduleType: MODULE_TYPE_ENUM.ERP,
      code: InfraPrintTemplateCode.ERP_SALE_ORDER,
      bizId: row.id,
      bizNo: row.no,
      data: { ...detail, contract },
    });
  } finally {
    hideLoading();
  }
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
          return await getSaleOrderPage({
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
  } as VxeTableGridOptions<ErpSaleOrderApi.SaleOrder>,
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
        :title="$t('erp.saleOrder.docTitle')"
        url="https://doc.iocoder.cn/erp/sale/"
      />
    </template>

    <FormModalDrawer entry="erp" @success="handleRefresh" />
    <ReceivableBind
      ref="receivableBindRef"
      :biz-type="ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1"
      @success="handleRefresh"
    />
    <PrintTemplateSelect ref="printRef" />

    <Grid :table-title="$t('erp.saleOrder.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [
                $t('erp.saleOrder.saleOrder'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['erp:sale-order:create'],
              onClick: handleCreate,
            },
            {
              label: $t('ui.actionTitle.export'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:sale-order:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
            {
              label: $t('erp.saleOrder.action.exportItems'),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:sale-order:export'],
              loading: exportItemsLoading,
              onClick: handleExportItems,
            },
            {
              label: $t('erp.saleOrder.action.batchDelete'),
              type: 'primary',
              danger: true,
              disabled: isEmpty(checkedIds),
              icon: ACTION_ICON.DELETE,
              auth: ['erp:sale-order:delete'],
              popConfirm: {
                title: $t('erp.saleOrder.message.deleteSelectedData'),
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
              auth: ['erp:sale-order:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.edit'),
              type: 'link',
              icon: ACTION_ICON.EDIT,
              auth: ['erp:sale-order:update'],
              ifShow: () =>
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
              onClick: handleEdit.bind(null, row),
            },
          ]"
          :drop-down-actions="[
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
              auth: ['erp:sale-order:update-status'],
              onClick: handleSubmit.bind(null, row),
              ifShow:
                row.status === CommonAuditStatusEnum.DRAFT ||
                row.status === CommonAuditStatusEnum.REJECT,
            },
            {
              label: $t('crm.backlog.action.viewApproval'),
              type: 'link',
              auth: ['erp:sale-order:update-status'],
              onClick: handleProcessDetail.bind(null, row),
              ifShow: row.status !== CommonAuditStatusEnum.DRAFT,
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:sale-order:print'],
              onClick: handlePrint.bind(null, row),
            },
            {
              label: $t('crm.contract.action.antiAudit'),
              type: 'link',
              auth: ['erp:sale-order:update-status'],
              popConfirm: {
                title: $t('erp.saleOrder.message.confirmAntiAudit', [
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
              auth: ['erp:sale-order:delete'],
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
