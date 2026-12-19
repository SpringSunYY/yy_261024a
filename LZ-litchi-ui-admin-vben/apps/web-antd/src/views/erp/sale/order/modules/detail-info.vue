<script lang="ts" setup>
import type { TableColumnsType } from 'ant-design-vue';

/**
 * ERP 销售订单 - 详情
 *
 * <p>展示销售订单的基本信息、合同信息、产品明细，
 * 以及关联的销售出库单、销售退货单、订单应收单（含各自应收单）。
 *
 * <p>两种使用方式：
 * 1. 路由页面：/erp/sale/order/detail-info/:id
 * 2. BPM 工作流「业务表单」：通过 id 属性传入订单编号，直接内联渲染
 */
import type { CrmContractApi } from '#/api/crm/contract';
import type { ErpSaleOrderApi } from '#/api/erp/sale/order';

import { computed, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import { useAccess } from '@vben/access';
import { useVbenModal } from '@vben/common-ui';

import { Divider, Spin, Table } from 'ant-design-vue';

import { getContract } from '#/api/crm/contract';
import { getSaleOrderDetailInfo } from '#/api/erp/sale/order';
import { useDescription } from '#/components/description';
import { $t } from '#/locales';
import { useDetailBaseSchema as useContractBaseSchema } from '#/views/crm/contract/modules/detail-info';
import { useFinanceReceivableDetailInfoColumns as useDetailReceivableColumns } from '#/views/erp/finance/receivable/modules/detail-data';
import { useSaleOutDetailInfoColumns as useDetailOutColumns } from '#/views/erp/sale/out/modules/detail-data';
import { useSaleReturnDetailInfoColumns as useDetailReturnColumns } from '#/views/erp/sale/return/modules/detail-data';

import { useDetailBaseSchema, useDetailItemColumns } from './detail-data';

const props = defineProps<{
  /** 销售订单编号（BPM 业务表单场景传入） */
  id?: number | string;
}>();

const route = useRoute();
const { hasAccessByCodes } = useAccess();

/** 是否为路由页面场景 */
const isRoutePage = computed(() => route.name === 'ErpSaleOrderDetailInfo');

/** 是否为内联渲染场景（路由页面或 BPM 业务表单） */
const isInline = computed(
  () =>
    isRoutePage.value ||
    (props.id !== undefined && props.id !== null && props.id !== ''),
);

/** 订单编号：路由页面取路由参数，内联模式取属性，弹窗模式在弹窗打开时赋值 */
const bizId = ref(0);

/** 弹窗模式（列表页「查看详情」） */
const [DetailModal, modalApi] = useVbenModal({
  onOpened: () => {
    if (isInline.value) {
      return;
    }
    bizId.value = Number(modalApi.getData<{ id?: number | string }>()?.id ?? 0);
  },
});

const loading = ref(false);
const detail = ref<ErpSaleOrderApi.SaleOrderDetailInfo>({});

/** 订单主体 */
const data = computed<ErpSaleOrderApi.SaleOrder>(
  () => detail.value?.order ?? ({} as ErpSaleOrderApi.SaleOrder),
);

/** 明细项 */
const items = computed(() => detail.value?.order?.items ?? []);

/** 出库单 / 退货单 / 应收单 */
const outList = computed(() => detail.value?.outList ?? []);
const returnList = computed(() => detail.value?.returnList ?? []);
const receivableList = computed(() => detail.value?.receivableList ?? []);

/** 关联合同信息（合同与销售订单共用审批，按合同详情页方式单独加载） */
const contractData = ref<CrmContractApi.Contract>(
  {} as CrmContractApi.Contract,
);

/** 加载关联合同基本信息（无关联合同则跳过） */
async function loadContractData() {
  const crmContractId = data.value?.crmContractId;
  if (!crmContractId || !hasAccessByCodes(['crm:contract:query'])) {
    contractData.value = {} as CrmContractApi.Contract;
    return;
  }
  contractData.value = await getContract(crmContractId);
}

/** 加载销售订单详情 */
async function loadData() {
  if (!bizId.value) {
    detail.value = {};
    return;
  }
  loading.value = true;
  try {
    detail.value = await getSaleOrderDetailInfo(bizId.value);
    await loadContractData();
  } finally {
    loading.value = false;
  }
}

watch(
  [() => route.params.id, () => props.id],
  () => {
    if (isRoutePage.value) {
      bizId.value = Number(route.params.id ?? 0);
    } else if (isInline.value) {
      bizId.value = Number(props.id ?? 0);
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
    column: 3,
  },
  schema: useDetailBaseSchema(),
});

/** 关联合同信息（合同与销售订单共用审批） */
const [ContractDescription] = useDescription({
  componentProps: {
    title: $t('crm.contract.contract'),
    bordered: false,
    column: 3,
  },
  schema: useContractBaseSchema(),
});

/** 明细表格的列 */
const itemColumns: TableColumnsType = useDetailItemColumns();

/** 出库单表格的列 */
const outColumns: TableColumnsType = useDetailOutColumns();

/** 退货单表格的列 */
const returnColumns: TableColumnsType = useDetailReturnColumns();

/** 应收单表格的列 */
const receivableColumns: TableColumnsType = useDetailReceivableColumns();

/** 出库单对应的应收单（展平） */
const outReceivableList = computed(() =>
  outList.value.flatMap((out) => out.receivableList ?? []),
);
/** 退货单对应的应收单（展平） */
const returnReceivableList = computed(() =>
  returnList.value.flatMap((ret) => ret.receivableList ?? []),
);
</script>

<template>
  <component
    :is="isInline ? 'div' : DetailModal"
    :class="isRoutePage ? 'p-4' : ''"
    v-bind="
      isInline
        ? {}
        : { class: 'w-3/4', showConfirmButton: false, showCancelButton: false }
    "
  >
    <Spin :spinning="loading">
      <div class="px-6 py-4">
        <BaseDescription :data="data" />
        <Divider />
        <ContractDescription v-if="contractData?.id" :data="contractData" />
        <Divider />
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

        <template v-if="outList.length > 0">
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.saleOut.saleOut') }}
          </div>
          <Table
            :columns="outColumns"
            :data-source="outList.map((o) => o.out)"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>

        <template v-if="returnList.length > 0">
          <div class="mb-2 mt-6 font-medium">
            {{ $t('erp.saleReturn.saleReturn') }}
          </div>
          <Table
            :columns="returnColumns"
            :data-source="returnList.map((r) => r.saleReturn)"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>

        <div
          v-if="
            receivableList.length > 0 ||
            outReceivableList.length > 0 ||
            returnReceivableList.length > 0
          "
          class="mb-2 mt-6 font-medium"
        >
          {{ $t('erp.financeReceivable.financeReceivable') }}
        </div>
        <template v-if="receivableList.length > 0">
          <div class="mb-1 text-sm text-gray-500">
            {{ $t('erp.financeReceivable.saleOrder') }}
          </div>
          <Table
            :columns="receivableColumns"
            :data-source="receivableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
        <template v-if="outReceivableList.length > 0">
          <div class="mb-1 mt-3 text-sm text-gray-500">
            {{ $t('erp.financeReceivable.saleOut') }}
          </div>
          <Table
            :columns="receivableColumns"
            :data-source="outReceivableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
        <template v-if="returnReceivableList.length > 0">
          <div class="mb-1 mt-3 text-sm text-gray-500">
            {{ $t('erp.financeReceivable.saleReturn') }}
          </div>
          <Table
            :columns="receivableColumns"
            :data-source="returnReceivableList"
            :pagination="false"
            bordered
            size="small"
            row-key="id"
          />
        </template>
      </div>
    </Spin>
  </component>
</template>
