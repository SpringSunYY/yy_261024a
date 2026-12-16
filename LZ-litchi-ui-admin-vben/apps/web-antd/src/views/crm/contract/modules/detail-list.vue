<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmContractApi } from '#/api/crm/contract';

import { ref } from 'vue';
import { useRouter } from 'vue-router';

import { useVbenModelDrawer } from '@vben/common-ui';

import { Button } from 'ant-design-vue';

import { ACTION_ICON, TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  getContractPageByBusiness,
  getContractPageByCustomer,
} from '#/api/crm/contract';
import { BizTypeEnum } from '#/api/crm/permission';
import { $t } from '#/locales';
import { setPendingExtraTitle } from '#/router/state';
import ContractSaleOrderForm from '#/views/erp/sale/order/modules/contract-sale-order-form.vue';

import { useDetailListColumns } from './detail-info';

const props = defineProps<{
  bizId: number; // 业务编号
  bizType: number; // 业务类型
  businessId?: number; // 特殊：商机编号；在【商机】详情中，默认新建合同关联该商机
  customerId?: number; // 特殊：客户编号；在【客户/商机】详情中，默认新建合同关联该客户
  ownerUserId?: number; // 特殊：负责人编号；在【客户/商机】详情中，默认新建合同的负责人
}>();

const { push } = useRouter();

const [FormModalDrawer, formModalDrawerApi] = useVbenModelDrawer({
  connectedComponent: ContractSaleOrderForm,
  destroyOnClose: true,
});

const checkedRows = ref<CrmContractApi.Contract[]>([]);
function setCheckedRows({ records }: { records: CrmContractApi.Contract[] }) {
  checkedRows.value = records;
}

/** 刷新表格 */
function onRefresh() {
  gridApi.query();
}

/** 创建合同：与合同列表页一致使用合同+销售订单一体化表单，并预绑定客户、负责人、商机 */
function handleCreate() {
  formModalDrawerApi
    .setData({
      entry: 'crm',
      type: 'create',
      customerId: props.customerId,
      ownerUserId: props.ownerUserId,
      businessId: props.businessId,
    })
    .open();
}

/** 查看合同详情 */
function handleDetail(row: CrmContractApi.Contract) {
  setPendingExtraTitle(row.name || row.id);
  push({ name: 'CrmContractDetail', params: { id: row.id } });
}

const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions: {
    columns: useDetailListColumns(),
    height: 550,
    keepSource: true,
    proxyConfig: {
      ajax: {
        query: async ({ page }, formValues) => {
          if (props.bizType === BizTypeEnum.CRM_CUSTOMER) {
            return await getContractPageByCustomer({
              pageNo: page.currentPage,
              pageSize: page.pageSize,
              customerId: props.bizId,
              ...formValues,
            });
          } else if (props.bizType === BizTypeEnum.CRM_BUSINESS) {
            return await getContractPageByBusiness({
              pageNo: page.currentPage,
              pageSize: page.pageSize,
              businessId: props.bizId,
              ...formValues,
            });
          } else {
            return [];
          }
        },
      },
    },
    rowConfig: {
      keyField: 'id',
    },
    toolbarConfig: {
      refresh: { code: 'query' },
      search: true,
    },
  } as VxeTableGridOptions<CrmContractApi.Contract>,
  gridEvents: {
    checkboxAll: setCheckedRows,
    checkboxChange: setCheckedRows,
  },
});
</script>

<template>
  <div>
    <FormModalDrawer entry="crm" @success="onRefresh" />
    <Grid>
      <template #toolbar-tools>
        <TableAction
          :actions="[
            {
              label: $t('ui.actionTitle.create', [$t('crm.contract.contract')]),
              type: 'primary',
              icon: ACTION_ICON.ADD,
              auth: ['crm:contract:create'],
              onClick: handleCreate,
            },
          ]"
        />
      </template>
      <template #name="{ row }">
        <Button type="link" @click="handleDetail(row)">
          {{ row.name }}
        </Button>
      </template>
    </Grid>
  </div>
</template>
