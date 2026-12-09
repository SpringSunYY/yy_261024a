<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

/**
 * ERP 销售订单 - 详情
 *
 * <p>销售订单与合同共用同一个审批流程，此处展示销售订单的基本信息、
 * 关联的合同信息与产品明细。
 *
 * <p>两种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入订单编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入订单编号，弹窗内渲染
 */
import type { ErpSaleOrderApi } from '#/api/erp/sale/order';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { formatDateTime, formateToYuan } from '@vben/utils';

import { Spin, Table } from 'ant-design-vue';

import { getSaleOrder } from '#/api/erp/sale/order';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

const props = defineProps<{
  /** 销售订单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 销售订单编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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
const data = ref<ErpSaleOrderApi.SaleOrder>({} as ErpSaleOrderApi.SaleOrder);

/** 明细项 */
const items = computed<ErpSaleOrderApi.SaleOrderItem[]>(
  () => data.value?.items ?? [],
);

/** 加载销售订单详情 */
async function loadData() {
  if (!bizId.value) {
    data.value = {} as ErpSaleOrderApi.SaleOrder;
    return;
  }
  loading.value = true;
  try {
    data.value = await getSaleOrder(bizId.value);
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

/** 订单基本信息 */
const [BaseDescription] = useDescription({
  componentProps: {
    title: $t('erp.saleOrder.saleOrder'),
    bordered: false,
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('erp.saleOrder.field.no') },
    {
      field: 'orderTime',
      label: $t('erp.saleOrder.field.orderTime'),
      content: (row) => formatDateTime(row?.orderTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleOrder.field.customerIdName') },
    {
      field: 'totalCount',
      label: $t('erp.saleOrder.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.saleOrder.field.productAmount'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t),
    },
    {
      field: 'discountPercent',
      label: $t('erp.saleOrder.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.saleOrder.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t),
    },
    {
      field: 'depositPrice',
      label: $t('erp.saleOrder.field.depositPrice'),
      content: (row) => formateToYuan(row?.depositPrice, $t),
    },
    {
      field: 'totalPrice',
      label: $t('erp.saleOrder.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t),
    },
    {
      field: 'receiptPrice',
      label: $t('erp.saleOrder.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t),
    },
    {
      field: 'unReceiptPrice',
      label: $t('erp.saleOrder.field.unReceiptPrice'),
      content: (row) => formateToYuan(row?.unReceiptPrice, $t),
    },
    {
      field: 'status',
      label: $t('erp.saleOrder.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.saleOrder.field.remark'),
      span: 1,
    },
  ],
});

/** 关联合同信息（合同与销售订单共用审批） */
const [ContractDescription] = useDescription({
  componentProps: {
    title: $t('crm.contract.contract'),
    bordered: false,
    column: 4,
  },
  schema: [
    {
      field: 'crmContractNo',
      label: $t('crm.contract.field.no'),
    },
    {
      field: 'crmContractName',
      label: $t('crm.contract.field.name'),
    },
  ],
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = [
  {
    title: $t('erp.saleOrder.field.seq'),
    key: 'seq',
    width: 60,
    align: 'center',
    // 序号由前端按行索引生成，后台不返回该字段
    customRender: ({ index }: { index: number }) => index + 1,
  },
  {
    title: $t('erp.saleOrder.field.productIdName'),
    dataIndex: 'productName',
    key: 'productName',
    align: 'center',
  },
  {
    title: $t('erp.saleOrder.field.barCode'),
    dataIndex: 'productBarCode',
    key: 'productBarCode',
    align: 'center',
  },
  {
    title: $t('erp.saleOrder.field.unitName'),
    dataIndex: 'productUnitName',
    key: 'productUnitName',
    align: 'center',
  },
  {
    title: $t('erp.saleOrder.field.stock'),
    dataIndex: 'stockCount',
    key: 'stockCount',
    align: 'center',
  },
  {
    title: $t('erp.saleOrder.field.count'),
    dataIndex: 'count',
    key: 'count',
  },
  {
    title: $t('erp.saleOrder.field.outCount'),
    dataIndex: 'outCount',
    key: 'outCount',
  },
  {
    title: $t('erp.saleOrder.field.returnCount'),
    dataIndex: 'returnCount',
    key: 'returnCount',
  },
  {
    title: $t('erp.saleOrder.field.productPrice'),
    dataIndex: 'productPrice',
    key: 'productPrice',
    align: 'center',
    customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
  },
  {
    title: $t('erp.saleOrder.field.taxPercent'),
    dataIndex: 'taxPercent',
    key: 'taxPercent',
    align: 'center',
  },
  {
    title: $t('erp.saleOrder.field.taxPrice'),
    dataIndex: 'taxPrice',
    key: 'taxPrice',
    align: 'center',
    customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
  },
  {
    title: $t('erp.saleOrder.field.productAmount'),
    dataIndex: 'totalPrice',
    key: 'totalPrice',
    align: 'center',
    customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
  },
  {
    title: $t('erp.saleOrder.field.remark'),
    dataIndex: 'remark',
    key: 'remark',
    align: 'center',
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
        <ContractDescription :data="data" />
        <div class="mb-2 mt-4 font-medium">
          {{ $t('erp.saleOrder.field.items') }}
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
