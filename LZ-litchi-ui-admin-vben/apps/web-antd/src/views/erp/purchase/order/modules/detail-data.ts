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
    { field: 'no', label: $t('erp.purchaseOrder.field.no') },
    {
      field: 'orderTime',
      label: $t('erp.purchaseOrder.field.orderTime'),
      content: (row) => formatDateTime(row?.orderTime) as string,
    },
    {
      field: 'saleOrderNo',
      label: $t('erp.purchaseOrder.field.saleOrderNo'),
    },
    {
      field: 'supplierName',
      label: $t('erp.purchaseOrder.field.supplierIdName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.purchaseOrder.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalProductPrice',
      label: $t('erp.purchaseOrder.field.totalProductPrice'),
      content: (row) => formateToYuan(row?.totalProductPrice, $t),
    },
    {
      field: 'discountPercent',
      label: $t('erp.purchaseOrder.field.discountPercent'),
      content: (row) => String(row?.discountPercent ?? ''),
    },
    {
      field: 'discountPrice',
      label: $t('erp.purchaseOrder.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t),
    },
    {
      field: 'depositPrice',
      label: $t('erp.purchaseOrder.field.depositPrice'),
      content: (row) => formateToYuan(row?.depositPrice, $t),
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseOrder.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t),
    },
    {
      field: 'paymentPrice',
      label: $t('erp.purchaseOrder.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t),
    },
    {
      field: 'unPaymentPrice',
      label: $t('erp.purchaseOrder.field.unPaymentPrice'),
      content: (row) => formateToYuan(row?.unPaymentPrice, $t),
    },
    {
      field: 'status',
      label: $t('erp.purchaseOrder.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.purchaseOrder.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseOrder.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.purchaseOrder.field.productIdName'),
      dataIndex: 'productName',
      key: 'productName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.barCode'),
      dataIndex: 'productBarCode',
      key: 'productBarCode',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.unitName'),
      dataIndex: 'productUnitName',
      key: 'productUnitName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.stock'),
      dataIndex: 'stockCount',
      key: 'stockCount',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseOrder.field.taxPercent'),
      dataIndex: 'taxPercent',
      key: 'taxPercent',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.taxPrice'),
      dataIndex: 'taxPrice',
      key: 'taxPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
    },
    {
      title: $t('erp.purchaseOrder.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.remark'),
      dataIndex: 'remark',
      key: 'remark',
      align: 'center',
    },
  ];
}

/** 详情基本信息的配置 */
export function usePurchaseOrderDetailInfoSummarySchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.purchaseOrder.field.no') },
    {
      field: 'orderTime',
      label: $t('erp.purchaseOrder.field.orderTime'),
      content: (row) => formatDateTime(row?.orderTime) as string,
    },
    {
      field: 'supplierName',
      label: $t('erp.purchaseOrder.field.supplierIdName'),
    },
    {
      field: 'totalCount',
      label: $t('erp.purchaseOrder.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalPrice',
      label: $t('erp.purchaseOrder.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t),
    },
    {
      field: 'paymentPrice',
      label: $t('erp.purchaseOrder.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t),
    },
    {
      field: 'unPaymentPrice',
      label: $t('erp.purchaseOrder.field.unPaymentPrice'),
      content: (row) => formateToYuan(row?.unPaymentPrice, $t),
    },
    {
      field: 'status',
      label: $t('erp.purchaseOrder.field.auditStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
  ];
}

/** 表格列的配置 */
export function usePurchaseOrderDetailInfoSummaryItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.purchaseOrder.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.purchaseOrder.field.productIdName'),
      dataIndex: 'productName',
      key: 'productName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.barCode'),
      dataIndex: 'productBarCode',
      key: 'productBarCode',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.unitName'),
      dataIndex: 'productUnitName',
      key: 'productUnitName',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.purchaseOrder.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        formateToYuan(value, $t) as string,
    },
    {
      title: $t('erp.purchaseOrder.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
    },
  ];
}
