import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情基本信息的配置 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    /** 出库状态 */
    {
      field: 'outStatus',
      label: $t('erp.saleOrderItems.field.outStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_OUT_STATUS,
          value: row?.outStatus,
        }),
    },
    /** 退货状态 */
    {
      field: 'returnStatus',
      label: $t('erp.saleOrderItems.field.returnStatus'),
      content: (row) =>
        h(I18nDictTag, {
          type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_RETURN_STATUS,
          value: row?.returnStatus,
        }),
    },
    /** CRM 合同号 */
    {
      field: 'crmContractNo',
      label: $t('erp.saleOrderItems.field.crmContractNo'),
    },
    /** 销售订单号 */
    {
      field: 'orderNo',
      label: $t('erp.saleOrderItems.field.orderNo'),
    },
    /** 产品名称 */
    {
      field: 'productName',
      label: $t('erp.saleOrderItems.field.productName'),
    },
    /** 产品条码 */
    {
      field: 'productBarCode',
      label: $t('erp.saleOrderItems.field.productBarCode'),
    },
    /** 产品单位名称 */
    {
      field: 'productUnitName',
      label: $t('erp.saleOrderItems.field.productUnitName'),
    },
    /** 数量 */
    {
      field: 'count',
      label: $t('erp.saleOrderItems.field.count'),
    },
    /** 备注 */
    {
      field: 'remark',
      label: $t('erp.saleOrderItems.field.remark'),
    },
    /** 销售出库数量 */
    {
      field: 'outCount',
      label: $t('erp.saleOrderItems.field.outCount'),
    },
    /** 销售退货数量 */
    {
      field: 'returnCount',
      label: $t('erp.saleOrderItems.field.returnCount'),
    },
    /** 创建时间 */
    {
      field: 'createTime',
      label: $t('erp.saleOrderItems.field.createTime'),
    },
  ];
}
