import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { formatDateTime, formateToYuan } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.receipt.field.no') },
    {
      field: 'receiptTime',
      label: $t('erp.receipt.field.receiptTime'),
      content: (row) => formatDateTime(row?.receiptTime) as string,
    },
    { field: 'customerName', label: $t('erp.receipt.field.customerIdName') },
    {
      field: 'accountName',
      label: $t('erp.receipt.field.accountIdName'),
    },
    {
      field: 'financeUserName',
      label: $t('erp.receipt.field.financeUserIdName'),
    },
    {
      field: 'totalPrice',
      label: $t('erp.receipt.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'discountPrice',
      label: $t('erp.receipt.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'receiptPrice',
      label: $t('erp.receipt.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.receipt.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.receipt.field.remark'),
      span: 2,
    },
  ];
}
