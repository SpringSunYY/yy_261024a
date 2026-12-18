<script lang="ts" setup>
import {Divider, type TableColumnsType} from 'ant-design-vue';

/**
 * 采购入库单 - 详情
 *
 * <p>只读展示采购入库单的基本信息与入库产品清单。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入入库单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入入库单编号，弹窗内渲染
 */
import type { ErpPurchaseInApi } from '#/api/erp/purchase/in';

import { computed, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Spin, Table } from 'ant-design-vue';

import { getPurchaseInDetailInfo } from '#/api/erp/purchase/in';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import { useFinancePayableDetailInfoColumns as useDetailPayableColumns } from '#/views/erp/finance/payable/modules/detail-data';

import { useDetailBaseSchema, useDetailItemColumns } from './detail-data';

const props = defineProps<{
  /** 入库单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 入库单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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
const detail = ref<ErpPurchaseInApi.PurchaseInDetailInfo>({});

/** 入库单主体 */
const data = computed<ErpPurchaseInApi.PurchaseIn>(
  () => detail.value?.in ?? ({} as ErpPurchaseInApi.PurchaseIn),
);

/** 明细项 */
const items = computed<ErpPurchaseInApi.PurchaseInItem[]>(
  () => data.value?.items ?? [],
);

/** 关联的应付单 */
const payableList = computed(() => detail.value?.payableList ?? []);

/** 加载入库单详情 */
async function loadData() {
  if (!bizId.value) {
    detail.value = {};
    return;
  }
  loading.value = true;
  try {
    detail.value = await getPurchaseInDetailInfo(bizId.value);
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
    title: $t('erp.purchaseIn.purchaseIn'),
    bordered: false,
    column: 3,
  },
  schema: useDetailBaseSchema(),
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = useDetailItemColumns();

/** 应付单表格的列 */
const payableColumns: TableColumnsType = useDetailPayableColumns();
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
        <div class="mb-2 mt-4 font-medium">
          {{ $t('erp.purchaseIn.field.items') }}
        </div>
        <Table
          :columns="itemColumns"
          :data-source="items"
          :pagination="false"
          bordered
          size="small"
          row-key="id"
        />

        <template v-if="payableList.length > 0">
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.financePayable.financePayable') }}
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
      </div>
    </Spin>
  </component>
</template>
