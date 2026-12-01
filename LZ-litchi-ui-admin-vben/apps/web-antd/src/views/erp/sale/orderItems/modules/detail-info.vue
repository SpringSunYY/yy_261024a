<script lang="ts" setup>
/**
 * 发货通知单 - 详情
 *
 * <p>只读展示发货的基本信息与出库产品清单。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入出库单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入出库单编号，弹窗内渲染
 */

import type { SaleOrderItemsApi } from '#/api/erp/sale/oderItems';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Spin } from 'ant-design-vue';

import { getSaleOrderItems } from '#/api/erp/sale/oderItems';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

import I18nDictTag from '../../../../../components/i18n/i18n-dict-tag/i18n-dict-tag.vue';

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
const data = ref<SaleOrderItemsApi.SaleOrderItems>(
  {} as SaleOrderItemsApi.SaleOrderItems,
);

/** 加载出库单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as SaleOrderItemsApi.SaleOrderItems;
    return;
  }
  loading.value = true;
  try {
    data.value = await getSaleOrderItems(bizId.value);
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
    title: $t('erp.saleOrderItems.saleOrderItems'),
    bordered: false,
    column: 4,
  },
  schema: [
    /** 出库状态 */
    {
      field: 'outStatus',
      label: $t('erp.saleOrderItems.field.outStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_OUT_STATUS,
          value: row?.outStatus,
        }),
    },
    /** 退货状态 */
    {
      field: 'returnStatus',
      label: $t('erp.saleOrderItems.field.returnStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_RETURN_STATUS,
          value: row?.returnStatus,
        }),
    },
    /** CRM 合同号 */
    {
      field: 'crmContractNo',
      label: $t('erp.saleOrderItems.field.crmContractNo'),
    },
    /** 销售订单号 */
    {
      field: 'orderNo',
      label: $t('erp.saleOrderItems.field.orderNo'),
    },
    /** 产品名称 */
    {
      field: 'productName',
      label: $t('erp.saleOrderItems.field.productName'),
    },
    /** 产品条码 */
    {
      field: 'productBarCode',
      label: $t('erp.saleOrderItems.field.productBarCode'),
    },
    /** 产品单位名称 */
    {
      field: 'productUnitName',
      label: $t('erp.saleOrderItems.field.productUnitName'),
    },
    /** 数量 */
    {
      field: 'count',
      label: $t('erp.saleOrderItems.field.count'),
    },
    /** 备注 */
    {
      field: 'remark',
      label: $t('erp.saleOrderItems.field.remark'),
    },
    /** 销售出库数量 */
    {
      field: 'outCount',
      label: $t('erp.saleOrderItems.field.outCount'),
    },
    /** 销售退货数量 */
    {
      field: 'returnCount',
      label: $t('erp.saleOrderItems.field.returnCount'),
    },
    /** 创建时间 */
    {
      field: 'createTime',
      label: $t('erp.saleOrderItems.field.createTime'),
    },
  ],
});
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
      </div>
    </Spin>
  </component>
</template>
