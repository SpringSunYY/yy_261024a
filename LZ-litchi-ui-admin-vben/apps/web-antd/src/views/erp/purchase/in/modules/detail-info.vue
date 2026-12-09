<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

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

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { formatDateTime, formateToYuan } from '@vben/utils';

import { Spin, Table } from 'ant-design-vue';

import { getPurchaseIn } from '#/api/erp/purchase/in';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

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
const data = ref<ErpPurchaseInApi.PurchaseIn>(
  {} as ErpPurchaseInApi.PurchaseIn,
);

/** 明细项 */
const items = computed<ErpPurchaseInApi.PurchaseInItem[]>(
  () => data.value?.items ?? [],
);

/** 加载入库单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpPurchaseInApi.PurchaseIn;
    return;
  }
  loading.value = true;
  try {
    data.value = await getPurchaseIn(bizId.value);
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
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.purchaseIn.field.no') },
    {
      field: 'inTime',
      label: $t('erp.purchaseIn.field.inTime'),
      content: (row) => formatDateTime(row?.inTime) as string,
    },
    { field: 'supplierName', label: $t('erp.purchaseIn.field.supplierIdName') },
    {
      field: 'totalCount',
      label: $t('erp.purchaseIn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.purchaseIn.field.productAmount'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t) as string,
    },
    {
      field: 'taxPrice',
      label: $t('erp.purchaseIn.field.taxPrice'),
      content: (row) => formateToYuan(row?.taxPrice, $t) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.purchaseIn.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.purchaseIn.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.purchaseIn.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseIn.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'paymentPrice',
      label: $t('erp.purchaseIn.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t) as string,
    },
    {
      field: 'unPaymentPrice',
      label: $t('erp.purchaseIn.field.unPaymentPrice'),
      content: (row) => formateToYuan(row?.unPaymentPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.purchaseIn.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.purchaseIn.field.remark'),
      span: 1,
    },
  ],
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.purchaseIn.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
  },
  {
    title: $t('erp.purchaseIn.field.productName'),
    dataIndex: 'productName',
    align: 'center',
    key: 'productName',
  },
  {
    title: $t('erp.purchaseIn.field.barCode'),
    dataIndex: 'productBarCode',
    align: 'center',
    key: 'productBarCode',
  },
  {
    title: $t('erp.purchaseIn.field.unitName'),
    dataIndex: 'productUnitName',
    align: 'center',
    key: 'productUnitName',
  },
  {
    title: $t('erp.purchaseIn.field.stock'),
    dataIndex: 'stockCount',
    align: 'center',
    key: 'stockCount',
  },
  {
    title: $t('erp.purchaseIn.field.count'),
    dataIndex: 'count',
    align: 'center',
    key: 'count',
  },
  {
    title: $t('erp.purchaseIn.field.productPrice'),
    dataIndex: 'productPrice',
    align: 'center',
    key: 'productPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.purchaseIn.field.taxPercent'),
    dataIndex: 'taxPercent',
    align: 'center',
    key: 'taxPercent',
  },
  {
    title: $t('erp.purchaseIn.field.taxPrice'),
    dataIndex: 'taxPrice',
    align: 'center',
    key: 'taxPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.purchaseIn.field.productAmount'),
    dataIndex: 'totalPrice',
    align: 'center',
    key: 'totalPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.purchaseIn.field.remark'),
    dataIndex: 'remark',
    align: 'center',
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
      </div>
    </Spin>
  </component>
</template>
