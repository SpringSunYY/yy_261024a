import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { formatDateTime, formateToYuan } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    { field: 'no', label: $t('erp.payment.field.no') },
    {
      field: 'paymentTime',
      label: $t('erp.payment.field.paymentTime'),
      content: (row) => formatDateTime(row?.paymentTime) as string,
    },
    { field: 'supplierName', label: $t('erp.payment.field.supplierIdName') },
    { field: 'accountName', label: $t('erp.payment.field.accountIdName') },
    {
      field: 'financeUserName',
      label: $t('erp.payment.field.financeUserIdName'),
    },
    {
      field: 'totalPrice',
      label: $t('erp.payment.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t) as string,
    },
    {
      field: 'discountPrice',
      label: $t('erp.payment.field.discountPrice'),
      content: (row) => formateToYuan(row?.discountPrice, $t) as string,
    },
    {
      field: 'paymentPrice',
      label: $t('erp.payment.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t) as string,
    },
    {
      field: 'status',
      label: $t('erp.payment.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'remark',
      label: $t('erp.payment.field.remark'),
      span: 2,
    },
  ];
}
