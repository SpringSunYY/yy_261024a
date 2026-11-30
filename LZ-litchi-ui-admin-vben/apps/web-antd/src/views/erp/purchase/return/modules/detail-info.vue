<script lang="ts" setup>
/**
 * 采购退货单 - 详情
 *
 * <p>只读展示采购退货单的基本信息与退货产品清单。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入退货单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入退货单编号，弹窗内渲染
 */
import type { ErpPurchaseReturnApi } from '#/api/erp/purchase/return';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { erpPriceInputFormatter, formatDateTime } from '@vben/utils';

import type { TableColumnsType } from 'ant-design-vue';
import { Spin, Table } from 'ant-design-vue';

import { getPurchaseReturn } from '#/api/erp/purchase/return';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

const props = defineProps<{
  /** 退货单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

const loading = ref(false);
const data = ref<ErpPurchaseReturnApi.PurchaseReturn>(
  {} as ErpPurchaseReturnApi.PurchaseReturn,
);

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 业务编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
 * 注意：弹窗数据（modalApi.getData）不是响应式的，
 * 因此不能在 computed 中读取，必须在弹窗打开时主动写入 ref。
 */
const bizId = ref(0);

const [DetailModal, modalApi] = useVbenModal({
  onOpened: () => {
    bizId.value = Number(
      modalApi.getData<{ id?: number | string }>()?.id ?? 0,
    );
  },
});

/** 明细项 */
const items = computed<ErpPurchaseReturnApi.PurchaseReturnItem[]>(
  () => data.value?.items ?? [],
);

/** 加载退货单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpPurchaseReturnApi.PurchaseReturn;
    return;
  }
  loading.value = true;
  try {
    data.value = await getPurchaseReturn(bizId.value);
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
    title: $t('erp.purchaseReturn.purchaseReturn'),
    bordered: false,
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.purchaseReturn.field.no') },
    {
      field: 'returnTime',
      label: $t('erp.purchaseReturn.field.returnTime'),
      content: (row) => formatDateTime(row?.returnTime) as string,
    },
    { field: 'supplierName', label: $t('erp.purchaseReturn.field.supplierIdName') },
    {
      field: 'totalCount',
      label: $t('erp.purchaseReturn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalTaxPrice',
      label: $t('erp.purchaseReturn.field.taxPrice'),
      content: (row) => erpPriceInputFormatter(row?.totalTaxPrice) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.purchaseReturn.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.purchaseReturn.field.discountPrice'),
      content: (row) => erpPriceInputFormatter(row?.discountPrice) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.purchaseReturn.field.otherPrice'),
      content: (row) => erpPriceInputFormatter(row?.otherPrice) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseReturn.field.totalPrice'),
      content: (row) => erpPriceInputFormatter(row?.totalPrice) as string,
    },
    {
      field: 'status',
      label: $t('erp.purchaseReturn.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.purchaseReturn.field.remark'),
      span: 1,
    },
  ],
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.purchaseReturn.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
    },
  {
    title: $t('erp.purchaseReturn.field.productName'),
    dataIndex: 'productName',
    key: 'productName',
  },
  {
    title: $t('erp.purchaseReturn.field.barCode'),
    dataIndex: 'productBarCode',
    key: 'productBarCode',
  },
  {
    title: $t('erp.purchaseReturn.field.unitName'),
    dataIndex: 'productUnitName',
    key: 'productUnitName',
  },
  {
    title: $t('erp.purchaseReturn.field.stock'),
    dataIndex: 'stockCount',
    key: 'stockCount',
  },
  {
    title: $t('erp.purchaseReturn.field.count'),
    dataIndex: 'count',
    key: 'count',
  },
  {
    title: $t('erp.purchaseReturn.field.productPrice'),
    dataIndex: 'productPrice',
    key: 'productPrice',
  },
  {
    title: $t('erp.purchaseReturn.field.taxPercent'),
    dataIndex: 'taxPercent',
    key: 'taxPercent',
  },
  {
    title: $t('erp.purchaseReturn.field.taxPrice'),
    dataIndex: 'taxPrice',
    key: 'taxPrice',
  },
  {
    title: $t('erp.purchaseReturn.field.productAmount'),
    dataIndex: 'totalProductPrice',
    key: 'totalProductPrice',
  },
  {
    title: $t('erp.purchaseReturn.field.remark'),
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
          {{ $t('erp.purchaseReturn.field.items') }}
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
