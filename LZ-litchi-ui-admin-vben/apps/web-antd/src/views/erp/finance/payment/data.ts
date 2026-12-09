import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';

import { erpPriceInputFormatter } from '@vben/utils';

import { getAccountSimplePage } from '#/api/erp/finance/account';
import { getSupplierSimplePage } from '#/api/erp/purchase/supplier';
import { getSimpleUserPage } from '#/api/system/user';
import { $t } from '#/locales';
import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';

/** 结算账户选择器的组件属性 */
function useAccountSelectProps() {
  return {
    api: (params: any) => getAccountSimplePage(params),
    resultField: 'list',
    labelField: 'name',
    valueField: 'id',
    keywordField: 'name',
    allowClear: true,
    placeholder: $t('ui.placeholder.select', [
      $t('erp.payment.field.accountIdName'),
    ]),
  };
}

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
      $t('erp.payment.field.supplierIdName'),
    ]),
  };
}

/** 人员选择器的组件属性 */
function useUserSelectProps(placeholder: string) {
  return {
    api: (params: any) => getSimpleUserPage(params),
    resultField: 'list',
    labelField: 'nickname',
    valueField: 'id',
    keywordField: 'nickname',
    allowClear: true,
    placeholder,
  };
}

/** 表单的配置项 */
export function useFormSchema(formType: string): VbenFormSchema[] {
  return [
    {
      fieldName: 'id',
      component: 'Input',
      dependencies: {
        triggerFields: [''],
        show: () => false,
      },
    },
    {
      fieldName: 'no',
      label: $t('erp.payment.field.no'),
      component: 'Input',
      componentProps: {
        disabled: true,
      },
    },
    {
      fieldName: 'paymentTime',
      label: $t('erp.payment.field.paymentTime'),
      component: 'DatePicker',
      componentProps: {
        disabled: formType === 'detail',
        placeholder: $t('ui.placeholder.date', [
          $t('erp.payment.field.paymentTime'),
        ]),
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
      rules: 'required',
    },
    {
      fieldName: 'supplierId',
      label: $t('erp.payment.field.supplierIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useSupplierSelectProps(),
        disabled: formType === 'detail',
      },
    },
    {
      fieldName: 'financeUserId',
      label: $t('erp.payment.field.financeUserIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [
            $t('erp.payment.field.financeUserIdName'),
          ]),
        ),
      },
    },
    {
      fieldName: 'remark',
      label: $t('erp.payment.field.remark'),
      component: 'Textarea',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.payment.field.remark'),
        ]),
        autoSize: { minRows: 1, maxRows: 1 },
        disabled: formType === 'detail',
      },
      formItemClass: 'col-span-2',
    },
    {
      fieldName: 'fileUrl',
      label: $t('erp.payment.field.fileUrl'),
      component: 'FileUpload',
      componentProps: {
        maxNumber: 1,
        maxSize: 10,
        accept: [
          'pdf',
          'doc',
          'docx',
          'xls',
          'xlsx',
          'txt',
          'jpg',
          'jpeg',
          'png',
        ],
        showDescription: formType !== 'detail',
        disabled: formType === 'detail',
      },
      formItemClass: 'col-span-3',
    },
    {
      fieldName: 'payables',
      label: $t('erp.payment.field.payables'),
      component: 'Input',
      formItemClass: 'col-span-3',
    },
    {
      fieldName: 'accountId',
      label: $t('erp.payment.field.accountIdName'),
      component: 'SearchSelect',
      componentProps: useAccountSelectProps(),
    },
    {
      fieldName: 'totalPrice',
      label: $t('erp.payment.field.totalPrice'),
      component: 'InputNumber',
      componentProps: {
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
    },
    {
      fieldName: 'discountPrice',
      label: $t('erp.payment.field.discountPrice'),
      component: 'InputNumber',
      rules: 'required',
      componentProps: {
        disabled: formType === 'detail',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.payment.field.discountPrice'),
        ]),
        precision: 2,
      },
      defaultValue: 0,
    },
    {
      fieldName: 'paymentPrice',
      label: $t('erp.payment.field.paymentPrice'),
      component: 'InputNumber',
      componentProps: {
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
      dependencies: {
        triggerFields: ['totalPrice', 'discountPrice'],
        componentProps: (values) => {
          const totalPrice = values.totalPrice || 0;
          const discountPrice = values.discountPrice || 0;
          values.paymentPrice = totalPrice - discountPrice;
          return {};
        },
      },
    },
  ];
}

