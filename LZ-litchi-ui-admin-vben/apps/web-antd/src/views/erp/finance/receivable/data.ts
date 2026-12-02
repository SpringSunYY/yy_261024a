import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { $t } from '@vben/locales';

import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';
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
    /** 应收单号 */
    {
      fieldName: 'no',
      label: $t('erp.financeReceivable.field.no'),
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.no'),
        ]),
      },
    },
    /** 收款单编号 */
    {
      fieldName: 'receiptId',
      label: $t('erp.financeReceivable.field.receiptId'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.receiptId'),
        ]),
      },
    },
    /** 客户编号 */
    {
      fieldName: 'customerId',
      label: $t('erp.financeReceivable.field.customerId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.customerId'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('erp.financeReceivable.field.bizType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: [],
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.bizType'),
        ]),
      },
    },
    /** 业务编号 */
    {
      fieldName: 'bizId',
      label: $t('erp.financeReceivable.field.bizId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.bizId'),
        ]),
      },
    },
    /** 来源 */
    {
      fieldName: 'sourceType',
      label: $t('erp.financeReceivable.field.sourceType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.ERP_FINANCE_SOURCE_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.sourceType'),
        ]),
      },
    },
    /** 收款类型 */
    {
      fieldName: 'type',
      label: $t('erp.financeReceivable.field.type'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.ERP_FINANCE_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.type'),
        ]),
      },
    },
    /** 应收总额 */
    {
      fieldName: 'totalPrice',
      label: $t('erp.financeReceivable.field.totalPrice'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.totalPrice'),
        ]),
      },
    },
    /** 附件 */
    {
      fieldName: 'fileUrl',
      label: $t('erp.financeReceivable.field.fileUrl'),
      component: 'FileUpload',
      componentProps: {
        moduleType: 'erp',
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.financeReceivable.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.remark'),
        ]),
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    /** 应收单号 */
    {
      fieldName: 'no',
      label: $t('erp.financeReceivable.field.no'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.no'),
        ]),
      },
    },
    /** 收款单编号 */
    {
      fieldName: 'receiptId',
      label: $t('erp.financeReceivable.field.receiptId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.receiptId'),
        ]),
      },
    },
    /** 是否核销 */
    {
      fieldName: 'isVerification',
      label: $t('erp.financeReceivable.field.isVerification'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_WHETHER, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.isVerification'),
        ]),
      },
    },
    /** 审批状态 */
    {
      fieldName: 'status',
      label: $t('erp.financeReceivable.field.status'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_AUDIT_STATUS, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.status'),
        ]),
      },
    },
    /** 客户编号 */
    {
      fieldName: 'customerId',
      label: $t('erp.financeReceivable.field.customerId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.customerId'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('erp.financeReceivable.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: [],
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.bizType'),
        ]),
      },
    },
    /** 收款类型 */
    {
      fieldName: 'type',
      label: $t('erp.financeReceivable.field.type'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.ERP_FINANCE_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.type'),
        ]),
      },
    },
    /** 应收总额 */
    {
      fieldName: 'totalPrice',
      label: $t('erp.financeReceivable.field.totalPrice'),
      component: 'NumberRange',
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('erp.financeReceivable.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<FinanceReceivableApi.FinanceReceivable>['columns'] {
  return [
    { type: 'checkbox', width: 40 },
    /** 编号 */
    {
      field: 'id',
      title: $t('erp.financeReceivable.field.id'),
      minWidth: 120,
    },
    /** 应收单号 */
    {
      field: 'no',
      title: $t('erp.financeReceivable.field.no'),
      minWidth: 120,
    },
    /** 收款单编号 */
    {
      field: 'receiptId',
      title: $t('erp.financeReceivable.field.receiptId'),
      minWidth: 120,
    },
    /** 是否核销 */
    {
      field: 'isVerification',
      title: $t('erp.financeReceivable.field.isVerification'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_WHETHER },
      },
    },
    /** 审批状态 */
    {
      field: 'status',
      title: $t('erp.financeReceivable.field.status'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    /** 客户编号 */
    {
      field: 'customerId',
      title: $t('erp.financeReceivable.field.customerId'),
      minWidth: 120,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('erp.financeReceivable.field.bizType'),
      minWidth: 120,
    },
    /** 业务编号 */
    {
      field: 'bizId',
      title: $t('erp.financeReceivable.field.bizId'),
      minWidth: 120,
    },
    /** 来源 */
    {
      field: 'sourceType',
      title: $t('erp.financeReceivable.field.sourceType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_SOURCE_TYPE },
      },
    },
    /** 收款类型 */
    {
      field: 'type',
      title: $t('erp.financeReceivable.field.type'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    /** 应收总额 */
    {
      field: 'totalPrice',
      title: $t('erp.financeReceivable.field.totalPrice'),
      minWidth: 120,
      sortable: true,
    },
    /** 附件 */
    {
      field: 'fileUrl',
      title: $t('erp.financeReceivable.field.fileUrl'),
      minWidth: 120,
      cellRender: {
        name: 'CellFilePreview',
      },
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('erp.financeReceivable.field.remark'),
      minWidth: 120,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.financeReceivable.field.createTime'),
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
