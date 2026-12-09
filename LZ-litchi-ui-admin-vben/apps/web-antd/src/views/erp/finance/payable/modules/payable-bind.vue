<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { computed, ref } from 'vue';

import { erpPriceInputFormatter } from '@vben/utils';

import { InputNumber, message, Modal } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  bindFinancePayableBiz,
  getFinancePayableUnBindList,
} from '#/api/erp/finance/payable';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

import {
  extractBizDocAmounts,
  fetchBizDocDetail,
} from '../../components/biz-doc';
import { resetFormAndQuery } from '../../components/grid-query';

interface Props {
  /** 业务类型 */
  bizType: number;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  success: [];
}>();

const open = ref<boolean>(false); // 弹窗是否打开
const supplierId = ref<number>(); // 供应商 ID
const bizId = ref<number>(); // 业务单据编号
const selectedRows = ref<FinancePayableApi.FinancePayable[]>([]); // 选中的行
/** 已选中的应付单编号（用于回显勾选状态） */
const checkedIds = ref<number[]>([]);

/** 业务单据的应付金额（回查业务单据详情获取），单位：元 */
const bizTotalPrice = ref<number>(0);
/** 业务单据的已付金额（回查业务单据详情获取），单位：元 */
const bizPaidPrice = ref<number>(0);

/**
 * 未付金额（max）：最多还能付的金额
 *
 * <p>口径：应付金额 - 已付金额。
 */
const bizMaxPrice = computed(() => bizTotalPrice.value - bizPaidPrice.value);

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: [
      {
        fieldName: 'no',
        label: $t('erp.financePayable.field.no'),
        component: 'Input',
        componentProps: {
          allowClear: true,
          placeholder: $t('ui.placeholder.input', [
            $t('erp.financePayable.field.no'),
          ]),
        },
      },
    ],
  },
  gridOptions: {
    columns: [
      { type: 'checkbox', width: 50, fixed: 'left' },
      {
        field: 'no',
        title: $t('erp.financePayable.field.no'),
        width: 180,
        fixed: 'left',
      },
      {
        field: 'supplierName',
        title: $t('erp.financePayable.field.supplierName'),
        minWidth: 140,
      },
      {
        field: 'paymentPrice',
        title: $t('erp.financePayable.field.paymentPrice'),
        minWidth: 120,
      },
      {
        field: 'actualPrice',
        title: $t('erp.financePayable.field.actualPrice'),
        minWidth: 120,
      },
      {
        field: 'type',
        title: $t('erp.financePayable.field.type'),
        minWidth: 100,
        cellRender: {
          name: 'CellI18nDict',
          props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
        },
      },
    ],
    height: 500,
    keepSource: true,
    proxyConfig: {
      // 弹窗懒渲染，页面加载时不能自动查询，只在 openModal 里显式查询
      autoLoad: false,
      ajax: {
        query: async (_ctx, formValues) => {
          // 供应商由业务单据传入，只支持按单号模糊查询
          const list = await getFinancePayableUnBindList({
            supplierId: supplierId.value as number,
            no: formValues.no,
          });
          return { list, total: list.length };
        },
      },
    },
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    checkboxConfig: {
      highlight: true,
      range: true,
    },
    toolbarConfig: {
      refresh: true,
      search: true,
    },
  } as VxeTableGridOptions<FinancePayableApi.FinancePayable>,
  gridEvents: {
    checkboxChange: ({
      records,
    }: {
      records: FinancePayableApi.FinancePayable[];
    }) => {
      selectedRows.value = records;
      checkedIds.value = records.map((item) => item.id);
    },
    checkboxAll: ({
      records,
    }: {
      records: FinancePayableApi.FinancePayable[];
    }) => {
      selectedRows.value = records;
      checkedIds.value = records.map((item) => item.id);
    },
  },
});

/**
 * 回显勾选状态
 *
 * <p>表格数据加载后，把已选中的应付单重新勾选上，
 * 保证下次打开弹窗时能看到之前的选中状态。
 */
