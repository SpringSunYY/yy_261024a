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
import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { erpPriceInputFormatter, formatDateTime } from '@vben/utils';

import { Spin } from 'ant-design-vue';

import { getFinancePayable } from '#/api/erp/finance/payable';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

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
const data = ref<FinancePayableApi.FinancePayable>(
  {} as FinancePayableApi.FinancePayable,
);

/** 加载应付单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as FinancePayableApi.FinancePayable;
    return;
  }
  loading.value = true;
  try {
    data.value = await getFinancePayable(bizId.value);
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
  schema: [
    { field: 'no', label: $t('erp.financePayable.field.no') },
    {
      field: 'supplierName',
      label: $t('erp.financePayable.field.supplierName'),
    },
    {
      field: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE,
          value: row?.bizType,
        }),
    },
    { field: 'bizNo', label: $t('erp.financePayable.field.bizNo') },
    {
      field: 'paymentNo',
      label: $t('erp.financePayable.field.paymentNo'),
    },
    {
      field: 'isBind',
      label: $t('erp.financePayable.field.isBind'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isBind,
        }),
    },
    {
      field: 'paymentPrice',
      label: $t('erp.financePayable.field.paymentPrice'),
      content: (row) => erpPriceInputFormatter(row?.paymentPrice) as string,
    },
    {
      field: 'actualPrice',
      label: $t('erp.payment.message.actualPayablePrice'),
      content: (row) => erpPriceInputFormatter(row?.actualPrice) as string,
    },
    {
      field: 'type',
      label: $t('erp.financePayable.field.type'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_TYPE,
          value: row?.type,
        }),
    },
    {
      field: 'isVerification',
      label: $t('erp.financePayable.field.isVerification'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isVerification,
        }),
    },
    {
      field: 'status',
      label: $t('erp.financePayable.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'createTime',
      label: $t('erp.financePayable.field.createTime'),
      content: (row) => formatDateTime(row?.createTime) as string,
      span: 4,
    },
    {
      field: 'remark',
      label: $t('erp.financePayable.field.remark'),
      span: 4,
    },
    {
      field: 'actualPriceRemark',
      label: $t('erp.financePayable.field.actualPriceRemark'),
      span: 4,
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
