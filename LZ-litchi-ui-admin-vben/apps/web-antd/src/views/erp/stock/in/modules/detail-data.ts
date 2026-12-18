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
    { field: 'no', label: $t('erp.stockIn.field.no') },
    {
      field: 'inTime',
      label: $t('erp.stockIn.field.inTime'),
      content: (row) => formatDateTime(row?.inTime) as string,
    },
    { field: 'supplierName', label: $t('erp.stockIn.field.supplierIdName') },
    {
      field: 'totalCount',
      label: $t('erp.stockIn.field.totalCount'),
      content: (row) => String(row?.totalCount ?? ''),
    },
    {
      field: 'totalPrice',
      label: $t('erp.stockIn.field.totalPrice'),
      content: (row) => formateToYuan(row?.totalPrice, $t),
    },
    {
      field: 'status',
      label: $t('erp.stockIn.field.status'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.COMMON_AUDIT_STATUS,
          value: row?.status,
        }),
      span: 3,
    },
    {
      field: 'remark',
      label: $t('erp.stockIn.field.remark'),
      span: 3,
    },
  ];
}

/** 表格列的配置 */
export function useDetailItemColumns(): TableColumnsType {
  return [
    {
      title: $t('erp.stockIn.field.seq'),
      key: 'seq',
      width: 60,
      align: 'center',
      // 序号由前端按行索引生成，后台不返回该字段
      customRender: ({ index }: { index: number }) => index + 1,
    },
    {
      title: $t('erp.stockIn.field.productName'),
      dataIndex: 'productName',
      key: 'productName',
      align: 'center',
    },
    {
      title: $t('erp.stockIn.field.barCode'),
      dataIndex: 'productBarCode',
      key: 'productBarCode',
      align: 'center',
    },
    {
      title: $t('erp.stockIn.field.unitName'),
      dataIndex: 'productUnitName',
      key: 'productUnitName',
      align: 'center',
    },
    {
      title: $t('erp.stockIn.field.stock'),
      dataIndex: 'stockCount',
      key: 'stockCount',
      align: 'center',
    },
    {
      title: $t('erp.stockIn.field.count'),
      dataIndex: 'count',
      key: 'count',
      align: 'center',
    },
    {
      title: $t('erp.stockIn.field.productPrice'),
      dataIndex: 'productPrice',
      key: 'productPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
    },
    {
      title: $t('erp.stockIn.field.productAmount'),
      dataIndex: 'totalPrice',
      key: 'totalPrice',
      align: 'center',
      customRender: ({ value }: { value: number }) => formateToYuan(value, $t),
    },
    {
      title: $t('erp.stockIn.field.remark'),
      dataIndex: 'remark',
      key: 'remark',
      align: 'center',
    },
  ];
}