async function restoreChecked() {
  if (checkedIds.value.length === 0) {
    return;
  }
  const grid = gridApi.grid;
  if (!grid) {
    return;
  }
  // 先清空当前勾选，再按编号回显
  await grid.setAllCheckboxRow(false);
  const data = grid.getData() as FinancePayableApi.FinancePayable[];
  const targetRows = data.filter((row) => checkedIds.value.includes(row.id));
  if (targetRows.length === 0) {
    return;
  }
  await grid.setCheckboxRow(targetRows, true);
  selectedRows.value = targetRows;
}

/**
 * 打开弹窗
 *
 * <p>金额不由列表页传入，而是按业务编号回查后端详情获取，
 * 保证展示的是最新数据（列表页的数据可能已过期）。
 *
 * @param data 业务单据信息
 *   - bizId 业务单据编号
 *   - supplierId 供应商编号
 */
async function openModal(data: { bizId: number; supplierId?: number }) {
  bizId.value = data.bizId;
  supplierId.value = data.supplierId;
  // 回查业务单据详情，获取最新的应付金额与已付金额
  const detail = await fetchBizDocDetail('payment', props.bizType, data.bizId);
  const amounts = extractBizDocAmounts('payment', props.bizType, detail);
  bizTotalPrice.value = amounts.totalPrice;
  bizPaidPrice.value = amounts.paidPrice;
  open.value = true;
  selectedRows.value = [];
  // 弹窗内容懒渲染，表格挂载完成后再查询，保证打开即有数据
  await resetFormAndQuery(gridApi);
  // 查询完成后回显勾选状态
  await restoreChecked();
}

/** 确认绑定 */
async function handleOk() {
  if (selectedRows.value.length === 0) {
    message.warning($t('erp.financePayable.message.pleaseSelectPayable'));
    return;
  }
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.operationSuccess'),
    key: 'action_key_msg',
    duration: 0,
  });
  try {
    for (const row of selectedRows.value) {
      await bindFinancePayableBiz({
        id: row.id,
        bizType: props.bizType,
        bizId: bizId.value as number,
        supplierId: row.supplierId,
      });
    }
    message.success($t('erp.financePayable.message.bindSuccess'));
    open.value = false;
    emit('success');
  } finally {
    hideLoading();
  }
}

defineExpose({ open: openModal });
</script>

<template>
  <Modal
    class="!w-[50vw]"
    v-model:open="open"
    :title="$t('erp.financePayable.message.bindPayableTitle')"
    :styles="{ body: { height: '560px', overflow: 'hidden' } }"
    force-render
    @ok="handleOk"
  >
    <!--
      业务单据的金额信息：只读展示
      金额由弹窗按业务编号回查后端详情获取，便于查看与计算 max（未付金额）
    -->
    <div
      class="border-border bg-muted mb-2 flex flex-wrap gap-6 rounded border p-2 text-sm"
    >
      <div class="flex items-center gap-2">
        <span class="text-muted-foreground">
          {{ $t('erp.financePayable.field.totalPrice') }}
        </span>
        <InputNumber
          class="w-32"
          :value="bizTotalPrice"
          :precision="2"
          :formatter="erpPriceInputFormatter"
          disabled
        />
      </div>
      <div class="flex items-center gap-2">
        <span class="text-muted-foreground">
          {{ $t('erp.financePayable.field.paidPrice') }}
        </span>
        <InputNumber
          class="w-32"
          :value="bizPaidPrice"
          :precision="2"
          :formatter="erpPriceInputFormatter"
          disabled
        />
      </div>
      <div class="flex items-center gap-2">
        <span class="text-muted-foreground">
          {{ $t('erp.payment.message.unpaidPrice') }}
        </span>
        <InputNumber
          class="w-32"
          :value="bizMaxPrice"
          :precision="2"
          :formatter="erpPriceInputFormatter"
          disabled
        />
      </div>
    </div>
    <Grid
      class="h-full"
      :table-title="$t('erp.financePayable.message.unBindPayableListTitle')"
    />
  </Modal>
</template>
