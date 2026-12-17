import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';
import type { FinanceReceivableApi } from '#/api/erp/finance/receivable';

import { $t } from '@vben/locales';

import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';
import { useCustomerSelectProps } from '#/views/crm/customer/data';

/** 新增/修改的表单 */
/**
 * 新增/修改的表单
 *
 * @param quickCreate 是否为「快捷新增」模式
 *   快捷新增时，业务单据与往来单位、金额均已由业务单据带出，
 *   只有「应收类型」与「本次收款」允许用户填写。
 */
export function useFormSchema(
  quickCreate = false,
  maxReceiptPrice = 1_000_000_000,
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
    /** 应收单号：系统自动生成，只读 */
    {
      fieldName: 'no',
      label: $t('erp.financeReceivable.field.no'),
      component: 'Input',
      componentProps: {
        disabled: true,
        placeholder: $t('ui.placeholder.autoGenerate'),
      },
    },
    /** 收款单编号：由收款单核销时回填，只读 */
    {
      fieldName: 'receiptId',
      label: $t('erp.financeReceivable.field.receiptId'),
      component: 'InputNumber',
      componentProps: {
        min: 0,
        controlsPosition: 'right',
        disabled: true,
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
      component: 'SearchSelect',
      componentProps: {
        ...useCustomerSelectProps(),
        // 快捷新增时，客户已由业务单据确定，不可修改
        disabled: quickCreate,
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.customerId'),
        ]),
      },
    },
    /** 业务类型：不填表示尚未绑定业务单据 */
    {
      fieldName: 'bizType',
      label: $t('erp.financeReceivable.field.bizType'),
      component: 'I18nSelect',
      componentProps: {
        allowClear: true,
        options: getDictOptions(
          DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE,
          'number',
        ),
        // 快捷新增时，业务单据已确定，业务类型固定不可修改
        disabled: quickCreate,
        placeholder: $t('ui.placeholder.select', [
          $t('erp.financeReceivable.field.bizType'),
        ]),
      },
    },
    /** 业务编号：选中业务单据后自动带出，隐藏 */
    {
      fieldName: 'bizId',
      label: $t('erp.financeReceivable.field.bizId'),
      component: 'InputNumber',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    /** 业务单号：通过弹窗表格选择业务单据 */
    {
      fieldName: 'bizNo',
      label: $t('erp.financeReceivable.field.bizNo'),
      component: 'Input',
      componentProps: {
        readonly: true,
        placeholder: $t('erp.financeReceivable.message.selectBizDoc'),
      },
    },
    /** 应收金额（用户填写；快捷新增时来自业务单据，不可修改） */
    {
      fieldName: 'receiptPrice',
      label: $t('erp.financeReceivable.field.receiptPrice'),
      rules: 'required',
      component: 'InputNumber',
      defaultValue: 0,
      componentProps: {
        min: 0,
        max: maxReceiptPrice,
        controlsPosition: 'right',
        precision: 2,
        // 快捷新增时金额来自业务单据，不可修改
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.receiptPrice'),
        ]),
      },
      help: $t('erp.financeReceivable.message.receiptPriceTip'),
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
    /** 业务单号 */
    {
      fieldName: 'bizNo',
      label: $t('erp.financeReceivable.field.bizNo'),
      component: 'Input',
      componentProps: {
        allowClear: true,
        placeholder: $t('ui.placeholder.input', [
          $t('erp.financeReceivable.field.bizNo'),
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
      component: 'SearchSelect',
      componentProps: {
        ...useCustomerSelectProps(),
        allowClear: true,
        placeholder: $t('ui.placeholder.select', [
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
        options: getDictOptions(
          DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE,
          'number',
        ),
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
    /** 实际应收金额 */
    {
      fieldName: 'actualPrice',
      label: $t('erp.financeReceivable.field.actualPrice'),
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
      minWidth: 160,
      fixed: 'left',
    },
    /** 客户名称 */
    {
      field: 'customerName',
      title: $t('erp.financeReceivable.field.customerName'),
      minWidth: 140,
    },
    /** 收款单号 */
    {
      field: 'receiptNo',
      title: $t('erp.financeReceivable.field.receiptNo'),
      minWidth: 160,
    },
    /** 业务类型 */
    {
      field: 'bizType',
      title: $t('erp.financeReceivable.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE },
      },
    },
    /** 业务单号 */
    {
      field: 'bizNo',
      title: $t('erp.financeReceivable.field.bizNo'),
      minWidth: 160,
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
    /** 应收金额 */
    {
      field: 'receiptPrice',
      title: $t('erp.financeReceivable.field.receiptPrice'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatToYuan',
    },
    /** 实际应收金额（应收金额 - 已抵扣定金） */
    {
      field: 'actualPrice',
      title: $t('erp.financeReceivable.actualPrice'),
      minWidth: 120,
      formatter: 'formatToYuan',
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
    /** 实际应收金额说明（系统自动生成） */
    {
      field: 'actualPriceRemark',
      title: $t('erp.financeReceivable.field.actualPriceRemark'),
      minWidth: 180,
    },
    /** 创建时间 */
    {
      field: 'createTime',
      title: $t('erp.financeReceivable.field.createTime'),
      minWidth: 120,
      sortable: true,
      formatter: 'formatDateTime',
    },
    /** 是否绑定收款单 */
    {
      field: 'isBind',
      title: $t('erp.financeReceivable.field.isBind'),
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
      title: $t('erp.financeReceivable.field.isVerification'),
      minWidth: 120,
      fixed: 'right',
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
      fixed: 'right',
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    {
      field: 'productPriceRemark',
      title: $t('erp.financeReceivable.field.productPriceRemark'),
      minWidth: 120,
    },
    {
      title: $t('common.operation'),
      width: 200,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}

/** 应收单选择列表的字段 */
export function useReceivableGridColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'checkbox',
      width: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.financeReceivable.field.no'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'bizType',
      title: $t('erp.financeReceivable.field.bizType'),
      minWidth: 80,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE },
      },
    },
    {
      field: 'customerName',
      title: $t('erp.financeReceivable.field.customerName'),
      minWidth: 120,
    },
    {
      field: 'bizNo',
      title: $t('erp.financeReceivable.field.bizNo'),
      minWidth: 160,
    },
    {
      field: 'receiptPrice',
      title: $t('erp.financeReceivable.field.receiptPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'actualPrice',
      title: $t('erp.financeReceivable.field.actualPrice'),
      formatter: 'formatToYuan',
      minWidth: 120,
    },
    {
      field: 'type',
      title: $t('erp.financeReceivable.field.type'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    {
      field: 'status',
      title: $t('erp.financeReceivable.field.status'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    {
      field: 'actualPriceRemark',
      title: $t('erp.financeReceivable.field.actualPriceRemark'),
      minWidth: 100,
    },
  ];
}

/** 表单的明细表格列（应收单） */
export function useFormReceivableItemColumns(
  disabled: boolean,
): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'seq',
      title: $t('erp.financeReceivable.field.seq'),
      minWidth: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.financeReceivable.field.no'),
      minWidth: 180,
    },
    {
      field: 'bizType',
      title: $t('erp.financeReceivable.field.bizType'),
      minWidth: 120,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_RECEIVABLE_BIZ_TYPE },
      },
    },
    {
      field: 'bizNo',
      title: $t('erp.financeReceivable.field.bizNo'),
      minWidth: 160,
    },
    {
      field: 'receiptPrice',
      title: $t('erp.financeReceivable.field.receiptPrice'),
      minWidth: 110,
      formatter: 'formatToYuan',
    },
    {
      field: 'actualPrice',
      title: $t('erp.financeReceivable.field.actualPrice'),
      minWidth: 110,
      formatter: 'formatToYuan',
    },
    {
      field: 'remark',
      title: $t('erp.financeReceivable.field.remark'),
      minWidth: 150,
      slots: { default: 'remark' },
    },
    {
      field: 'actualPriceRemark',
      title: $t('erp.financeReceivable.field.actualPriceRemark'),
      minWidth: 180,
    },
    {
      title: $t('common.operation'),
      width: 50,
      fixed: 'right',
      slots: { default: 'actions' },
      visible: !disabled,
    },
  ];
}
