import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinancePayableApi } from '#/api/erp/finance/payable';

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
    /** 应付单号 */
    {
      fieldName: 'no',
      label: $t('erp.financePayable.field.no'),
      rules: 'required',
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.no'),
        ]),
      },
    },
    /** 付款单号 */
    {
      fieldName: 'paymentId',
      label: $t('erp.financePayable.field.paymentId'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.paymentId'),
        ]),
      },
    },
    /** 供应商编号 */
    {
      fieldName: 'supplierId',
      label: $t('erp.financePayable.field.supplierId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.supplierId'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: [],
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.bizType'),
        ]),
      },
    },
    /** 业务编号 */
    {
      fieldName: 'bizId',
      label: $t('erp.financePayable.field.bizId'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.bizId'),
        ]),
      },
    },
    /** 应付类型 */
    {
      fieldName: 'type',
      label: $t('erp.financePayable.field.type'),
      rules: 'required',
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.ERP_FINANCE_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.type'),
        ]),
      },
    },
    /** 应付总额 */
    {
      fieldName: 'totalPrice',
      label: $t('erp.financePayable.field.totalPrice'),
      rules: 'required',
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.totalPrice'),
        ]),
      },
    },
    /** 附件 */
    {
      fieldName: 'fileUrl',
      label: $t('erp.financePayable.field.fileUrl'),
      component: 'FileUpload',
      componentProps: {
        moduleType: 'erp',
      },
    },
    /** 备注 */
    {
      fieldName: 'remark',
      label: $t('erp.financePayable.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.remark'),
        ]),
      },
    },
  ];
}

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    /** 应付单号 */
    {
      fieldName: 'no',
      label: $t('erp.financePayable.field.no'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.no'),
        ]),
      },
    },
    /** 付款单号 */
    {
      fieldName: 'paymentId',
      label: $t('erp.financePayable.field.paymentId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.paymentId'),
        ]),
      },
    },
    /** 是否核销 */
    {
      fieldName: 'isVerification',
      label: $t('erp.financePayable.field.isVerification'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_WHETHER, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.isVerification'),
        ]),
      },
    },
    /** 审批状态 */
    {
      fieldName: 'status',
      label: $t('erp.financePayable.field.status'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.COMMON_AUDIT_STATUS, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.status'),
        ]),
      },
    },
    /** 供应商编号 */
    {
      fieldName: 'supplierId',
      label: $t('erp.financePayable.field.supplierId'),
      component: 'InputNumber',
      componentProps: {
        allowClear: true,
        min: 0,
        controlsPosition: 'right',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.supplierId'),
        ]),
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: [],
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.bizType'),
        ]),
      },
    },
    /** 业务单号 */
    {
      fieldName: 'bizNo',
      label: $t('erp.financePayable.field.bizNo'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.bizNo'),
        ]),
      },
    },
    /** 应付类型 */
    {
      fieldName: 'type',
      label: $t('erp.financePayable.field.type'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(DICT_TYPE.ERP_FINANCE_TYPE, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.type'),
        ]),
      },
    },
    /** 创建时间 */
    {
      fieldName: 'createTime',
      label: $t('erp.financePayable.field.createTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions<FinancePayableApi.FinancePayable>['columns'] {
  return [
    { type: 'checkbox', width: 40 },
    /** 编号 */
    {
      field: 'id',
      title: $t('erp.financePayable.field.id'),
      minWidth: 120,
    },
    /** 应付单号 */
    {
      field: 'no',
      title: $t('erp.financePayable.field.no'),
      minWidth: 120,
    },
    /** 付款单号 */
    {
      field: 'paymentId',
      title: $t('erp.financePayable.field.paymentId'),
      minWidth: 120,
    },
    /** 是否核销 */
    {
      field: 'isVerification',
      title: $t('erp.financePayable.field.isVerification'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_WHETHER },
      },
    },
    /** 审批状态 */
    {
      field: 'status',
      title: $t('erp.financePayable.field.status'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    /** 供应商编号 */
    {
      field: 'supplierId',
      title: $t('erp.financePayable.field.supplierId'),
      minWidth: 120,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('erp.financePayable.field.bizType'),
      minWidth: 120,
    },
    /** 业务编号 */
    {
      field: 'bizId',
      title: $t('erp.financePayable.field.bizId'),
      minWidth: 120,
    },
    /** 业务单号 */
    {
      field: 'bizNo',
      title: $t('erp.financePayable.field.bizNo'),
      minWidth: 120,
    },
    /** 应付类型 */
    {
      field: 'type',
      title: $t('erp.financePayable.field.type'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    /** 应付总额 */
    {
      field: 'totalPrice',
      title: $t('erp.financePayable.field.totalPrice'),
      minWidth: 120,
      sortable: true,
    },
    /** 附件 */
    {
      field: 'fileUrl',
      title: $t('erp.financePayable.field.fileUrl'),
      minWidth: 120,
      cellRender: {
        name: 'CellFilePreview',
      },
    },
    /** 备注 */
    {
      field: 'remark',
      title: $t('erp.financePayable.field.remark'),
      minWidth: 120,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.financePayable.field.createTime'),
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
