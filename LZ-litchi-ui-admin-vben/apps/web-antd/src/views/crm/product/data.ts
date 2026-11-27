import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { DescriptionItemSchema } from '#/components/description';

import { h } from 'vue';

import { erpPriceInputFormatter } from '@vben/utils';

import I18nDictTag from '#/components/i18n/i18n-dict-tag/i18n-dict-tag.vue';
import { $t } from '#/locales';
import { DICT_TYPE } from '#/utils';

/** 详情页的字段 */
export function useDetailSchema(): DescriptionItemSchema[] {
  return [
    {
      field: 'categoryName',
      label: $t('crm.product.field.categoryName'),
    },
    {
      field: 'unit',
      label: $t('crm.product.field.unit'),
      content: (data) =>
        h(I18nDictTag, { type: DICT_TYPE.CRM_PRODUCT_UNIT, value: data?.unit }),
    },
    {
      field: 'price',
      label: $t('crm.product.field.price'),
      content: (data) => erpPriceInputFormatter(data.price),
    },
    {
      field: 'no',
      label: $t('crm.product.field.no'),
    },
  ];
}

/** 详情页的基础字段 */
export function useDetailBaseSchema(): DescriptionItemSchema[] {
  return [
    {
      field: 'name',
      label: $t('crm.product.field.name'),
    },
    {
      field: 'no',
      label: $t('crm.product.field.no'),
    },
    {
      field: 'price',
      label: $t('crm.product.field.priceUnit'),
      content: (data) => erpPriceInputFormatter(data.price),
    },
    {
      field: 'description',
      label: $t('crm.product.field.description'),
    },
    {
      field: 'categoryName',
      label: $t('crm.product.field.categoryName'),
    },
    {
      field: 'status',
      label: $t('crm.product.field.status'),
      content: (data) =>
        h(I18nDictTag, {
          type: DICT_TYPE.CRM_PRODUCT_STATUS,
          value: data?.status,
        }),
    },
    {
      field: 'unit',
      label: $t('crm.product.field.unit'),
      content: (data) =>
        h(I18nDictTag, { type: DICT_TYPE.CRM_PRODUCT_UNIT, value: data?.unit }),
    },
  ];
}

/** 详情列表的字段 */
export function useDetailListColumns(
  showBussinePrice: boolean,
): VxeTableGridOptions['columns'] {
  return [
    {
      field: 'productName',
      title: $t('crm.product.field.name'),
    },
    {
      field: 'productNo',
      title: $t('crm.product.productTable.productNo'),
    },
    {
      field: 'productUnit',
      title: $t('crm.product.productTable.productUnit'),
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.CRM_PRODUCT_UNIT },
      },
    },
    {
      field: 'productPrice',
      title: $t('crm.product.productTable.productPrice'),
      formatter: 'formatAmount2',
    },
    {
      field: 'businessPrice',
      title: $t('crm.business.field.totalPrice'),
      formatter: 'formatAmount2',
      visible: showBussinePrice,
    },
    {
      field: 'count',
      title: $t('crm.product.productTable.count'),
      formatter: 'formatNumber',
    },
    {
      field: 'totalPrice',
      title: $t('crm.product.productTable.totalPrice'),
      formatter: 'formatAmount2',
    },
  ];
}

/**
 * 详情列表的字段（合同场景）
 *
 * <p>合同产品已改用 ERP 产品（erp_product），并共用 ERP 销售订单项（erp_sale_order_items），
 * 因此字段与 CRM 产品不同：产品条码、单位名称、税率、税额等。
 */
export function useContractDetailListColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      field: 'productName',
      title: $t('erp.saleOrder.field.productIdName'),
    },
    {
      field: 'productBarCode',
      title: $t('erp.saleOrder.field.barCode'),
    },
    {
      field: 'productUnitName',
      title: $t('erp.saleOrder.field.unitName'),
    },
    {
      field: 'productPrice',
      title: $t('erp.saleOrder.field.productPrice'),
      formatter: 'formatAmount2',
    },
    {
      field: 'count',
      title: $t('erp.saleOrder.field.count'),
      formatter: 'formatNumber',
    },
    {
      field: 'taxPercent',
      title: $t('erp.saleOrder.field.taxPercent'),
      formatter: 'formatAmount2',
    },
    {
      field: 'taxPrice',
      title: $t('erp.saleOrder.field.taxPrice'),
      formatter: 'formatAmount2',
    },
    {
      field: 'totalPrice',
      title: $t('erp.saleOrder.field.taxAmountTotal'),
      formatter: 'formatAmount2',
    },
  ];
}

/** 代码生成表格列定义 */
export function useProductEditTableColumns(): VxeTableGridOptions['columns'] {
  return [
    { type: 'seq', title: $t('crm.product.productTable.seq'), minWidth: 50 },
    {
      field: 'productId',
      title: $t('crm.product.productTable.productId'),
      minWidth: 100,
      slots: { default: 'productId' },
    },
    {
      field: 'productNo',
      title: $t('crm.product.productTable.productNo'),
      minWidth: 150,
    },
    {
      field: 'productUnitName',
      title: $t('crm.product.productTable.productUnit'),
      minWidth: 100,
    },
    {
      field: 'productPrice',
      title: $t('crm.product.productTable.productPrice'),
      minWidth: 100,
      formatter: 'formatAmount2',
    },
    {
      field: 'sellingPrice',
      title: $t('crm.product.productTable.sellingPrice'),
      minWidth: 100,
      slots: { default: 'sellingPrice' },
    },
    {
      field: 'count',
      title: $t('crm.product.productTable.count'),
      minWidth: 100,
      slots: { default: 'count' },
    },
    {
      field: 'totalPrice',
      title: $t('crm.product.productTable.totalPrice'),
      minWidth: 100,
      formatter: 'formatAmount2',
    },
    {
      title: $t('common.operation'),
      width: 80,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}
