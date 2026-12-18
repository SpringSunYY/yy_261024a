import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SaleOrderItemsApi } from '#/api/erp/sale/oderItems';

import { $t } from '@vben/locales';

import {
  DICT_TYPE,
  ErpSaleOrderItemsOutStatus,
  getDictOptions,
  getRangePickerDefaultProps,
} from '#/utils';
/** 新增/修改的表单 */
export function useFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'id',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    /** 出库状态 */
    {
      fieldName: 'outStatus',
      label: $t('erp.saleOrderItems.field.outStatus'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(
          DICT_TYPE.ERP_SALE_ORDER_ITEMS_OUT_STATUS,
          'number',
        ),
        buttonStyle: 'solid',
        optionType: 'button',
      },
    },
    /** 退货状态 */
    {
      fieldName: 'returnStatus',
      label: $t('erp.saleOrderItems.field.returnStatus'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(
          DICT_TYPE.ERP_SALE_ORDER_ITEMS_RETURN_STATUS,
          'number',
        ),
        buttonStyle: 'solid',
        optionType: 'button',
      },
    },
    /** CRM 合同编号 */
    {
      fieldName: 'crmContractId',
      label: $t('erp.saleOrderItems.field.crmContractId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.crmContractId'),
        ]),
      },
    },
    /** 销售订单编号 */
    {
      fieldName: 'orderId',
      label: $t('erp.saleOrderItems.field.orderId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.orderId'),
        ]),
      },
    },
    /** 产品编号 */
    {
      fieldName: 'productId',
      label: $t('erp.saleOrderItems.field.productId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.productId'),
        ]),
      },
    },
    /** 产品单位单位 */
    {
      fieldName: 'productUnitId',
      label: $t('erp.saleOrderItems.field.productUnitId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.productUnitId'),
        ]),
      },
    },
    /** 数量 */
    {
      fieldName: 'count',
      label: $t('erp.saleOrderItems.field.count'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.count'),
        ]),
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.saleOrderItems.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.remark'),
        ]),
      },
    },
    /** 销售出库数量 */
    {
      fieldName: 'outCount',
      label: $t('erp.saleOrderItems.field.outCount'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.outCount'),
        ]),
      },
    },
    /** 销售退货数量 */
    {
      fieldName: 'returnCount',
      label: $t('erp.saleOrderItems.field.returnCount'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.returnCount'),
        ]),
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    /** 出库状态 */
    {
      fieldName: 'outStatus',
      label: $t('erp.saleOrderItems.field.outStatus'),
      component: 'I18nSelect',
      defaultValue: [
        ErpSaleOrderItemsOutStatus.OUT_STATUS_1,
        ErpSaleOrderItemsOutStatus.OUT_STATUS_2,
      ],
      componentProps: {
        allowClear: true,
        mode: 'multiple',
        options: getDictOptions(
          DICT_TYPE.ERP_SALE_ORDER_ITEMS_OUT_STATUS,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.saleOrderItems.field.outStatus'),
        ]),
      },
    },
    /** 退货状态 */
    {
      fieldName: 'returnStatus',
      label: $t('erp.saleOrderItems.field.returnStatus'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        mode: 'multiple',
        options: getDictOptions(
          DICT_TYPE.ERP_SALE_ORDER_ITEMS_RETURN_STATUS,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.saleOrderItems.field.returnStatus'),
        ]),
      },
    },
    /** CRM 合同编号 */
    {
      fieldName: 'crmContractId',
      label: $t('erp.saleOrderItems.field.crmContractId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.crmContractId'),
        ]),
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.saleOrderItems.field.remark'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.saleOrderItems.field.remark'),
        ]),
      },
    },
    /** 销售出库数量 */
    {
      fieldName: 'outCount',
      label: $t('erp.saleOrderItems.field.outCount'),
      component: 'NumberRange',
    },
    /** 销售退货数量 */
    {
      fieldName: 'returnCount',
      label: $t('erp.saleOrderItems.field.returnCount'),
      component: 'NumberRange',
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('erp.saleOrderItems.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<SaleOrderItemsApi.SaleOrderItems>['columns'] {
  return [
    /** 编号 */
    {
      field: 'id',
      title: $t('erp.saleOrderItems.field.id'),
      minWidth: 120,
    },
    /** 出库状态 */
    {
      field: 'outStatus',
      title: $t('erp.saleOrderItems.field.outStatus'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_OUT_STATUS },
      },
    },
    /** 退货状态 */
    {
      field: 'returnStatus',
      title: $t('erp.saleOrderItems.field.returnStatus'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_SALE_ORDER_ITEMS_RETURN_STATUS },
      },
    },
    /** 销售出库数量 */
    {
      field: 'outCount',
      title: $t('erp.saleOrderItems.field.outCount'),
      minWidth: 120,
      sortable: true,
    },
    /** 销售退货数量 */
    {
      field: 'returnCount',
      title: $t('erp.saleOrderItems.field.returnCount'),
      minWidth: 120,
      sortable: true,
    },
    /** CRM 合同号 */
    {
      field: 'crmContractNo',
      title: $t('erp.saleOrderItems.field.crmContractNo'),
      minWidth: 160,
    },
    /** 销售订单号 */
    {
      field: 'orderNo',
      title: $t('erp.saleOrderItems.field.orderNo'),
      minWidth: 180,
    },
    /** 产品名称 */
    {
      field: 'productName',
      title: $t('erp.saleOrderItems.field.productName'),
      minWidth: 160,
    },
    /** 产品条码 */
    {
      field: 'productBarCode',
      title: $t('erp.saleOrderItems.field.productBarCode'),
      minWidth: 140,
    },
    /** 产品单位名称 */
    {
      field: 'productUnitName',
      title: $t('erp.saleOrderItems.field.productUnitName'),
      minWidth: 120,
    },
    /** 数量 */
    {
      field: 'count',
      title: $t('erp.saleOrderItems.field.count'),
      minWidth: 120,
      sortable: true,
      fixed: 'right',
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('erp.saleOrderItems.field.remark'),
      minWidth: 120,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.saleOrderItems.field.createTime'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatDateTime',
    },
    {
      title: $t('common.operation'),
      width: 200,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}
