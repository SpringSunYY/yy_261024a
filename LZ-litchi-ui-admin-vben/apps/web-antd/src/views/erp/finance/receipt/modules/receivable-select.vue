<script lang="ts" setup>
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { ref } from 'vue';

import { message, Modal } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getFinanceReceivableVerificationList } from '#/api/erp/finance/receivable';
import { $t } from '#/locales';

import { resetFormAndQuery } from '../../components/grid-query';
import { useReceivableGridFormSchema } from '../data';
import {useReceivableGridColumns} from "#/views/erp/finance/receivable/data";

const emit = defineEmits<{
  success: [rows: FinanceReceivableApi.FinanceReceivable[]];
}>();

const customerId = ref<number>(); // 客户 ID
const receiptId = ref<number>(); // 当前收款单编号（编辑场景）
const open = ref<boolean>(false); // 弹窗是否打开
const selectedRows = ref<FinanceReceivableApi.FinanceReceivable[]>([]); // 选中的行
/** 已选中的应收单编号（用于回显勾选状态） */
const checkedIds = ref<number[]>([]);

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useReceivableGridFormSchema(),
  },
  gridOptions: {
    columns: useReceivableGridColumns(),
    height: 500,
    keepSource: true,
    proxyConfig: {
      // 弹窗懒渲染，页面加载时不能自动查询，只在 openModal 里显式查询
      autoLoad: false,
      ajax: {
        query: async (_ctx, formValues) => {
          // 客户已由收款单表单确定，此处直接使用弹窗打开时传入的客户
          // 单号支持模糊查询
          const list = await getFinanceReceivableVerificationList({
            customerId: customerId.value as number,
            no: formValues.no,
            // 编辑场景：带上当前收款单编号，让已绑定的应收单也能出现在列表中
            receiptId: receiptId.value,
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

/** 打开弹窗 */
async function openModal(
  id?: number,
  selectedIds?: number[],
  currentReceiptId?: number,
) {
  // 重置数据
  customerId.value = id;
  // 当前收款单编号（编辑场景），用于查询出已绑定的应收单
  receiptId.value = currentReceiptId;
  // 记录已选中的应收单编号，用于回显勾选状态
  checkedIds.value = selectedIds ? [...selectedIds] : [];
  selectedRows.value = [];
  open.value = true;
  // 弹窗内容懒渲染，表格挂载完成后再查询，保证打开即有数据
  await resetFormAndQuery(gridApi);
  // 查询完成后回显勾选状态
  await restoreChecked();
}

/** 确认选择应收单 */
function handleOk() {
  if (selectedRows.value.length === 0) {
    message.warning($t('erp.receipt.message.pleaseSelectReceivable'));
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
    :title="$t('erp.receipt.message.selectReceivable')"
    :styles="{ body: { height: '560px', overflow: 'hidden' } }"
    force-render
    @ok="handleOk"
  >
    <Grid
      class="h-full"
      :table-title="$t('erp.receipt.message.receivableListTitle')"
    />
  </Modal>
</template>
