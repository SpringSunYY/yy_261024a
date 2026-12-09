<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

/**
 * 销售出库单 - 详情
 *
 * <p>只读展示销售出库单的基本信息与出库产品清单。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入出库单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入出库单编号，弹窗内渲染
 */
import type { ErpSaleOutApi } from '#/api/erp/sale/out';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { formatDateTime, formateToYuan } from '@vben/utils';

import { Spin, Table } from 'ant-design-vue';

import { getSaleOut } from '#/api/erp/sale/out';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

const props = defineProps<{
  /** 出库单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 出库单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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
const data = ref<ErpSaleOutApi.SaleOut>({} as ErpSaleOutApi.SaleOut);

/** 明细项 */
const items = computed<ErpSaleOutApi.SaleOutItem[]>(
  () => data.value?.items ?? [],
);

/** 加载出库单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpSaleOutApi.SaleOut;
    return;
  }
  loading.value = true;
  try {
    data.value = await getSaleOut(bizId.value);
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
    title: $t('erp.saleOut.saleOut'),
    bordered: false,
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.saleOut.field.no') },
    {
      field: 'outTime',
      label: $t('erp.saleOut.field.outTime'),
      content: (row) => formatDateTime(row?.outTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleOut.field.customerIdName') },
    {
      field: 'totalCount',
      label: $t('erp.saleOut.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.saleOut.field.productAmount'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t),
    },
    {
      field: 'totalTaxPrice',
      label: $t('erp.saleOut.field.taxPrice'),
      content: (row) => formateToYuan(row?.totalTaxPrice, $t),
    },
    {
      field: 'discountPercent',
      label: $t('erp.saleOut.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.saleOut.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t),
    },
    {
      field: 'otherPrice',
      label: $t('erp.saleOut.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t),
    },
    {
      field: 'totalPrice',
      label: $t('erp.saleOut.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t),
    },
    {
      field: 'receiptPrice',
      label: $t('erp.saleOut.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t),
    },
    {
      field: 'unReceiptPrice',
      label: $t('erp.saleOut.field.unReceiptPrice'),
      content: (row) => formateToYuan(row?.unReceiptPrice, $t),
    },
    {
      field: 'status',
      label: $t('erp.saleOut.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.saleOut.field.remark'),
      span: 1,
    },
  ],
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.saleOut.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
  },
  {
    title: $t('erp.saleOut.field.productIdName'),
    dataIndex: 'productName',
    key: 'productName',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.barCode'),
    dataIndex: 'productBarCode',
    key: 'productBarCode',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.unitName'),
    dataIndex: 'productUnitName',
    key: 'productUnitName',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.stock'),
    dataIndex: 'stockCount',
    key: 'stockCount',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.count'),
    dataIndex: 'count',
    key: 'count',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.productPrice'),
    dataIndex: 'productPrice',
    key: 'productPrice',
    align: 'center',
    customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
  },
  {
    title: $t('erp.saleOut.field.taxPercent'),
    dataIndex: 'taxPercent',
    key: 'taxPercent',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.taxPrice'),
    dataIndex: 'taxPrice',
    key: 'taxPrice',
    align: 'center',
  },
  {
    title: $t('erp.saleOut.field.productAmount'),
    dataIndex: 'totalPrice',
    align: 'center',
    key: 'totalPrice',
  },
  {
    title: $t('erp.saleOut.field.remark'),
    align: 'center',
    dataIndex: 'remark',
    key: 'remark',
  },
];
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
        <div class="mb-2 mt-4 font-medium">
          {{ $t('erp.saleOut.field.items') }}
        </div>
        <Table
          :columns="itemColumns"
          :data-source="items"
          :pagination="false"
          bordered
          size="small"
          row-key="id"
        />
      </div>
    </Spin>
  </component>
</template>
