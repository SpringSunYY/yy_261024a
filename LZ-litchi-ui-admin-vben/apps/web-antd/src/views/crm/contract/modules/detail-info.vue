<script lang="ts" setup>
/**
 * CRM 合同 - 详情
 *
 * <p>合同与销售订单共用同一个审批流程，因此审批时展示的表单就是合同详情表单，
 * 同时附带展示关联的销售订单信息。
 *
 * <p>三种使用方式：
 * 1. BPM 工作流「业务表单」的表单查看路由：通过 id 属性传入合同编号，直接内联渲染
 * 2. 列表页「查看详情」弹窗：通过弹窗数据 { id } 传入合同编号，弹窗内渲染
 * 3. 合同详情页：通过 contract 属性传入已加载好的合同数据
 */
import type { CrmContractApi } from '#/api/crm/contract';

import { computed, h, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';
import { erpPriceInputFormatter, formatDateTime } from '@vben/utils';

import type { TableColumnsType } from 'ant-design-vue';
import { Divider, Spin, Table } from 'ant-design-vue';

import { getContract } from '#/api/crm/contract';
import { useDescription } from '#/components/description';
import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

import DetailSaleOrder from './detail-sale-order.vue';

const props = defineProps<{
  /** 合同编号（BPM 业务表单 / 弹窗场景传入） */
  id?: number | string;
  /** 合同信息：合同详情页已加载好的数据 */
  contract?: CrmContractApi.Contract;
}>();

/** 是否为 BPM 内联渲染场景 */
const isInline = computed(
  () => props.id !== undefined && props.id !== null && props.id !== '',
);

/**
 * 合同编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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

const loading = ref(false);
const contractData = ref<CrmContractApi.Contract>(
  {} as CrmContractApi.Contract,
);

/** 实际使用的合同数据 */
const contract = computed<CrmContractApi.Contract>(
  () => props.contract ?? contractData.value,
);

/** 合同产品清单 */
const products = computed<CrmContractApi.ContractProduct[]>(
  () => contract.value?.products ?? [],
);

/** 加载合同详情 */
async function loadData() {
  if (props.contract || !bizId.value) {
    return;
  }
  loading.value = true;
  try {
    contractData.value = await getContract(bizId.value);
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

/** 合同基本信息 */
const [BaseDescription] = useDescription({
  componentProps: {
    title: $t('crm.contract.description.baseInfo'),
    bordered: false,
    column: 4,
  },
  schema: [
    { field: 'no', label: $t('crm.contract.field.no') },
    { field: 'name', label: $t('crm.contract.field.name') },
    { field: 'customerName', label: $t('crm.contract.field.customerName') },
    { field: 'businessName', label: $t('crm.contract.field.businessName') },
    {
      field: 'totalPrice',
      label: $t('crm.contract.field.totalPrice'),
      content: (row) => erpPriceInputFormatter(row?.totalPrice) as string,
    },
    {
      field: 'orderDate',
      label: $t('crm.contract.field.orderDate'),
      content: (row) => formatDateTime(row?.orderDate) as string,
    },
    {
      field: 'startTime',
      label: $t('crm.contract.field.startTime'),
      content: (row) => formatDateTime(row?.startTime) as string,
    },
    {
      field: 'endTime',
      label: $t('crm.contract.field.endTime'),
      content: (row) => formatDateTime(row?.endTime) as string,
    },
    {
      field: 'signContactName',
      label: $t('crm.contract.field.signContactName'),
    },
    { field: 'signUserName', label: $t('crm.contract.field.signUserName') },
    { field: 'ownerUserName', label: $t('crm.contract.field.ownerUserName') },
    {
      field: 'erpSaleOrderNo',
      label: $t('erp.saleOrder.field.no'),
    },
    {
      field: 'auditStatus',
      label: $t('crm.contract.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.auditStatus,
        }),
    },
    {
      field: 'remark',
      label: $t('crm.contract.field.remark'),
      span: 3,
    },
  ],
});

/** 产品明细表格的列 */
const productColumns: TableColumnsType = [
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
  },
  {
    title: $t('erp.saleOrder.field.barCode'),
    dataIndex: 'productBarCode',
    key: 'productBarCode',
  },
  {
    title: $t('erp.saleOrder.field.unitName'),
    dataIndex: 'productUnitName',
    key: 'productUnitName',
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
  },
  {
    title: $t('erp.saleOrder.field.taxPercent'),
    dataIndex: 'taxPercent',
    key: 'taxPercent',
  },
  {
    title: $t('erp.saleOrder.field.taxPrice'),
    dataIndex: 'taxPrice',
    key: 'taxPrice',
  },
  {
    title: $t('erp.saleOrder.field.productAmount'),
    dataIndex: 'totalPrice',
    key: 'totalPrice',
  },
  {
    title: $t('erp.saleOrder.field.remark'),
    dataIndex: 'remark',
    key: 'remark',
  },
];
</script>

<template>
  <!-- 内联模式（BPM 业务表单 / 合同详情页）用 div，弹窗模式（列表页查看详情）用 DetailModal -->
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
        <BaseDescription :data="contract" />
        <Divider />
        <div class="mb-2 font-medium">
          {{ $t('crm.contract.tab.product') }}
        </div>
        <Table
          :columns="productColumns"
          :data-source="products"
          :pagination="false"
          bordered
          size="small"
          row-key="id"
        />
        <!-- 合同与销售订单为一体化数据，这里展示该合同关联的销售订单 -->
        <Divider />
        <div class="mb-2 font-medium">
          {{ $t('crm.contract.tab.saleOrder') }}
        </div>
        <DetailSaleOrder v-if="contract.id" :crm-contract-id="contract.id" />
      </div>
    </Spin>
  </component>
</template>
