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
    { field: 'no', label: $t('erp.saleReturn.field.no') },
    {
      field: 'returnTime',
      label: $t('erp.saleReturn.field.returnTime'),
      content: (row) => formatDateTime(row?.returnTime) as string,
    },
    { field: 'customerName', label: $t('erp.saleReturn.field.customerName') },
    {
      field: 'saleUserName',
      label: $t('erp.saleReturn.field.saleUserName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.saleReturn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalTaxPrice',
      label: $t('erp.saleReturn.field.totalTaxPrice'),
      content: (row) => formateToYuan(row?.totalTaxPrice, $t) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.saleReturn.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.saleReturn.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.saleReturn.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.saleReturn.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'refundPrice',
      label: $t('erp.saleReturn.field.refundPrice'),
      content: (row) => formateToYuan(row?.refundPrice, $t) as string,
    },
    {
      field: 'unRefundPrice',
      label: $t('erp.saleReturn.field.unRefundPrice'),
      content: (row) => formateToYuan(row?.unRefundPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.saleReturn.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.saleReturn.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleReturn.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.saleReturn.field.productName'),
      dataIndex: 'productName',
      align: 'center',
      key: 'productName',
    },
    {
      title: $t('erp.saleReturn.field.barCode'),
      dataIndex: 'productBarCode',
      align: 'center',
      key: 'productBarCode',
    },
    {
      title: $t('erp.saleReturn.field.unitName'),
      dataIndex: 'productUnitName',
      align: 'center',
      key: 'productUnitName',
    },
    {
      title: $t('erp.saleReturn.field.stock'),
      dataIndex: 'stockCount',
      align: 'center',
      key: 'stockCount',
    },
    {
      title: $t('erp.saleReturn.field.count'),
      dataIndex: 'count',
      align: 'center',
      key: 'count',
    },
    {
      title: $t('erp.saleReturn.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleReturn.field.taxPercent'),
      dataIndex: 'taxPercent',
      align: 'center',
      key: 'taxPercent',
    },
    {
      title: $t('erp.saleReturn.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleReturn.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.saleReturn.field.remark'),
      dataIndex: 'remark',
      align: 'center',
      key: 'remark',
    },
  ];
}

/** 表格列的配置 */
export function useSaleReturnDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.saleReturn.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.saleReturn.field.returnTime'),
      dataIndex: 'returnTime',
      key: 'returnTime',
      customRender: ({ value }: { value: string }) =>
        formatDateTime(value) as string,
      align: 'center',
    },
    {
      title: $t('erp.saleReturn.field.customerName'),
      dataIndex: 'customerName',
      key: 'customerName',
      align: 'center',
    },
    {
      title: $t('erp.saleReturn.field.totalCount'),
      dataIndex: 'totalCount',
      key: 'totalCount',
      align: 'center',
    },
    {
      title: $t('erp.saleReturn.field.totalPrice'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.saleReturn.field.auditStatus'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
  ];
}
