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
    { field: 'no', label: $t('erp.financeReceivable.field.no') },
    {
      field: 'customerName',
      label: $t('erp.financeReceivable.field.customerName'),
    },
    {
      field: 'bizType',
      label: $t('erp.financeReceivable.field.bizType'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE,
          value: row?.bizType,
        }),
    },
    { field: 'bizNo', label: $t('erp.financeReceivable.field.bizNo') },
    {
      field: 'receiptNo',
      label: $t('erp.financeReceivable.field.receiptNo'),
    },
    {
      field: 'isBind',
      label: $t('erp.financeReceivable.field.isBind'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isBind,
        }),
    },
    {
      field: 'receiptPrice',
      label: $t('erp.financeReceivable.field.receiptPrice'),
      content: (row) => formateToYuan(row?.receiptPrice, $t) as string,
    },
    {
      field: 'actualPrice',
      label: $t('erp.financeReceivable.field.actualPrice'),
      content: (row) => formateToYuan(row?.actualPrice, $t) as string,
    },
    {
      field: 'type',
      label: $t('erp.financeReceivable.field.type'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_TYPE,
          value: row?.type,
        }),
    },
    {
      field: 'sourceType',
      label: $t('erp.financeReceivable.field.sourceType'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_SOURCE_TYPE,
          value: row?.sourceType,
        }),
    },
    {
      field: 'isVerification',
      label: $t('erp.financeReceivable.field.isVerification'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_WHETHER,
          value: row?.isVerification,
        }),
    },
    {
      field: 'status',
      label: $t('erp.financeReceivable.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
    },
    {
      field: 'createTime',
      label: $t('erp.financeReceivable.field.createTime'),
      content: (row) => formatDateTime(row?.createTime) as string,
      span: 4,
    },
    {
      field: 'remark',
      label: $t('erp.financeReceivable.field.remark'),
      span: 4,
    },
    {
      field: 'actualPriceRemark',
      label: $t('erp.financeReceivable.field.actualPriceRemark'),
      span: 4,
    },
  ];
}

/** 表格列的配置 */
export function useFinanceReceivableDetailInfoColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.financeReceivable.field.no'),
      dataIndex: 'no',
      key: 'no',
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.bizType'),
      dataIndex: 'bizType',
      key: 'bizType',
      align: 'center',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE,
          value,
        }),
    },
    {
      title: $t('erp.financeReceivable.field.bizNo'),
      dataIndex: 'bizNo',
      key: 'bizNo',
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.type'),
      dataIndex: 'type',
      key: 'type',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.ERP_FINANCE_TYPE, value }),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.actualPrice'),
      dataIndex: 'actualPrice',
      key: 'actualPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.receiptPrice'),
      dataIndex: 'receiptPrice',
      key: 'receiptPrice',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.receiptNo'),
      dataIndex: 'receiptNo',
      key: 'receiptNo',
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.isBind'),
      dataIndex: 'isBind',
      key: 'isBind',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_WHETHER, value }),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.isVerification'),
      dataIndex: 'isVerification',
      key: 'isVerification',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_WHETHER, value }),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.status'),
      dataIndex: 'status',
      key: 'status',
      customRender: ({ value }: { value: number }) =>
        h(I18nDictTag, { type: DICT_TYPE.COMMON_AUDIT_STATUS, value }),
      align: 'center',
    },
    {
      title: $t('erp.financeReceivable.field.actualPriceRemark'),
      dataIndex: 'actualPriceRemark',
      key: 'actualPriceRemark',
      align: 'center',
      ellipsis: true,
    },
  ];
}
