<script lang="ts" setup>
/**
 * 应付单 - 详情
 *
 * <p>只读展示应付单的基本信息。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入应付单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入应付单编号，弹窗内渲染
 */
import type { TableColumnsType } from 'ant-design-vue';

import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { computed, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Spin, Table } from 'ant-design-vue';

import { getFinancePayableDetailInfo } from '#/api/erp/finance/payable';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import {
  usePurchaseOrderDetailInfoSummaryItemColumns as useDetailOrderItemColumns,
  usePurchaseOrderDetailInfoSummarySchema as useDetailOrderSchema,
} from '#/views/erp/purchase/order/modules/detail-data';

import { useDetailBaseSchema } from './detail-data';

const props = defineProps<{
  /** 应付单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/** 应付单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。 */
const bizId = ref(0);

const [DetailModal, modalApi] = useVbenModal({
  onOpened: () => {
    bizId.value = Number(modalApi.getData<{ id?: number | string }>()?.id ?? 0);
  },
});

const loading = ref(false);
const detail = ref<FinancePayableApi.FinancePayableDetailInfo>({});

/** 应付单主体 */
const data = computed<FinancePayableApi.FinancePayable>(
  () => detail.value?.payable ?? ({} as FinancePayableApi.FinancePayable),
);

/** 对应的采购订单 */
const order = computed(() => detail.value?.order ?? {});
/** 采购订单明细 */
const orderItems = computed(() => order.value?.items ?? []);

/** 加载应付单详情 */
async function loadData() {
  if (!bizId.value) {
    detail.value = {};
    return;
  }
  loading.value = true;
  try {
    detail.value = await getFinancePayableDetailInfo(bizId.value);
  } finally {
    loading.value = false;
  }
}

// 内联模式：监听属性传入的编号
watch(
  () => props.id,
  (val) => {
    if (isInline.value) {
      bizId.value = Number(val ?? 0);
    }
  },
  { immediate: true },
);

watch(bizId, loadData, { immediate: true });

/** 基本信息 */
const [BaseDescription] = useDescription({
  componentProps: {
    title: $t('erp.financePayable.financePayable'),
    bordered: false,
    column: 4,
  },
  schema: useDetailBaseSchema(),
});

/** 对应采购订单信息（无论订单是否审批通过都展示） */
const [OrderDescription] = useDescription({
  componentProps: {
    title: $t('erp.purchaseOrder.purchaseOrder'),
    bordered: false,
    column: 4,
  },
  schema: useDetailOrderSchema(),
});

/** 采购订单明细表格的列 */
const orderItemColumns: TableColumnsType = useDetailOrderItemColumns();
</script>

<template>
  <!-- 内联模式（BPM 业务表单）用 div，弹窗模式（列表页查看详情）用 DetailModal -->
  <component
    :is="isInline ? 'div' : DetailModal"
    v-bind="
      isInline
        ? {}
        : {
            class: 'w-3/4',
            showConfirmButton: false,
            showCancelButton: false,
          }
    "
  >
    <Spin :spinning="loading">
      <div class="px-6 py-4">
        <BaseDescription :data="data" />
        <template v-if="order?.id">
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.purchaseOrder.purchaseOrder') }}
          </div>
          <OrderDescription :data="order" />
          <div class="mb-2 mt-4 font-medium">
            {{ $t('erp.purchaseOrder.field.items') }}
          </div>
          <Table
            :columns="orderItemColumns"
            :data-source="orderItems"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
      </div>
    </Spin>
  </component>
</template>
