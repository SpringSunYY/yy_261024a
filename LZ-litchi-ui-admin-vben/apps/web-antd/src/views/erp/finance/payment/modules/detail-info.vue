<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

/**
 * 财务付款单 - 详情
 *
 * <p>只读展示付款单的基本信息与付款明细。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入付款单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入付款单编号，弹窗内渲染
 */
import type { ErpFinancePaymentApi } from '#/api/erp/finance/payment';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { formatDateTime, formateToYuan } from '@vben/utils';

import { Spin, Table } from 'ant-design-vue';

import { getFinancePayment } from '#/api/erp/finance/payment';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

const props = defineProps<{
  /** 付款单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 付款单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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
const data = ref<ErpFinancePaymentApi.FinancePayment>(
  {} as ErpFinancePaymentApi.FinancePayment,
);

/** 绑定的应付单 */
const payables = computed<ErpFinancePaymentApi.FinancePaymentPayable[]>(
  () => data.value?.payables ?? [],
);

/** 加载付款单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpFinancePaymentApi.FinancePayment;
    return;
  }
  loading.value = true;
  try {
    data.value = await getFinancePayment(bizId.value);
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
    title: $t('erp.payment.payment'),
    bordered: false,
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.payment.field.no') },
    {
      field: 'paymentTime',
      label: $t('erp.payment.field.paymentTime'),
      content: (row) => formatDateTime(row?.paymentTime) as string,
    },
    { field: 'supplierName', label: $t('erp.payment.field.supplierIdName') },
    { field: 'accountName', label: $t('erp.payment.field.accountIdName') },
    {
      field: 'financeUserName',
      label: $t('erp.payment.field.financeUserIdName'),
    },
    {
      field: 'totalPrice',
      label: $t('erp.payment.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'discountPrice',
      label: $t('erp.payment.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'paymentPrice',
      label: $t('erp.payment.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.payment.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.payment.field.remark'),
      span: 2,
    },
  ],
});

/** 应付单表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.payment.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
  },
  {
    title: $t('erp.payment.field.payableNo'),
    dataIndex: 'no',
    key: 'no',
    align: 'center',
  },
  {
    title: $t('erp.payment.field.bizType'),
    dataIndex: 'bizType',
    key: 'bizType',
    align: 'center',
    customRender: ({ value }: { value: number }) =>
      h(I18nDictTag, {
        type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE,
        value,
      }),
  },
  {
    title: $t('erp.payment.field.bizNoName'),
    dataIndex: 'bizNo',
    align: 'center',
    key: 'bizNo',
  },
  {
    title: $t('erp.payment.message.totalPayablePrice'),
    dataIndex: 'bizTotalPrice',
    align: 'center',
    key: 'bizTotalPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.payment.message.actualPayablePrice'),
    dataIndex: 'actualPrice',
    align: 'center',
    key: 'actualPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.payment.message.shouldPayPrice'),
    dataIndex: 'totalPrice',
    align: 'center',
    key: 'totalPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.payment.field.remark'),
    dataIndex: 'remark',
    align: 'center',
    key: 'remark',
  },
  {
    title: $t('erp.payment.field.verificationRemark'),
    dataIndex: 'verificationRemark',
    align: 'center',
    key: 'verificationRemark',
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
          {{ $t('erp.payment.field.payables') }}
        </div>
        <Table
          :columns="itemColumns"
          :data-source="payables"
          :pagination="false"
          bordered
          size="small"
          row-key="id"
        />
      </div>
    </Spin>
  </component>
</template>
