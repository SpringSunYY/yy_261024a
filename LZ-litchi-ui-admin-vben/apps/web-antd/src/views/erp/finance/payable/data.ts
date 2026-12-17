import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinancePayableApi } from '#/api/erp/finance/payable';

import { $t } from '@vben/locales';

import { getSupplierSimplePage } from '#/api/erp/purchase/supplier';
import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';

/** 供应商选择器的组件属性 */
function useSupplierSelectProps() {
  return {
    api: (params: any) => getSupplierSimplePage(params),
    resultField: 'list',
    labelField: 'name',
    valueField: 'id',
    keywordField: 'name',
    allowClear: true,
    placeholder: $t('ui.placeholder.select', [
      $t('erp.financePayable.field.supplierId'),
    ]),
  };
}

/**
 * 新增/修改的表单
 *
 * @param quickCreate 是否为「快捷新增」模式
 *   快捷新增时，业务单据与往来单位、金额均已由业务单据带出，
 *   只有「应付类型」与「本次付款」允许用户填写。
 */
export function useFormSchema(
  quickCreate = false,
  maxPaymentPrice = 1_000_000_000,
): VbenFormSchema[] {
  return [
    {
      fieldName: 'id',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    /** 应付单号：系统自动生成，只读 */
    {
      fieldName: 'no',
      label: $t('erp.financePayable.field.no'),
      component: 'Input',
      componentProps: {
        disabled: true,
        placeholder: $t('ui.placeholder.autoGenerate'),
      },
    },
    /** 付款单号：由付款单核销时回填，只读 */
    {
      fieldName: 'paymentId',
      label: $t('erp.financePayable.field.paymentId'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        disabled: true,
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
      component: 'SearchSelect',
      componentProps: {
        ...useSupplierSelectProps(),
        // 快捷新增时，供应商已由业务单据确定，不可修改
        disabled: quickCreate,
      },
    },
    /** 业务类型：不填表示尚未绑定业务单据 */
    {
      fieldName: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE,
          'number',
        ),
        // 快捷新增时，业务单据已确定，业务类型固定不可修改
        disabled: quickCreate,
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.bizType'),
        ]),
      },
    },
    /** 业务编号：选中业务单据后自动带出，隐藏 */
    {
      fieldName: 'bizId',
      label: $t('erp.financePayable.field.bizId'),
      component: 'InputNumber',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    /** 业务单号：通过弹窗表格选择业务单据 */
    {
      fieldName: 'bizNo',
      label: $t('erp.financePayable.field.bizNo'),
      component: 'Input',
      componentProps: {
        readonly: true,
        placeholder: $t('erp.financePayable.message.selectBizDoc'),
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
    /** 应付金额（用户填写；快捷新增时来自业务单据，不可修改） */
    {
      fieldName: 'paymentPrice',
      label: $t('erp.financePayable.field.paymentPrice'),
      rules: 'required',
      component: 'InputNumber',
      defaultValue: 0,
      componentProps: {
        min: 0,
        max: maxPaymentPrice,
        controlsPosition: 'right',
        precision: 2,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financePayable.field.paymentPrice'),
        ]),
      },
      help: $t('erp.financePayable.message.paymentPriceTip'),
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
      component: 'SearchSelect',
      componentProps: {
        ...useSupplierSelectProps(),
        allowClear: true,
      },
    },
    /** 业务类型 */
    {
      fieldName: 'bizType',
      label: $t('erp.financePayable.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE,
          'number',
        ),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financePayable.field.bizType'),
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
      minWidth: 160,
      fixed: 'left',
    },
    /** 供应商名称*/
    {
      field: 'supplierName',
      title: $t('erp.financePayable.field.supplierName'),
      minWidth: 140,
    },
    /** 付款单号 */
    {
      field: 'paymentNo',
      title: $t('erp.financePayable.field.paymentNo'),
      minWidth: 160,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('erp.financePayable.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE },
      },
    },
    /** 业务单号 */
    {
      field: 'bizNo',
      title: $t('erp.financePayable.field.bizNo'),
      minWidth: 160,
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
    /** 应付金额 */
    {
      field: 'paymentPrice',
      title: $t('erp.financePayable.field.paymentPrice'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatToYuan',
    },
    /** 实际应付金额（应付金额 - 已抵扣定金） */
    {
      field: 'actualPrice',
      title: $t('erp.financePayable.field.actualPrice'),
      minWidth: 120,
      formatter: 'formatToYuan',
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
    /** 实际应付金额说明（系统自动生成） */
    {
      field: 'actualPriceRemark',
      title: $t('erp.financePayable.field.actualPriceRemark'),
      minWidth: 180,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.financePayable.field.createTime'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatDateTime',
    },
    /** 是否绑定付款单 */
    {
      field: 'isBind',
      title: $t('erp.financePayable.field.isBind'),
      minWidth: 120,
      fixed: 'right',
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_WHETHER },
      },
    },
    /** 是否核销 */
    {
      field: 'isVerification',
      title: $t('erp.financePayable.field.isVerification'),
      minWidth: 120,
      fixed: 'right',
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_WHETHER },
      },
    },
    /** 审批状态*/
    {
      field: 'status',
      title: $t('erp.financePayable.field.status'),
      minWidth: 120,
      fixed: 'right',
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    {
      title: $t('common.operation'),
      width: 200,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}

/** 应付单选择列表的字段 */
export function usePayableGridColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'checkbox',
      width: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.financePayable.field.no'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'supplierName',
      title: $t('erp.financePayable.field.supplierName'),
      minWidth: 120,
    },
    {
      field: 'bizType',
      title: $t('erp.financePayable.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_PAYABLE_BIZ_TYPE },
      },
    },
    {
      field: 'bizNo',
      title: $t('erp.financePayable.field.bizNo'),
      minWidth: 160,
    },
    {
      field: 'paymentPrice',
      title: $t('erp.financePayable.field.paymentPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'actualPrice',
      title: $t('erp.financePayable.field.actualPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'type',
      title: $t('erp.financePayable.field.type'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    {
      field: 'status',
      title: $t('erp.financePayable.field.status'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    {
      field: 'actualPriceRemark',
      title: $t('erp.financePayable.field.actualPriceRemark'),
      minWidth: 180,
    },
  ];
}
