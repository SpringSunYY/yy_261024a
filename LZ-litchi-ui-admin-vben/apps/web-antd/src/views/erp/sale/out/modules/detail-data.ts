import type { TableColumnsType } from 'ant-design-vue';

import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { formatDateTime, formateToYuan } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.saleOut.field.no') },
    {
      field: 'outTime',
      label: $t('erp.saleOut.field.outTime'),
      content: (row) => formatDateTime(row?.outTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleOut.field.customerName') },
    {
      field: 'saleUserName',
      label: $t('erp.saleOut.field.saleUserName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.saleOut.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.saleOut.field.totalProductPrice'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t) as string,
    },
    {
      field: 'totalTaxPrice',
      label: $t('erp.saleOut.field.totalTaxPrice'),
      content: (row) => formateToYuan(row?.totalTaxPrice, $t) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.saleOut.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.saleOut.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.saleOut.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.saleOut.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'receiptPrice',
      label: $t('erp.saleOut.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t) as string,
    },
    {
      field: 'unReceiptPrice',
      label: $t('erp.saleOut.field.unReceiptPrice'),
      content: (row) => formateToYuan(row?.unReceiptPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.saleOut.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
      span: 3,
    },
    {
      field: 'remark',
      label: $t('erp.saleOut.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleOut.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.saleOut.field.productName'),
      dataIndex: 'productName',
      align: 'center',
      key: 'productName',
    },
    {
      title: $t('erp.saleOut.field.barCode'),
      dataIndex: 'productBarCode',
      align: 'center',
      key: 'productBarCode',
    },
    {
      title: $t('erp.saleOut.field.unitName'),
      dataIndex: 'productUnitName',
      align: 'center',
      key: 'productUnitName',
    },
    {
      title: $t('erp.saleOut.field.stock'),
      dataIndex: 'stockCount',
      align: 'center',
      key: 'stockCount',
    },
    {
      title: $t('erp.saleOut.field.count'),
      dataIndex: 'count',
      align: 'center',
      key: 'count',
    },
    {
      title: $t('erp.saleOut.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleOut.field.taxPercent'),
      dataIndex: 'taxPercent',
      align: 'center',
      key: 'taxPercent',
    },
    {
      title: $t('erp.saleOut.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleOut.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleOut.field.remark'),
      dataIndex: 'remark',
      align: 'center',
      key: 'remark',
    },
  ];
}

/** 表格列的配置 */
export function useSaleOutDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleOut.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.outTime'),
      dataIndex: 'outTime',
      key: 'outTime',
      customRender: ({ value }: { value: string }) =>
        formatDateTime(value) as string,
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.customerName'),
      dataIndex: 'customerName',
      key: 'customerName',
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.totalCount'),
      dataIndex: 'totalCount',
      key: 'totalCount',
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.totalPrice'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.receiptPrice'),
      dataIndex: 'receiptPrice',
      key: 'receiptPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.unReceiptPrice'),
      dataIndex: 'unReceiptPrice',
      key: 'unReceiptPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.saleOut.field.auditStatus'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
  ];
}
