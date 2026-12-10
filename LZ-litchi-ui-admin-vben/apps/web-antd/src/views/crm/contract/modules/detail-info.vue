<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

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

import { computed, ref, watch } from 'vue';

import { useVbenModal } from '@vben/common-ui';

import { Divider, Spin, Table } from 'ant-design-vue';

import { getContract } from '#/api/crm/contract';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';

import { useDetailBaseSchema, useDetailProductColumns } from './detail-info';
import DetailSaleOrder from './detail-sale-order.vue';

const props = defineProps<{
  /** 合同信息：合同详情页已加载好的数据 */
  contract?: CrmContractApi.Contract;
  /** 合同编号（BPM 业务表单 / 弹窗场景传入） */
  id?: number | string;
}>();

/**
 * 是否为内联渲染场景：BPM 场景传入 id，或合同详情页传入已加载好的 contract 数据。
 * 注意：两种内联场景都不能走弹窗模式，否则内容会被渲染到未打开的弹窗中而不显示。
 */
const isInline = computed(
  () =>
    props.contract !== undefined ||
    (props.id !== undefined && props.id !== null && props.id !== ''),
);

/**
 * 合同编号：内联模式取属性，弹窗模式在弹窗打开时赋值。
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
  schema: useDetailBaseSchema(),
});

/** 产品明细表格的列 */
const productColumns: TableColumnsType = useDetailProductColumns();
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
