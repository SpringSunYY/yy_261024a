<script lang="ts" setup>
import {Divider, type TableColumnsType} from 'ant-design-vue';

/**
 * 财务收款单 - 详情
 *
 * <p>只读展示收款单的基本信息与收款明细。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入收款单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入收款单编号，弹窗内渲染
 */
import type { ErpFinanceReceiptApi } from '#/api/erp/finance/receipt';

import { computed, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Spin, Table } from 'ant-design-vue';

import { getFinanceReceipt } from '#/api/erp/finance/receipt';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import { useFinanceReceivableDetailInfoColumns } from '#/views/erp/finance/receivable/modules/detail-data';

import { useDetailBaseSchema } from './detail-data';

const props = defineProps<{
  /** 收款单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 收款单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
 * 注意：弹窗数据（modalApi.getData）不是响应式的，
 * 因此不能在 computed 中读取，必须在弹窗打开时主动写入 ref。
 */
const bizId = ref(0);

const [DetailModal, modalApi] = useVbenModal({
  onOpened: () => {
    bizId.value = Number(modalApi.getData<{ id?: number | string }>()?.id ?? 0);
  },
});

const loading = ref(false);
const data = ref<ErpFinanceReceiptApi.FinanceReceipt>(
  {} as ErpFinanceReceiptApi.FinanceReceipt,
);

/** 绑定的应收单 */
const receivables = computed<ErpFinanceReceiptApi.FinanceReceiptReceivable[]>(
  () => data.value?.receivables ?? [],
);

/** 加载收款单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpFinanceReceiptApi.FinanceReceipt;
    return;
  }
  loading.value = true;
  try {
    data.value = await getFinanceReceipt(bizId.value);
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
    title: $t('erp.receipt.receipt'),
    bordered: false,
    column: 3,
  },
  schema: useDetailBaseSchema(),
});

/** 应收单表格的列 */
const itemColumns: TableColumnsType = useFinanceReceivableDetailInfoColumns();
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
        <Divider />
        <template v-if="receivables.length > 0">
          <div class="mb-2 mt-4 font-medium">
            {{ $t('erp.receipt.field.receivables') }}
          </div>
          <Table
            :columns="itemColumns"
            :data-source="receivables"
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
