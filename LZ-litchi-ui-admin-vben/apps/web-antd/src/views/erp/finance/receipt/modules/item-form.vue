<script lang="ts" setup>
import type { ErpFinanceReceiptApi } from '#/api/erp/finance/receipt';
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { computed, nextTick, ref, watch } from 'vue';

import { erpPriceInputFormatter } from '@vben/utils';

import { Input, message } from 'ant-design-vue';

import { TableAction, useVbenVxeGrid } from '#/adapter/vxe-table';
import { $t } from '#/locales';
import { useFormReceivableItemColumns } from '#/views/erp/finance/receivable/data';

import ReceivableSelect from './receivable-select.vue';

interface Props {
  receivables?: ErpFinanceReceiptApi.FinanceReceiptReceivable[];
  customerId?: number;
  /** 当前收款单编号（编辑场景），用于查询出已绑定的应收单 */
  receiptId?: number;
  disabled?: boolean;
  discountPrice?: number;
}

const props = withDefaults(defineProps<Props>(), {
  receivables: () => [],
  customerId: undefined,
  receiptId: undefined,
  disabled: false,
  discountPrice: 0,
});

const emit = defineEmits([
  'update:receivables',
  'update:total-price',
  'update:receipt-price',
]);

const tableData = ref<ErpFinanceReceiptApi.FinanceReceiptReceivable[]>([]); // 表格数据

/** 获取表格合计数据 */
const summaries = computed(() => {
  return {
    totalPrice: tableData.value.reduce(
      (sum, item) => sum + (item.totalPrice || 0),
      0,
    ),
  };
});

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  gridOptions: {
    columns: useFormReceivableItemColumns(props.disabled),
    data: tableData.value,
    minHeight: 300,
    autoResize: true,
    border: true,
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    pagerConfig: {
      enabled: false,
    },
    toolbarConfig: {
      enabled: false,
    },
  },
});

/**
 * 监听外部传入的应收单数据
 *
 * <p>只在「应收单集合发生变化」（增删）时整体重建表格数据，
 * 避免用户正在编辑的行被父组件回传的数据覆盖。
 */
watch(
  () => props.receivables,
  async (receivables) => {
    if (!receivables) {
      return;
    }
    const newIds = receivables.map((item) => item.id).join(',');
    const oldIds = tableData.value.map((item) => item.id).join(',');
    if (newIds === oldIds) {
      // 集合未变，只同步金额等可变字段，不重建表格（避免打断正在编辑的行）
      receivables.forEach((item) => {
        const exist = tableData.value.find((row) => row.id === item.id);
        if (exist) {
          // 「本次收款」= 应收单的实际应收金额，用户不可修改
          exist.receiptPrice = item.receiptPrice ?? exist.receiptPrice;
          exist.actualPrice = item.actualPrice ?? exist.actualPrice;
          exist.no = item.no ?? exist.no;
          exist.bizNo = item.bizNo ?? exist.bizNo;
          exist.remark = item.remark;
          exist.actualPriceRemark =
            item.actualPriceRemark ?? exist.actualPriceRemark;
        }
      });
      return;
    }
    tableData.value = [...receivables];
    await nextTick(); // 特殊：保证 gridApi 已经初始化
    await gridApi.grid.reloadData(tableData.value);
  },
  {
    immediate: true,
  },
);

/** 计算 totalPrice、receiptPrice 价格 */
watch(
  () => [tableData.value, props.discountPrice],
  () => {
    if (!tableData.value || tableData.value.length === 0) {
      return;
    }
    const totalPrice = tableData.value.reduce(
      (prev, curr) => prev + (curr.totalPrice || 0),
      0,
    );
    const finalReceiptPrice = totalPrice - (props.discountPrice || 0);
    // 通知父组件更新
    emit('update:total-price', totalPrice);
    emit('update:receipt-price', finalReceiptPrice);
  },
  { deep: true },
);

/** 添加应收单 */
const receivableSelectRef = ref();
function handleOpenReceivable() {
  // 必须先选择客户，才能选择应收单
  if (!props.customerId) {
    message.warning($t('erp.receipt.message.pleaseSelectCustomer'));
    return;
  }
  // 传入当前已选中的应收单，弹窗打开时回显勾选状态
  receivableSelectRef.value?.open(
    props.customerId,
    tableData.value.map((item) => item.id),
    props.receiptId,
  );
}

/**
 * 同步选中的应收单
 *
 * <p>弹窗返回的是「当前勾选的完整集合」（打开时会回显之前已选中的行），
 * 因此这里做的是全量同步，而不是追加：被取消勾选的行需要从表格中移除。
 */
