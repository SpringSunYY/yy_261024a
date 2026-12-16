<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { OwnerRecordApi } from '#/api/crm/ownerRecord';

import { watch } from 'vue';

import { TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import { getOwnerRecordPage } from '#/api/crm/ownerRecord';

import { useDetailGridColumns } from '../data';

/** 负责人流转记录列表（详情页 Tab 共用） */
defineOptions({ name: 'OwnerRecordDetailsList' });

const props = defineProps<{
  bizId: number;
  /** 流转记录业务类型，见 CrmOwnerRecordBizType（1客户 2联系人 3合同 4商机 5线索） */
  bizType: number;
}>();

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions: {
    columns: useDetailGridColumns(),
    height: '500px',
    proxyConfig: {
      ajax: {
        query: async ({ page }) => {
          return await getOwnerRecordPage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            bizType: props.bizType,
            bizId: props.bizId,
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
  } as VxeTableGridOptions<OwnerRecordApi.OwnerRecord>,
});

watch(
  () => props.bizId,
  () => {
    gridApi.query();
  },
);

defineExpose({ onRefresh });
</script>

<template>
  <div>
    <Grid>
      <template #toolbar-tools>
        <TableAction :actions="[]" />
      </template>
    </Grid>
  </div>
</template>
