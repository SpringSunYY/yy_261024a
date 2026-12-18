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
    { field: 'no', label: $t('erp.purchaseReturn.field.no') },
    {
      field: 'returnTime',
      label: $t('erp.purchaseReturn.field.returnTime'),
      content: (row) => formatDateTime(row?.returnTime) as string,
    },
    {
      field: 'supplierName',
      label: $t('erp.purchaseReturn.field.supplierIdName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.purchaseReturn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalTaxPrice',
      label: $t('erp.purchaseReturn.field.totalTaxPrice'),
      content: (row) => formateToYuan(row?.totalTaxPrice, $t) as string,
    },
    {
      field: 'discountPercent',
      label: $t('erp.purchaseReturn.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.purchaseReturn.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'otherPrice',
      label: $t('erp.purchaseReturn.field.otherPrice'),
      content: (row) => formateToYuan(row?.otherPrice, $t) as string,
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseReturn.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'refundPrice',
      label: $t('erp.purchaseReturn.field.refundPrice'),
      content: (row) => formateToYuan(row?.refundPrice, $t) as string,
    },
    {
      field: 'unRefundPrice',
      label: $t('erp.purchaseReturn.field.unRefundPrice'),
      content: (row) => formateToYuan(row?.unRefundPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.purchaseReturn.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.purchaseReturn.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseReturn.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.purchaseReturn.field.productName'),
      dataIndex: 'productName',
      align: 'center',
      key: 'productName',
    },
    {
      title: $t('erp.purchaseReturn.field.barCode'),
      dataIndex: 'productBarCode',
      align: 'center',
      key: 'productBarCode',
    },
    {
      title: $t('erp.purchaseReturn.field.unitName'),
      dataIndex: 'productUnitName',
      align: 'center',
      key: 'productUnitName',
    },
    {
      title: $t('erp.purchaseReturn.field.stock'),
      dataIndex: 'stockCount',
      align: 'center',
      key: 'stockCount',
    },
    {
      title: $t('erp.purchaseReturn.field.count'),
      dataIndex: 'count',
      align: 'center',
      key: 'count',
    },
    {
      title: $t('erp.purchaseReturn.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseReturn.field.taxPercent'),
      dataIndex: 'taxPercent',
      align: 'center',
      key: 'taxPercent',
    },
    {
      title: $t('erp.purchaseReturn.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseReturn.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseReturn.field.remark'),
      dataIndex: 'remark',
      align: 'center',
      key: 'remark',
    },
  ];
}

/** 表格列的配置 */
export function usePurchaseReturnDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseReturn.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.purchaseReturn.field.returnTime'),
      dataIndex: 'returnTime',
      key: 'returnTime',
      customRender: ({ value }: { value: string }) =>
        formatDateTime(value) as string,
      align: 'center',
    },
    {
      title: $t('erp.purchaseReturn.field.supplierIdName'),
      dataIndex: 'supplierName',
      key: 'supplierName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseReturn.field.totalPrice'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.purchaseReturn.field.auditStatus'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
  ];
}
