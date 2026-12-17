<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { ref } from 'vue';

import { message, Modal } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getFinancePayableVerificationList } from '#/api/erp/finance/payable';
import { $t } from '#/locales';
import { usePayableGridColumns } from '#/views/erp/finance/payable/data';

import { resetFormAndQuery } from '../../components/grid-query';
import { usePayableGridFormSchema } from '../data';

const emit = defineEmits<{
  success: [rows: FinancePayableApi.FinancePayable[]];
}>();

const supplierId = ref<number>(); // 供应商 ID
const paymentId = ref<number>(); // 当前付款单编号（编辑场景）
const open = ref<boolean>(false); // 弹窗是否打开
const selectedRows = ref<FinancePayableApi.FinancePayable[]>([]); // 选中的行
/** 已选中的应付单编号（用于回显勾选状态） */
const checkedIds = ref<number[]>([]);

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: usePayableGridFormSchema(),
  },
  gridOptions: {
    columns: usePayableGridColumns(),
    height: 500,
    keepSource: true,
    proxyConfig: {
      // 弹窗懒渲染，页面加载时不能自动查询，只在 openModal 里显式查询
      autoLoad: false,
      ajax: {
        query: async (_ctx, formValues) => {
          // 供应商已由付款单表单确定，此处直接使用弹窗打开时传入的供应商
          // 单号支持模糊查询
          const list = await getFinancePayableVerificationList({
            supplierId: supplierId.value as number,
            no: formValues.no,
            // 编辑场景：带上当前付款单编号，让已绑定的应付单也能出现在列表中
            paymentId: paymentId.value,
          });
          return {
            list,
            total: list.length,
          };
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

/** 打开弹窗 */
async function openModal(
  id?: number,
  selectedIds?: number[],
  currentPaymentId?: number,
) {
  // 重置数据
  supplierId.value = id;
  // 当前付款单编号（编辑场景），用于查询出已绑定的应付单
  paymentId.value = currentPaymentId;
  // 记录已选中的应付单编号，用于回显勾选状态
  checkedIds.value = selectedIds ? [...selectedIds] : [];
  selectedRows.value = [];
  open.value = true;
  // 弹窗内容懒渲染，表格挂载完成后再查询，保证打开即有数据
  await resetFormAndQuery(gridApi);
  // 查询完成后回显勾选状态
  await restoreChecked();
}

/** 确认选择应付单 */
function handleOk() {
  if (selectedRows.value.length === 0) {
    message.warning($t('erp.payment.message.pleaseSelectPayable'));
    return;
  }
  emit('success', selectedRows.value);
  open.value = false;
}

defineExpose({ open: openModal });
</script>

<template>
  <Modal
    class="!w-[70vw]"
    v-model:open="open"
    :title="$t('erp.payment.message.selectPayable')"
    :styles="{ body: { height: '560px', overflow: 'hidden' } }"
    force-render
    @ok="handleOk"
  >
    <Grid
      class="h-full"
      :table-title="$t('erp.payment.message.payableListTitle')"
    />
  </Modal>
</template>
