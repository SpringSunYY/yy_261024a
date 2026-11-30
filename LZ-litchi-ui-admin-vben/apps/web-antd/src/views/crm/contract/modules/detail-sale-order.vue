<script lang="ts" setup>
/**
 * 合同详情 - ERP 销售订单列表
 *
 * 合同与销售订单为「同时创建、同时修改」的一体化数据，
 * 这里展示该合同关联的销售订单（与 ERP 销售订单列表列一致）。
 */
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { ErpSaleOrderApi } from '#/api/erp/sale/order';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getSaleOrderPage } from '#/api/erp/sale/order';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

const props = defineProps<{
  /** CRM 合同编号 */
  crmContractId: number;
}>();

const [Grid] = useVbenVxeGrid({
  gridOptions: {
    columns: [
      {
        field: 'no',
        title: $t('erp.saleOrder.field.no'),
        width: 200,
        fixed: 'left',
      },
      {
        field: 'productNames',
        title: $t('erp.saleOrder.field.productNames'),
        showOverflow: 'tooltip',
        minWidth: 120,
      },
      {
        field: 'customerName',
        title: $t('erp.saleOrder.field.customerIdName'),
        minWidth: 120,
      },
      {
        field: 'orderTime',
        title: $t('erp.saleOrder.field.orderTime'),
        width: 160,
        formatter: 'formatDate',
      },
      {
        field: 'creatorName',
        title: $t('erp.saleOrder.field.creatorName'),
        minWidth: 120,
      },
      {
        field: 'totalCount',
        title: $t('erp.saleOrder.field.totalCount'),
        formatter: 'formatAmount3',
        minWidth: 120,
      },
      {
        field: 'outCount',
        title: $t('erp.saleOrder.field.outCount'),
        formatter: 'formatAmount3',
        minWidth: 120,
      },
      {
        field: 'returnCount',
        title: $t('erp.saleOrder.field.returnCount'),
        formatter: 'formatAmount3',
        minWidth: 120,
      },
      {
        field: 'totalProductPrice',
        title: $t('erp.saleOrder.field.amountTotal'),
        formatter: 'formatAmount2',
        minWidth: 120,
      },
      {
        field: 'totalPrice',
        title: $t('erp.saleOrder.field.taxAmountTotal2'),
        formatter: 'formatAmount2',
        minWidth: 120,
      },
      {
        field: 'depositPrice',
        title: $t('erp.saleOrder.field.depositPrice'),
        formatter: 'formatAmount2',
        minWidth: 120,
      },
      {
        field: 'status',
        title: $t('erp.saleOrder.field.auditStatus'),
        minWidth: 120,
        cellRender: {
          name: 'CellI18nDict',
          // 合同与销售订单一体化，订单的审核状态即合同的审批状态
          props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
        },
      },
    ],
    height: 400,
    pagerConfig: {
      enabled: false,
    },
    proxyConfig: {
      ajax: {
        query: async () => {
          return await getSaleOrderPage({
            pageNo: 1,
            pageSize: 100,
            crmContractId: props.crmContractId,
          });
        },
      },
    },
    toolbarConfig: {
      refresh: { code: 'query' },
    },
    keepSource: true,
    rowConfig: {
      keyField: 'id',
    },
  } as VxeTableGridOptions<ErpSaleOrderApi.SaleOrder>,
});
</script>

<template>
  <div>
    <Grid />
  </div>
</template>
