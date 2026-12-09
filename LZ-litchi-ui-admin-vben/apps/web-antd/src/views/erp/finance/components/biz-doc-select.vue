<script lang="ts" setup>
import type { BizSide } from './biz-doc';

/**
 * 业务单据选择弹窗（应付单 / 应收单共用）
 *
 * 与 SearchSelect 的区别：
 * - SearchSelect：下拉单选，只能看到少量信息
 * - 本组件：弹窗 + 表格单选，可以看到单据的完整信息（单号、时间、往来单位、金额等），
 *   选中后把整张单据回传给父组件，由父组件带出金额、供应商 / 客户等信息。
 *
 * 业务类型分为两套独立字典，含义不同，不要混用：
 * - 付款侧 `erp_finance_payment_biz_type`：1 采购订单、2 采购入库、3 采购退货
 * - 收款侧 `erp_finance_receipt_biz_type`：1 销售订单、2 销售出库、3 销售退货
 */
import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';

import { computed, ref, watch } from 'vue';

import { IconifyIcon } from '@vben/icons';

import { Input, message, Modal } from 'ant-design-vue';

import { useVbenVxeGrid } from '#/adapter/vxe-table';
import { getPurchaseInPage } from '#/api/erp/purchase/in';
import { getPurchaseOrderPage } from '#/api/erp/purchase/order';
import { getPurchaseReturnPage } from '#/api/erp/purchase/return';
import { getSaleOrderPage } from '#/api/erp/sale/order';
import { getSaleOutPage } from '#/api/erp/sale/out';
import { getSaleReturnPage } from '#/api/erp/sale/return';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';
import {
  ErpFinancePaymentBizType,
  ErpFinanceReceiptBizType,
} from '#/utils/constants/erp';

import { normalizeBizType } from './biz-doc';
import { resetFormAndQuery, waitGridMounted } from './grid-query';

const props = defineProps<{
  /** 业务类型（对应侧的字典值） */
  bizType?: number | string;
  /** 客户编号（收款侧）：只查询该客户的业务单据 */
  customerId?: number;
  /** 是否禁用 */
  disabled?: boolean;
  /** 业务侧：payment（应付单）/ receipt（应收单） */
  side: BizSide;
  /** 供应商编号（付款侧）：只查询该供应商的业务单据 */
  supplierId?: number;
  /** 已选中的单据编号（回显用） */
  value?: string;
}>();

const emit = defineEmits<{
  /** 选中单据后触发，value 为该单据的完整数据 */
  change: [row: any];
}>();

const open = ref<boolean>(false);
const selectedRow = ref<any>();

/**
 * 业务类型（归一化为数字）
 *
 * 表单里的 I18nSelect 回传的值可能是字符串（antd Select 的 value 是字符串），
 * 而下面的 switch 用的是严格比较，必须先转成数字，否则会全部落空。
 */
const bizType = computed(() => normalizeBizType(props.bizType));

/**
 * 往来单位编号（供应商 / 客户）
 *
 * 必须在选择往来单位之后才能查业务单据，
 * 否则会把其它供应商 / 客户的单据也列出来，容易选错。
 */
const partnerId = computed(() =>
  props.side === 'payment' ? props.supplierId : props.customerId,
);

/** 往来单位在分页接口中的参数名 */
const partnerKey = computed(() =>
  props.side === 'payment' ? 'supplierId' : 'customerId',
);

/** 查询接口 */
async function queryBizPage(params: any) {
  // 带上往来单位编号，后端按供应商 / 客户过滤
  const queryParams = {
    ...params,
    ...(partnerId.value ? { [partnerKey.value]: partnerId.value } : {}),
  };
  // 付款侧：采购订单 / 采购入库 / 采购退货
  if (props.side === 'payment') {
    switch (bizType.value) {
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_1: {
        return await getPurchaseOrderPage(queryParams);
      }
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2: {
        return await getPurchaseInPage(queryParams);
      }
      case ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3: {
        return await getPurchaseReturnPage(queryParams);
      }
      default: {
        return { list: [], total: 0 };
      }
    }
  }
  // 收款侧：销售订单 / 销售出库 / 销售退货
  switch (bizType.value) {
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1: {
      return await getSaleOrderPage(queryParams);
    }
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2: {
      return await getSaleOutPage(queryParams);
    }
    case ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3: {
      return await getSaleReturnPage(queryParams);
    }
    default: {
      return { list: [], total: 0 };
    }
  }
}

/** 时间字段：按业务侧 + 业务类型动态选择 */
const timeFieldMap: Record<BizSide, Record<number, string>> = {
  payment: {
    [ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_1]: 'orderTime',
    [ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_2]: 'inTime',
    [ErpFinancePaymentBizType.PAYMENT_BIZ_TYPE_3]: 'returnTime',
  },
  receipt: {
    [ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_1]: 'orderTime',
    [ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_2]: 'outTime',
    [ErpFinanceReceiptBizType.RECEIPT_BIZ_TYPE_3]: 'returnTime',
  },
};

