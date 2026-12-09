<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { computed, ref } from 'vue';

import { erpPriceInputFormatter } from '@vben/utils';

import { InputNumber, message, Modal } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import {
  bindFinanceReceivableBiz,
  getFinanceReceivableUnBindList,
} from '#/api/erp/finance/receivable';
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
const customerId = ref<number>(); // 客户 ID
const bizId = ref<number>(); // 业务单据编号
const selectedRows = ref<FinanceReceivableApi.FinanceReceivable[]>([]); // 选中的行
/** 已选中的应收单编号（用于回显勾选状态） */
const checkedIds = ref<number[]>([]);

/** 业务单据的应收金额（回查业务单据详情获取），单位：元 */
const bizTotalPrice = ref<number>(0);
/** 业务单据的已收金额（回查业务单据详情获取），单位：元 */
const bizPaidPrice = ref<number>(0);

/**
 * 未收金额（max）：最多还能收的金额
 *
 * <p>口径：应收金额 - 已收金额。
 */
const bizMaxPrice = computed(() => bizTotalPrice.value - bizPaidPrice.value);

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: [
      {
        fieldName: 'no',
        label: $t('erp.financeReceivable.field.no'),
        component: 'Input',
        componentProps: {
          allowClear: true,
          placeholder: $t('ui.placeholder.input', [
            $t('erp.financeReceivable.field.no'),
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
        title: $t('erp.financeReceivable.field.no'),
        width: 180,
        fixed: 'left',
      },
      {
        field: 'customerName',
        title: $t('erp.financeReceivable.field.customerName'),
        minWidth: 140,
      },
      {
        field: 'receiptPrice',
        title: $t('erp.financeReceivable.field.receiptPrice'),
        minWidth: 120,
      },
      {
        field: 'actualPrice',
        title: $t('erp.financeReceivable.field.actualPrice'),
        minWidth: 120,
      },
      {
        field: 'type',
        title: $t('erp.financeReceivable.field.type'),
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
          // 客户由业务单据传入，只支持按单号模糊查询
          const list = await getFinanceReceivableUnBindList({
            customerId: customerId.value as number,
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
  } as VxeTableGridOptions<FinanceReceivableApi.FinanceReceivable>,
  gridEvents: {
    checkboxChange: ({
      records,
    }: {
      records: FinanceReceivableApi.FinanceReceivable[];
    }) => {
      selectedRows.value = records;
      checkedIds.value = records.map((item) => item.id);
    },
    checkboxAll: ({
      records,
    }: {
      records: FinanceReceivableApi.FinanceReceivable[];
    }) => {
      selectedRows.value = records;
      checkedIds.value = records.map((item) => item.id);
    },
  },
});

/**
 * 回显勾选状态
 *
 * <p>表格数据加载后，把已选中的应收单重新勾选上，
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
  const data = grid.getData() as FinanceReceivableApi.FinanceReceivable[];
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
 *   - customerId 客户编号
 */
async function openModal(data: { bizId: number; customerId?: number }) {
  bizId.value = data.bizId;
  customerId.value = data.customerId;
  // 回查业务单据详情，获取最新的应收金额与已收金额
  const detail = await fetchBizDocDetail('receipt', props.bizType, data.bizId);
  const amounts = extractBizDocAmounts('receipt', props.bizType, detail);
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
    message.warning($t('erp.financeReceivable.message.pleaseSelectReceivable'));
    return;
  }
  const hideLoading = message.loading({
    content: $t('ui.actionMessage.operationSuccess'),
    key: 'action_key_msg',
  });
  try {
    for (const row of selectedRows.value) {
      await bindFinanceReceivableBiz({
        id: row.id,
        bizType: props.bizType,
        bizId: bizId.value as number,
        customerId: row.customerId,
      });
    }
    message.success($t('erp.financeReceivable.message.bindSuccess'));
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
    class="!w-[70vw]"
    v-model:open="open"
    :title="$t('erp.financeReceivable.message.bindReceivableTitle')"
    :styles="{ body: { height: '560px', overflow: 'hidden' } }"
    force-render
    @ok="handleOk"
  >
    <!--
      业务单据的金额信息：只读展示
      金额由弹窗按业务编号回查后端详情获取，便于查看与计算 max（未收金额）
    -->
    <div
      class="border-border bg-muted mb-2 flex flex-wrap gap-6 rounded border p-2 text-sm"
    >
      <div class="flex items-center gap-2">
        <span class="text-muted-foreground">
          {{ $t('erp.financeReceivable.field.totalPrice') }}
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
          {{ $t('erp.financeReceivable.field.receiptedPrice') }}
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
          {{ $t('erp.receipt.message.unreceiptPrice') }}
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
      :table-title="
        $t('erp.financeReceivable.message.unBindReceivableListTitle')
      "
    />
  </Modal>
</template>
