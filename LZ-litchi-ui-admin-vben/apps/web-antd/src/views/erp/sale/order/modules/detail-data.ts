import type { TableColumnsType } from 'ant-design-vue';

import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { formatDateTime, formateToYuan } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** CRM 合同详情 - 关联销售订单表格列的配置 */
export function useContractSaleOrderColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      field: 'no',
      title: $t('erp.saleOrder.field.no'),
      width: 200,
      fixed: 'left',
    },
    {
      field: 'productNames',
      title: $t('erp.saleOrder.field.productNames'),
      showOverflow: 'tooltip',
      minWidth: 120,
    },
    {
      field: 'customerName',
      title: $t('erp.saleOrder.field.customerName'),
      minWidth: 120,
    },
    {
      field: 'orderTime',
      title: $t('erp.saleOrder.field.orderTime'),
      width: 160,
      formatter: 'formatDate',
    },
    {
      field: 'creatorName',
      title: $t('erp.saleOrder.field.creatorName'),
      minWidth: 120,
    },
    {
      field: 'totalCount',
      title: $t('erp.saleOrder.field.totalCount'),
      formatter: 'formatAmount3',
      minWidth: 120,
    },
    {
      field: 'outCount',
      title: $t('erp.saleOrder.field.outCount'),
      formatter: 'formatAmount3',
      minWidth: 120,
    },
    {
      field: 'returnCount',
      title: $t('erp.saleOrder.field.returnCount'),
      formatter: 'formatAmount3',
      minWidth: 120,
    },
    {
      field: 'totalProductPrice',
      title: $t('erp.saleOrder.field.totalProductPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'totalPrice',
      title: $t('erp.saleOrder.field.totalPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'depositPrice',
      title: $t('erp.saleOrder.field.depositPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'status',
      title: $t('erp.saleOrder.field.auditStatus'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        // 合同与销售订单一体化，订单的审核状态即合同的审批状态
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
  ];
}

/** 详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.saleOrder.field.no') },
    {
      field: 'orderTime',
      label: $t('erp.saleOrder.field.orderTime'),
      content: (row) => formatDateTime(row?.orderTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleOrder.field.customerName') },
    {
      field: 'saleUserName',
      label: $t('erp.saleOrder.field.saleUserName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.saleOrder.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.saleOrder.field.totalProductPrice'),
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
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleOrder.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.saleOrder.field.productName'),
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
      title: $t('erp.saleOrder.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.outCount'),
      dataIndex: 'outCount',
      key: 'outCount',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.returnCount'),
      dataIndex: 'returnCount',
      key: 'returnCount',
      align: 'center',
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
}

/** 详情基本信息的配置 */
export function useSaleOrderDetailInfoSummarySchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.saleOrder.field.no') },
    {
      field: 'orderTime',
      label: $t('erp.saleOrder.field.orderTime'),
      content: (row) => formatDateTime(row?.orderTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleOrder.field.customerName') },
    {
      field: 'totalCount',
      label: $t('erp.saleOrder.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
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
  ];
}

/** 表格列的配置 */
export function useSaleOrderDetailInfoSummaryItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleOrder.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.saleOrder.field.productName'),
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
      title: $t('erp.saleOrder.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.saleOrder.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleOrder.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
    },
  ];
}