/** 表格列：按业务侧动态生成 */
const columns = computed(() => {
  const isPayment = props.side === 'payment';
  const partnerColumn = isPayment
    ? {
        field: 'supplierName',
        title: $t('erp.financePayable.field.supplierName'),
        minWidth: 140,
      }
    : {
        field: 'customerName',
        title: $t('erp.financeReceivable.field.customerName'),
        minWidth: 140,
      };
  const timeField = timeFieldMap[props.side][bizType.value as number];
  const timeColumn = timeField
    ? {
        field: timeField,
        title: $t('erp.financePayable.field.bizTime'),
        minWidth: 160,
        formatter: 'formatDate',
      }
    : null;
  // 未结算金额：退货单取「未退金额」，其余取「未付 / 未收金额」
  const isReturn = bizType.value === 3;
  const unsettledColumn = {
    field: isReturn
      ? 'unRefundPrice'
      : isPayment
        ? 'unPaymentPrice'
        : 'unReceiptPrice',
    title: isReturn
      ? $t('erp.financePayable.field.unRefundPrice')
      : isPayment
        ? $t('erp.financePayable.field.unPaymentPrice')
        : $t('erp.financeReceivable.field.unReceiptPrice'),
    minWidth: 120,
    formatter: 'formatAmount2',
  };
  return [
    { type: 'radio', width: 50, fixed: 'left' },
    {
      field: 'no',
      title: $t('erp.financePayable.field.bizNo'),
      minWidth: 200,
      fixed: 'left',
    },
    partnerColumn,
    ...(timeColumn ? [timeColumn] : []),
    {
      field: 'totalPrice',
      title: $t('erp.financePayable.field.totalPrice'),
      minWidth: 120,
      formatter: 'formatAmount2',
    },
    unsettledColumn,
    {
      field: 'status',
      title: $t('erp.financePayable.field.status'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
  ] as any;
});

/** 表格搜索表单 */
function useSearchSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'no',
      label: $t('erp.financePayable.field.bizNo'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.bizNo'),
        ]),
      },
    },
  ];
}

/** 表格配置 */
const [Grid, gridApi] = useVbenVxeGrid({
  formOptions: {
    schema: useSearchSchema(),
  },
  gridOptions: {
    // 注意：这里必须传数组本身，不能传 computed 引用。
    // use-vxe-grid 内部用 toRaw(gridOptions) 读取，而 toRaw 不会解包 computed，
    // 传引用会导致 vxe 拿到普通对象而不是数组，表格直接报错。
    // 列的动态更新见下方 watch，通过 gridApi.grid.reloadColumn 处理。
    columns: [],
    // 固定高度：height: 'auto' 会按内容自适应，数据少时表格被压得很矮
    height: 500,
    keepSource: true,
    proxyConfig: {
      // 弹窗懒渲染，页面加载时不能自动查询，只在 openModal 里显式查询
      autoLoad: false,
      ajax: {
        query: async ({ page }: any, formValues: any) => {
          return await queryBizPage({
            pageNo: page.currentPage,
            pageSize: page.pageSize,
            ...formValues,
          });
        },
      },
    },
    rowConfig: {
      keyField: 'id',
      isHover: true,
    },
    radioConfig: {
      trigger: 'row',
      highlight: true,
    },
    toolbarConfig: {
      refresh: true,
      search: true,
    },
  } as unknown as VxeTableGridOptions<any>,
  gridEvents: {
    radioChange: ({ row }: { row: any }) => {
      selectedRow.value = row;
    },
  },
});

/**
 * 业务侧 / 业务类型变化时，更新表格列
 *
 * 列必须通过 gridApi.grid.reloadColumn 刷新：
 * use-vxe-grid 内部读取 gridOptions 时用的是 toRaw，不会解包 computed，
 * 所以 gridOptions.columns 只能传普通数组，无法用响应式表达式驱动。
 */
async function reloadColumns() {
  // 表格尚未挂载时 reloadColumn 会抛错，等挂载后再执行
  if (typeof gridApi?.grid?.reloadColumn !== 'function') {
    return;
  }
  await gridApi.grid.reloadColumn(columns.value as any);
}

watch(() => [props.side, bizType.value], reloadColumns, { immediate: true });

/** 打开弹窗 */
async function openModal() {
  if (!bizType.value) {
    message.warning($t('erp.financePayable.message.pleaseSelectBizType'));
    return;
  }
  // 必须先选择供应商 / 客户，否则查出来的单据无法确定属于谁
  if (!partnerId.value) {
    message.warning(
      props.side === 'payment'
        ? $t('erp.financePayable.message.pleaseSelectSupplier')
        : $t('erp.financeReceivable.message.pleaseSelectCustomer'),
    );
    return;
  }
  selectedRow.value = undefined;
  open.value = true;
  // 弹窗内容懒渲染，表格挂载完成后再刷新列并查询，保证打开即有数据
  await waitGridMounted(gridApi);
  // 先刷列（reloadColumn 会清空数据），再查询
  await reloadColumns();
  await resetFormAndQuery(gridApi);
}

/** 确认选择 */
function handleOk() {
  if (!selectedRow.value) {
    message.warning($t('erp.financePayable.message.pleaseSelectBizDoc'));
    return;
  }
  emit('change', selectedRow.value);
  open.value = false;
}

defineExpose({ open: openModal });
</script>

<template>
  <div>
    <Input
      readonly
      :value="props.value"
      :disabled="props.disabled"
      :placeholder="$t('erp.financePayable.message.selectBizDoc')"
      @click="() => !props.disabled && openModal()"
    >
      <template #addonAfter>
        <IconifyIcon
          class="h-full w-6 cursor-pointer"
          icon="ant-design:search-outlined"
          :style="{ cursor: props.disabled ? 'not-allowed' : 'pointer' }"
          @click="() => !props.disabled && openModal()"
        />
      </template>
    </Input>
    <Modal
      class="!w-[70vw]"
      v-model:open="open"
      :title="$t('erp.financePayable.message.selectBizDocTitle')"
      :styles="{ body: { height: '560px', overflow: 'hidden' } }"
      force-render
      @ok="handleOk"
    >
      <Grid class="h-full" />
    </Modal>
  </div>
</template>
