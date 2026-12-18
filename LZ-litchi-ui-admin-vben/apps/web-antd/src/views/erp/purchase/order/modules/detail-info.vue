<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

/**
 * 采购订单 - 详情
 *
 * <p>只读展示采购订单的基本信息与采购产品清单。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入订单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入订单编号，弹窗内渲染
 */
import type { ErpPurchaseOrderApi } from '#/api/erp/purchase/order';

import { computed, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import { Divider, Spin, Table } from 'ant-design-vue';

import { getPurchaseOrderDetailInfo } from '#/api/erp/purchase/order';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import { useFinancePayableDetailInfoColumns as useDetailPayableColumns } from '#/views/erp/finance/payable/modules/detail-data';
import { usePurchaseInDetailInfoColumns as useDetailInColumns } from '#/views/erp/purchase/in/modules/detail-data';
import { usePurchaseReturnDetailInfoColumns as useDetailReturnColumns } from '#/views/erp/purchase/return/modules/detail-data';

import { useDetailBaseSchema, useDetailItemColumns } from './detail-data';

const props = defineProps<{
  /** 订单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

const route = useRoute();

/** 是否为路由页面场景 */
const isRoutePage = computed(() => route.name === 'ErpPurchaseOrderDetailInfo');

/** 订单编号：路由页面取路由参数，BPM 内联取属性 */
const bizId = ref(0);

const loading = ref(false);
const detail = ref<ErpPurchaseOrderApi.PurchaseOrderDetailInfo>({});

/** 订单主体 */
const data = computed<ErpPurchaseOrderApi.PurchaseOrder>(
  () => detail.value?.order ?? ({} as ErpPurchaseOrderApi.PurchaseOrder),
);

/** 明细项 */
const items = computed(() => data.value?.items ?? []);

/** 入库单 / 退货单 / 应付单 */
const inList = computed(() => detail.value?.inList ?? []);
const returnList = computed(() => detail.value?.returnList ?? []);
const payableList = computed(() => detail.value?.payableList ?? []);

/** 加载订单详情 */
async function loadData() {
  if (!bizId.value) {
    detail.value = {};
    return;
  }
  loading.value = true;
  try {
    detail.value = await getPurchaseOrderDetailInfo(bizId.value);
  } finally {
    loading.value = false;
  }
}

// 路由页面监听路由参数，BPM 内联监听属性传入的编号
watch(
  [() => route.params.id, () => props.id],
  () => {
    bizId.value = isRoutePage.value
      ? Number(route.params.id ?? 0)
      : Number(props.id ?? 0);
  },
  { immediate: true },
);

watch(bizId, loadData, { immediate: true });

/** 基本信息 */
const [BaseDescription] = useDescription({
  componentProps: {
    title: $t('erp.purchaseOrder.purchaseOrder'),
    bordered: false,
    column: 3,
  },
  schema: useDetailBaseSchema(),
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = useDetailItemColumns();

/** 入库单表格的列 */
const inColumns: TableColumnsType = useDetailInColumns();

/** 退货单表格的列 */
const returnColumns: TableColumnsType = useDetailReturnColumns();

/** 应付单表格的列 */
const payableColumns: TableColumnsType = useDetailPayableColumns();

/** 入库单对应的应付单（展平） */
const inPayableList = computed(() =>
  inList.value.flatMap((row) => row.payableList ?? []),
);
/** 退货单对应的应付单（展平） */
const returnPayableList = computed(() =>
  returnList.value.flatMap((row) => row.payableList ?? []),
);
</script>

<template>
  <div :class="isRoutePage ? 'p-4' : ''">
    <Spin :spinning="loading">
      <div class="px-6 py-4">
        <BaseDescription :data="data" />
        <Divider />
        <div class="mb-2 mt-4 font-medium">
          {{ $t('erp.purchaseOrder.field.items') }}
        </div>
        <Table
          :columns="itemColumns"
          :data-source="items"
          :pagination="false"
          bordered
          size="small"
          row-key="id"
        />

        <template v-if="inList.length > 0">
          <Divider />
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.purchaseIn.purchaseIn') }}
          </div>
          <Table
            :columns="inColumns"
            :data-source="inList.map((row) => row.in)"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>

        <Divider />
        <template v-if="returnList.length > 0">
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.purchaseReturn.purchaseReturn') }}
          </div>
          <Table
            :columns="returnColumns"
            :data-source="returnList.map((row) => row.purchaseReturn)"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
        <div
          v-if="
            payableList.length > 0 ||
            inPayableList.length > 0 ||
            returnPayableList.length > 0
          "
          class="mb-2 mt-6 font-medium"
        >
          {{ $t('erp.financePayable.financePayable') }}
        </div>
        <template v-if="payableList.length > 0">
          <div class="mb-1 text-sm text-gray-500">
            {{ $t('erp.financePayable.purchaseOrder') }}
          </div>
          <Table
            :columns="payableColumns"
            :data-source="payableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
        <template v-if="inPayableList.length > 0">
          <div class="mb-1 mt-3 text-sm text-gray-500">
            {{ $t('erp.financePayable.purchaseIn') }}
          </div>
          <Table
            :columns="payableColumns"
            :data-source="inPayableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
        <template v-if="returnPayableList.length > 0">
          <div class="mb-1 mt-3 text-sm text-gray-500">
            {{ $t('erp.financePayable.purchaseReturn') }}
          </div>
          <Table
            :columns="payableColumns"
            :data-source="returnPayableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
      </div>
    </Spin>
  </div>
</template>
