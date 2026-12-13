<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SaleOrderItemsApi } from '#/api/erp/sale/oderItems';
import type { PrintTemplateSelectExpose } from '#/components/print/print';

import { ref } from 'vue';

import { Page, useVbenModal } from '@vben/common-ui';
import { downloadFileFromBlobPart, getCurrentTime } from '@vben/utils';

import { message } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  exportSaleOrderItems,
  getSaleOrderItemsPage,
} from '#/api/erp/sale/oderItems';
import { PrintTemplateSelect } from '#/components/print/print';
import { $t } from '#/locales';
import { InfraPrintTemplateCode, MODULE_TYPE_ENUM, pickSort } from '#/utils';

import { useGridColumns, useGridFormSchema } from './data';
import DetailInfo from './modules/detail-info.vue';

/** 只读详情弹窗 */
const [DetailModal, detailModalApi] = useVbenModal({
  connectedComponent: DetailInfo,
  destroyOnClose: true,
  externalCloseConfirm: false,
});

/** 查看详情 */
function handleDetail(row: SaleOrderItemsApi.SaleOrderItems) {
  detailModalApi.setData({ id: row.id }).open();
}

const checkedIds = ref<number[]>([]);
function handleRowCheckboxChange({
  records,
}: {
  records: SaleOrderItemsApi.SaleOrderItems[];
}) {
  checkedIds.value = records.map((item) => item.id);
}

/** 导出发货通知单 */
const exportLoading = ref(false);
async function handleExport() {
  try {
    exportLoading.value = true;
    message.loading({
      content: $t('ui.actionMessage.exporting'),
      key: 'action_key_msg',
    });
    const data = await exportSaleOrderItems(await gridApi.formApi.getValues());
    downloadFileFromBlobPart({
      fileName: `${$t('erp.saleOrderItems.saleOrderItems')}-${getCurrentTime()}.xls`,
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
function handlePrint(row: SaleOrderItemsApi.SaleOrderItems) {
  printRef.value?.open({
    moduleType: MODULE_TYPE_ENUM.ERP,
    code: InfraPrintTemplateCode.ERP_SALE_ORDER_ITEMS,
    bizId: row.id,
    bizNo: row.orderNo ?? row.id,
  });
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
          return await getSaleOrderItemsPage({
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
  } as VxeTableGridOptions<SaleOrderItemsApi.SaleOrderItems>,
  gridEvents: {
    checkboxAll: handleRowCheckboxChange,
    checkboxChange: handleRowCheckboxChange,
    sortChange: () => gridApi.query(),
  },
});
</script>

<template>
  <Page auto-content-height>
    <DetailModal />

    <PrintTemplateSelect ref="printRef" />
    <Grid :table-title="$t('erp.saleOrderItems.list')">
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.export', [
                $t('erp.saleOrderItems.items'),
              ]),
              type: 'primary',
              icon: ACTION_ICON.DOWNLOAD,
              auth: ['erp:sale-order-items:export'],
              loading: exportLoading,
              onClick: handleExport,
            },
          ]"
        />
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.view'),
              type: 'link',
              icon: ACTION_ICON.VIEW,
              auth: ['erp:sale-order-items:query'],
              onClick: handleDetail.bind(null, row),
            },
            {
              label: $t('common.print'),
              type: 'link',
              icon: ACTION_ICON.PRINT,
              auth: ['erp:sale-order-items:print'],
              onClick: handlePrint.bind(null, row),
            },
          ]"
        />
      </template>
    </Grid>
  </Page>
</template>
