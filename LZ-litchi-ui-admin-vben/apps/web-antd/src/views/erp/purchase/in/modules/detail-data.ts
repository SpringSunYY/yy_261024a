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
    { field: 'no', label: $t('erp.purchaseIn.field.no') },
    {
      field: 'inTime',
      label: $t('erp.purchaseIn.field.inTime'),
      content: (row) => formatDateTime(row?.inTime) as string,
    },
    { field: 'supplierName', label: $t('erp.purchaseIn.field.supplierIdName') },
    {
      field: 'totalCount',
      label: $t('erp.purchaseIn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.purchaseIn.field.totalProductPrice'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t) as string,
    },
    {
      field: 'taxPrice',
      label: $t('erp.purchaseIn.field.taxPrice'),
      content: (row) => formateToYuan(row?.taxPrice, $t) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.purchaseIn.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.purchaseIn.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.purchaseIn.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseIn.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'paymentPrice',
      label: $t('erp.purchaseIn.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t) as string,
    },
    {
      field: 'unPaymentPrice',
      label: $t('erp.purchaseIn.field.unPaymentPrice'),
      content: (row) => formateToYuan(row?.unPaymentPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.purchaseIn.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
      span: 3,
    },
    {
      field: 'remark',
      label: $t('erp.purchaseIn.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseIn.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.purchaseIn.field.productName'),
      dataIndex: 'productName',
      align: 'center',
      key: 'productName',
    },
    {
      title: $t('erp.purchaseIn.field.barCode'),
      dataIndex: 'productBarCode',
      align: 'center',
      key: 'productBarCode',
    },
    {
      title: $t('erp.purchaseIn.field.unitName'),
      dataIndex: 'productUnitName',
      align: 'center',
      key: 'productUnitName',
    },
    {
      title: $t('erp.purchaseIn.field.stock'),
      dataIndex: 'stockCount',
      align: 'center',
      key: 'stockCount',
    },
    {
      title: $t('erp.purchaseIn.field.count'),
      dataIndex: 'count',
      align: 'center',
      key: 'count',
    },
    {
      title: $t('erp.purchaseIn.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseIn.field.taxPercent'),
      dataIndex: 'taxPercent',
      align: 'center',
      key: 'taxPercent',
    },
    {
      title: $t('erp.purchaseIn.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseIn.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseIn.field.remark'),
      dataIndex: 'remark',
      align: 'center',
      key: 'remark',
    },
  ];
}

/** 表格列的配置 */
export function usePurchaseInDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseIn.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.purchaseIn.field.inTime'),
      dataIndex: 'inTime',
      key: 'inTime',
      customRender: ({ value }: { value: string }) =>
        formatDateTime(value) as string,
      align: 'center',
    },
    {
      title: $t('erp.purchaseIn.field.supplierIdName'),
      dataIndex: 'supplierName',
      key: 'supplierName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseIn.field.totalPrice'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.purchaseIn.field.auditStatus'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
  ];
}