async function handleAddReceivable(
  rows: FinanceReceivableApi.FinanceReceivable[],
) {
  const selectedIds = new Set(rows.map((row) => row.id));
  // 移除未被勾选的行
  tableData.value = tableData.value.filter((item) => selectedIds.has(item.id));
  rows.forEach((row) => {
    const exist = tableData.value.find((item) => item.id === row.id);
    if (exist) {
      // 已存在的行，只更新金额（备注保持用户填写的内容）
      exist.receiptPrice = row.receiptPrice ?? exist.receiptPrice;
      exist.actualPrice = row.actualPrice ?? exist.actualPrice;
      exist.totalPrice = row.actualPrice ?? exist.totalPrice;
      exist.no = row.no ?? exist.no;
      exist.bizType = row.bizType ?? exist.bizType;
      exist.bizNo = row.bizNo ?? exist.bizNo;
      exist.actualPriceRemark =
        row.actualPriceRemark ?? exist.actualPriceRemark;
      return;
    }
    tableData.value.push({
      id: row.id,
      no: row.no ?? '',
      bizType: row.bizType,
      bizNo: row.bizNo,
      // 应收单的应收金额（账单口径）
      receiptPrice: row.receiptPrice ?? 0,
      // 实际应收金额（已扣除订单定金抵扣部分）
      actualPrice: row.actualPrice ?? 0,
      // 本次收款 = 实际应收金额（不可修改）
      totalPrice: row.actualPrice ?? 0,
      remark: undefined,
      // 系统自动生成的说明（定金抵扣说明），只读展示
      actualPriceRemark: row.actualPriceRemark,
    });
  });
  // 注意：此处必须显式刷新表格，否则 VxeGrid 不会感知到行数变化
  await gridApi.grid?.reloadData(tableData.value);
  emit('update:receivables', [...tableData.value]);
}

/** 删除行 */
async function handleDelete(row: any) {
  const index = tableData.value.findIndex((item) => item.id === row.id);
  if (index !== -1) {
    tableData.value.splice(index, 1);
  }
  // 注意：此处必须显式刷新表格，否则 VxeGrid 不会感知到行数变化
  await gridApi.grid?.reloadData(tableData.value);
  // 通知父组件更新
  emit('update:receivables', [...tableData.value]);
}

/** 处理行数据变化 */
function handleRowChange(row: any) {
  const index = tableData.value.findIndex((item) => item.id === row.id);
  if (index === -1) {
    tableData.value.push(row);
  } else {
    tableData.value[index] = row;
  }
  emit('update:receivables', [...tableData.value]);
}

/** 表单校验 */
function validate() {
  // 检查是否有明细当前可以为空
  // if (tableData.value.length === 0) {
  //   throw new Error($t('erp.receipt.message.pleaseAddReceiptDetail'));
  // }
}

defineExpose({ validate });
</script>

<template>
  <div>
    <Grid class="w-full">
      <template #actualPrice="{ row }">
        <span>{{ erpPriceInputFormatter(row.actualPrice ?? 0) }}</span>
      </template>
      <template #remark="{ row }">
        <Input
          v-model:value="row.remark"
          :disabled="disabled"
          :placeholder="
            $t('ui.placeholder.input', [$t('erp.receipt.field.remark')])
          "
          @change="handleRowChange(row)"
        />
      </template>
      <template #actions="{ row }">
        <TableAction
          :actions="[
            {
              label: $t('common.delete'),
              type: 'link',
              danger: true,
              popConfirm: {
                title: $t('erp.receipt.message.confirmDeleteReceiptDetail'),
                confirm: handleDelete.bind(null, row),
              },
            },
          ]"
        />
      </template>

      <template #bottom>
        <div class="border-border bg-muted mt-2 rounded border p-2">
          <div class="text-muted-foreground flex justify-between text-sm">
            <span class="text-foreground font-medium">{{
              $t('erp.receipt.message.total')
            }}</span>
            <div class="flex space-x-4">
              <span>
                {{ $t('erp.receipt.message.totalReceipt') }}：{{
                  erpPriceInputFormatter(summaries.totalPrice)
                }}
              </span>
            </div>
          </div>
        </div>
        <TableAction
          v-if="!disabled"
          class="mt-2 flex justify-center"
          :actions="[
            {
              label: $t('erp.receipt.message.addReceivable'),
              type: 'default',
              onClick: handleOpenReceivable,
            },
          ]"
        />
      </template>
    </Grid>

    <!-- 应收单选择组件 -->
    <ReceivableSelect
      ref="receivableSelectRef"
      @success="handleAddReceivable"
    />
  </div>
</template>