/** 表单的明细表格列（应付单） */
export function useFormItemColumns(
  disabled: boolean,
): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'seq',
      title: $t('erp.payment.field.seq'),
      minWidth: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.payment.field.payableNo'),
      minWidth: 180,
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
      field: 'bizTotalPrice',
      title: $t('erp.payment.message.totalPayablePrice'),
      minWidth: 110,
      formatter: 'formatAmount2',
    },
    {
      field: 'actualPrice',
      title: $t('erp.payment.message.actualPayablePrice'),
      minWidth: 110,
      formatter: 'formatAmount2',
    },
    {
      field: 'totalPrice',
      title: $t('erp.payment.message.shouldPayPrice'),
      minWidth: 100,
      fixed: 'right',
      slots: { default: 'totalPrice' },
    },
    {
      field: 'remark',
      title: $t('erp.payment.field.remark'),
      minWidth: 150,
      slots: { default: 'remark' },
    },
    {
      field: 'verificationRemark',
      title: $t('erp.payment.field.verificationRemark'),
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

/** 列表的搜索表单 */
export function useGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'no',
      label: $t('erp.payment.field.no'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [$t('erp.payment.field.no')]),
        allowClear: true,
      },
    },
    {
      fieldName: 'paymentTime',
      label: $t('erp.payment.field.paymentTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
    {
      fieldName: 'supplierId',
      label: $t('erp.payment.field.supplierIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useSupplierSelectProps(),
      },
    },
    {
      fieldName: 'creator',
      label: $t('erp.payment.field.creatorName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [$t('erp.payment.field.creatorName')]),
        ),
      },
    },
    {
      fieldName: 'financeUserId',
      label: $t('erp.payment.field.financeUserIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [
            $t('erp.payment.field.financeUserIdName'),
          ]),
        ),
      },
    },
    {
      fieldName: 'accountId',
      label: $t('erp.payment.field.accountIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useAccountSelectProps(),
      },
    },
    {
      fieldName: 'status',
      label: $t('erp.payment.field.status'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.COMMON_AUDIT_STATUS, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.payment.field.status'),
        ]),
        allowClear: true,
      },
    },
    {
      fieldName: 'remark',
      label: $t('erp.payment.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.payment.field.remark'),
        ]),
        allowClear: true,
      },
    },
    {
      fieldName: 'bizNo',
      label: $t('erp.payment.field.bizNo'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.payment.field.bizNo'),
        ]),
        allowClear: true,
      },
    },
  ];
}

/** 列表的字段 */
export function useGridColumns(): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'checkbox',
      width: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.payment.field.no'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'supplierName',
      title: $t('erp.payment.field.supplierIdName'),
      minWidth: 120,
    },
    {
      field: 'paymentTime',
      title: $t('erp.payment.field.paymentTime'),
      width: 160,
      formatter: 'formatDate',
    },
    {
      field: 'creatorName',
      title: $t('erp.payment.field.creatorName'),
      minWidth: 120,
    },
    {
      field: 'financeUserName',
      title: $t('erp.payment.field.financeUserIdName'),
      minWidth: 120,
    },
    {
      field: 'accountName',
      title: $t('erp.payment.field.accountIdName'),
      minWidth: 120,
    },
    {
      field: 'totalPrice',
      title: $t('erp.payment.field.totalPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'discountPrice',
      title: $t('erp.payment.field.discountPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'paymentPrice',
      title: $t('erp.payment.field.paymentPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'status',
      title: $t('erp.payment.field.status'),
      minWidth: 90,
      fixed: 'right',
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
    {
      title: $t('common.operation'),
      width: 260,
      fixed: 'right',
      slots: { default: 'actions' },
    },
  ];
}

/** 应付单选择表单的配置项 */
/**
 * 应付单选择列表的搜索表单
 *
 * <p>说明：供应商已由付款单表单确定，此处不再提供供应商搜索条件。
 */
export function usePayableGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'no',
      label: $t('erp.payment.field.payableNo'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.payment.field.payableNo'),
        ]),
        allowClear: true,
      },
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
      title: $t('erp.payment.field.payableNo'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'supplierName',
      title: $t('erp.payment.field.supplierIdName'),
      minWidth: 120,
    },
    {
      field: 'bizNo',
      title: $t('erp.financePayable.field.bizNo'),
      minWidth: 160,
    },
    {
      field: 'paymentPrice',
      title: $t('erp.payment.message.totalPayablePrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'actualPrice',
      title: $t('erp.payment.message.actualPayablePrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'type',
      title: $t('erp.payment.field.payableType'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    {
      field: 'status',
      title: $t('erp.payment.field.status'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
  ];
}
