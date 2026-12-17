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

import { useContractSaleOrderColumns } from '#/views/erp/sale/order/modules/detail-data';

const props = defineProps<{
  /** CRM 合同编号 */
  crmContractId: number;
}>();

const [Grid] = useVbenVxeGrid({
  gridOptions: {
    columns: useContractSaleOrderColumns(),
    height: 'auto',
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
