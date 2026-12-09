<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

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

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { formatDateTime, formateToYuan } from '@vben/utils';

import { Spin, Table } from 'ant-design-vue';

import { getFinanceReceipt } from '#/api/erp/finance/receipt';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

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
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.receipt.field.no') },
    {
      field: 'receiptTime',
      label: $t('erp.receipt.field.receiptTime'),
      content: (row) => formatDateTime(row?.receiptTime) as string,
    },
    { field: 'customerName', label: $t('erp.receipt.field.customerIdName') },
    {
      field: 'accountName',
      label: $t('erp.receipt.field.accountIdName'),
    },
    {
      field: 'financeUserName',
      label: $t('erp.receipt.field.financeUserIdName'),
    },
    {
      field: 'totalPrice',
      label: $t('erp.receipt.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'discountPrice',
      label: $t('erp.receipt.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'receiptPrice',
      label: $t('erp.receipt.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.receipt.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.receipt.field.remark'),
      span: 2,
    },
  ],
});

/** 应收单表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.receipt.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
  },
  {
    title: $t('erp.receipt.field.receivableNo'),
    dataIndex: 'no',
    align: 'center',
    key: 'no',
  },
  {
    title: $t('erp.receipt.field.bizType'),
    dataIndex: 'bizType',
    align: 'center',
    key: 'bizType',
    customRender: ({ value }: { value: number }) =>
      h(I18nDictTag, {
        type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE,
        value,
      }),
  },
  {
    title: $t('erp.receipt.field.bizNoName'),
    dataIndex: 'bizNo',
    align: 'center',
    key: 'bizNo',
  },
  {
    title: $t('erp.receipt.message.totalReceivablePrice'),
    dataIndex: 'bizTotalPrice',
    align: 'center',
    key: 'bizTotalPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.receipt.message.actualReceivablePrice'),
    dataIndex: 'actualPrice',
    align: 'center',
    key: 'actualPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.receipt.message.shouldReceivePrice'),
    dataIndex: 'totalPrice',
    align: 'center',
    key: 'totalPrice',
    customRender: ({ value }: { value: number }) =>
      formateToYuan(value, $t) as string,
  },
  {
    title: $t('erp.receipt.field.remark'),
    dataIndex: 'remark',
    align: 'center',
    key: 'remark',
  },
  {
    title: $t('erp.receipt.field.verificationRemark'),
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
      </div>
    </Spin>
  </component>
</template>
