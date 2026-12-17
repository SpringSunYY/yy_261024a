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
    { field: 'no', label: $t('erp.financePayable.field.no') },
    {
      field: 'supplierName',
      label: $t('erp.financePayable.field.supplierName'),
    },
    {
      field: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE,
          value: row?.bizType,
        }),
    },
    { field: 'bizNo', label: $t('erp.financePayable.field.bizNo') },
    {
      field: 'paymentNo',
      label: $t('erp.financePayable.field.paymentNo'),
    },
    {
      field: 'isBind',
      label: $t('erp.financePayable.field.isBind'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isBind,
        }),
    },
    {
      field: 'paymentPrice',
      label: $t('erp.financePayable.field.paymentPrice'),
      content: (row) => formateToYuan(row?.paymentPrice, $t) as string,
    },
    {
      field: 'actualPrice',
      label: $t('erp.financePayable.field.actualPrice'),
      content: (row) => formateToYuan(row?.actualPrice, $t) as string,
    },
    {
      field: 'type',
      label: $t('erp.financePayable.field.type'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_TYPE,
          value: row?.type,
        }),
    },
    {
      field: 'isVerification',
      label: $t('erp.financePayable.field.isVerification'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isVerification,
        }),
    },
    {
      field: 'status',
      label: $t('erp.financePayable.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'createTime',
      label: $t('erp.financePayable.field.createTime'),
      content: (row) => formatDateTime(row?.createTime) as string,
    },
    {
      field: 'remark',
      label: $t('erp.financePayable.field.remark'),
      span: 4,
    },
    {
      field: 'actualPriceRemark',
      label: $t('erp.financePayable.field.actualPriceRemark'),
      span: 4,
    },
  ];
}

/** 表格列的配置 */
export function useFinancePayableDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.financePayable.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.bizType'),
      dataIndex: 'bizType',
      key: 'bizType',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE, value }),
    },
    {
      title: $t('erp.financePayable.field.bizNo'),
      dataIndex: 'bizNo',
      key: 'bizNo',
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.type'),
      dataIndex: 'type',
      key: 'type',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.ERP_FINANCE_TYPE, value }),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.actualPrice'),
      dataIndex: 'actualPrice',
      key: 'actualPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.paymentPrice'),
      dataIndex: 'paymentPrice',
      key: 'paymentPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.paymentNo'),
      dataIndex: 'paymentNo',
      key: 'paymentNo',
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.isBind'),
      dataIndex: 'isBind',
      key: 'isBind',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_WHETHER, value }),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.isVerification'),
      dataIndex: 'isVerification',
      key: 'isVerification',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_WHETHER, value }),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.status'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
    {
      title: $t('erp.financePayable.field.actualPriceRemark'),
      dataIndex: 'actualPriceRemark',
      key: 'actualPriceRemark',
      align: 'center',
      ellipsis: true,
    },
  ];
}
