import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { SaleOrderItemsApi } from '#/api/erp/sale/oderItems';

import { $t } from '@vben/locales';

import { getRangePickerDefaultProps } from '#/utils';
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
      fieldName: 'status',
      label: $t('erp.oderItems.field.status'),
      rules: 'required',
      component: 'I18nRadioGroup',
      componentProps: {
        options: [],
        buttonStyle: 'solid',
        optionType: 'button',
      },
    },
    /** CRM 合同编号 */
    {
      fieldName: 'crmContractId',
      label: $t('erp.oderItems.field.crmContractId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.crmContractId'),
        ]),
      },
    },
    /** 销售订单编号 */
    {
      fieldName: 'orderId',
      label: $t('erp.oderItems.field.orderId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.orderId'),
        ]),
      },
    },
    /** 产品编号 */
    {
      fieldName: 'productId',
      label: $t('erp.oderItems.field.productId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.productId'),
        ]),
      },
    },
    /** 产品单位单位 */
    {
      fieldName: 'productUnitId',
      label: $t('erp.oderItems.field.productUnitId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.productUnitId'),
        ]),
      },
    },
    /** 数量 */
    {
      fieldName: 'count',
      label: $t('erp.oderItems.field.count'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [$t('erp.oderItems.field.count')]),
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.oderItems.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [$t('erp.oderItems.field.remark')]),
      },
    },
    /** 销售出库数量 */
    {
      fieldName: 'outCount',
      label: $t('erp.oderItems.field.outCount'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.outCount'),
        ]),
      },
    },
    /** 销售退货数量 */
    {
      fieldName: 'returnCount',
      label: $t('erp.oderItems.field.returnCount'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.returnCount'),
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
      fieldName: 'status',
      label: $t('erp.oderItems.field.status'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: [],
        placeholder: $t('ui.placeholder.select', [
          $t('erp.oderItems.field.status'),
        ]),
      },
    },
    /** CRM 合同编号 */
    {
      fieldName: 'crmContractId',
      label: $t('erp.oderItems.field.crmContractId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.oderItems.field.crmContractId'),
        ]),
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.oderItems.field.remark'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [$t('erp.oderItems.field.remark')]),
      },
    },
    /** 销售出库数量 */
    {
      fieldName: 'outCount',
      label: $t('erp.oderItems.field.outCount'),
      component: 'NumberRange',
    },
    /** 销售退货数量 */
    {
      fieldName: 'returnCount',
      label: $t('erp.oderItems.field.returnCount'),
      component: 'NumberRange',
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('erp.oderItems.field.createTime'),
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
    { type: 'checkbox', width: 40 },
    /** 编号 */
    {
      field: 'id',
      title: $t('erp.oderItems.field.id'),
      minWidth: 120,
    },
    /** 出库状态 */
    {
      field: 'status',
      title: $t('erp.oderItems.field.status'),
      minWidth: 120,
    },
    /** CRM 合同编号 */
    {
      field: 'crmContractId',
      title: $t('erp.oderItems.field.crmContractId'),
      minWidth: 120,
    },
    /** 销售订单编号 */
    {
      field: 'orderId',
      title: $t('erp.oderItems.field.orderId'),
      minWidth: 120,
    },
    /** 产品编号 */
    {
      field: 'productId',
      title: $t('erp.oderItems.field.productId'),
      minWidth: 120,
    },
    /** 产品单位单位 */
    {
      field: 'productUnitId',
      title: $t('erp.oderItems.field.productUnitId'),
      minWidth: 120,
    },
    /** 数量 */
    {
      field: 'count',
      title: $t('erp.oderItems.field.count'),
      minWidth: 120,
      sortable: true,
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('erp.oderItems.field.remark'),
      minWidth: 120,
    },
    /** 销售出库数量 */
    {
      field: 'outCount',
      title: $t('erp.oderItems.field.outCount'),
      minWidth: 120,
      sortable: true,
    },
    /** 销售退货数量 */
    {
      field: 'returnCount',
      title: $t('erp.oderItems.field.returnCount'),
      minWidth: 120,
      sortable: true,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.oderItems.field.createTime'),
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
