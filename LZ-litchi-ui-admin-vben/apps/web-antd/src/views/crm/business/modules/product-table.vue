<script lang="ts" setup>
/**
 * 产品编辑表格（商机、合同共用）
 *
 * 产品统一使用 ERP 产品（erp_product）：
 * - productId    = ERP 产品编号
 * - productUnitId = ERP 产品单位编号
 * - productPrice = 单价（商机为商机价格 / 合同为产品单价）
 */
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { CrmBusinessApi } from '#/api/crm/business';
import type { ErpProductApi } from '#/api/erp/product/product';

import { nextTick, onMounted, ref, watch } from 'vue';

import { erpPriceMultiply } from '@vben/utils';

import { InputNumber, Select } from 'ant-design-vue';

import { TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import { BizTypeEnum } from '#/api/crm/permission';
import { getProductSimpleList } from '#/api/erp/product/product';
import { $t } from '#/locales';

import { useProductEditTableColumns } from '../data';

const props = defineProps<{
  bizType: BizTypeEnum;
  products?: CrmBusinessApi.BusinessProduct[];
}>();

const emit = defineEmits(['update:products']);

const tableData = ref<any[]>([]);

function handleAdd() {
  gridApi.grid.insertAt(null, -1);
}

function handleDelete(row: any) {
  gridApi.grid.remove(row);
}

/** 处理产品变更：回填 ERP 产品的单价、单位等 */
function handleProductChange(productId: any, row: any) {
  const product = productOptions.value.find((p) => p.id === productId);
  if (!product) {
    return;
  }
  // 统一使用 ERP 产品的单位
  // 注意：商机用 productUnit，合同用 productUnitId，两个都赋值
  row.productUnit = product.unitId;
  row.productUnitId = product.unitId;
  row.productUnitName = product.unitName;
  row.productNo = product.barCode;
  row.productName = product.name;
  // 产品单价取 ERP 产品的销售价
  row.productPrice = product.salePrice ?? 0;
  row.sellingPrice = product.salePrice ?? 0;
  row.count = row.count || 1;
  row.totalPrice = 0;
  handleUpdateValue(row);
}

function handlePriceChange(row: any) {
  row.totalPrice = erpPriceMultiply(row.sellingPrice, row.count) ?? 0;
  handleUpdateValue(row);
}

function handleUpdateValue(row: any) {
  const index = tableData.value.findIndex((item) => item.id === row.id);
  if (props.bizType === BizTypeEnum.CRM_BUSINESS) {
    row.businessPrice = row.sellingPrice;
  } else if (props.bizType === BizTypeEnum.CRM_CONTRACT) {
    row.contractPrice = row.sellingPrice;
  }
  if (index === -1) {
    row.id = tableData.value.length + 1;
    tableData.value.push(row);
  } else {
    tableData.value[index] = row;
  }
  emit('update:products', tableData.value);
}

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions: {
    editConfig: {
      trigger: 'click',
      mode: 'cell',
    },
    columns: useProductEditTableColumns(),
    data: tableData.value,
    border: true,
    showOverflow: true,
    autoResize: true,
    keepSource: true,
    rowConfig: {
      keyField: 'id',
    },
    pagerConfig: {
      enabled: false,
    },
    toolbarConfig: {
      enabled: false,
    },
  } as VxeTableGridOptions<CrmBusinessApi.BusinessProduct>,
});

/** 监听外部传入的列数据 */
watch(
  () => props.products,
  async (products) => {
    if (!products) {
      return;
    }
    await nextTick();
    tableData.value = products;
    if (props.bizType === BizTypeEnum.CRM_BUSINESS) {
      // 商机：编辑列绑定商机价格
      tableData.value.forEach((item) => {
        item.sellingPrice = item.businessPrice;
      });
    } else if (props.bizType === BizTypeEnum.CRM_CONTRACT) {
      // 合同：编辑列绑定产品单价
      tableData.value.forEach((item) => {
        item.sellingPrice = item.productPrice;
        // 合同的单位字段为 productUnitId，这里同步一份 productUnit
        item.productUnit = item.productUnitId;
      });
    }
    gridApi.grid?.loadData(tableData.value);
  },
  {
    immediate: true,
  },
);

/** 初始化 */
const productOptions = ref<ErpProductApi.Product[]>([]);
onMounted(async () => {
  productOptions.value = await getProductSimpleList();
});
</script>

<template>
  <Grid class="w-full">
    <template #productId="{ row }">
      <Select
        v-model:value="row.productId"
        :options="productOptions"
        :field-names="{ label: 'name', value: 'id' }"
        style="width: 100%"
        @change="handleProductChange($event, row)"
      />
    </template>
    <template #sellingPrice="{ row }">
      <InputNumber
        v-model:value="row.sellingPrice"
        :min="0.001"
        :precision="2"
        @change="handlePriceChange(row)"
      />
    </template>
    <template #count="{ row }">
      <InputNumber
        v-model:value="row.count"
        :min="0.001"
        :precision="3"
        @change="handlePriceChange(row)"
      />
    </template>
    <template #bottom>
      <TableAction
        class="mt-4 flex justify-center"
        :actions="[
          {
            label: $t('crm.product.action.addProduct'),
            type: 'default',
            onClick: handleAdd,
          },
        ]"
      />
    </template>
    <template #actions="{ row }">
      <TableAction
        :actions="[
          {
            label: $t('common.delete'),
            type: 'link',
            danger: true,
            popConfirm: {
              title: $t('ui.actionMessage.deleteConfirm', [row.productName]),
              confirm: handleDelete.bind(null, row),
            },
          },
        ]"
      />
    </template>
  </Grid>
</template>
