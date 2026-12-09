import type { VbenFormSchema } from '#/adapter/form';
import type { VxeTableGridOptions } from '#/adapter/vxe-table';

import { erpPriceInputFormatter } from '@vben/utils';

import { getCustomerSimplePage } from '#/api/crm/customer';
import { getAccountSimplePage } from '#/api/erp/finance/account';
import { getSimpleUserPage } from '#/api/system/user';
import { $t } from '#/locales';
import { DICT_TYPE, getDictOptions, getRangePickerDefaultProps } from '#/utils';
import { customerOptionRender } from '#/views/crm/customer/data';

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
      $t('erp.receipt.field.accountIdName'),
    ]),
  };
}

/** 客户选择器的组件属性 */
function useCustomerSelectProps() {
  return {
    api: (params: any) => getCustomerSimplePage(params),
    resultField: 'list',
    labelField: 'name',
    valueField: 'id',
    keywordField: 'name',
    allowClear: true,
    optionRender: customerOptionRender,
    placeholder: $t('ui.placeholder.select', [
      $t('erp.receipt.field.customerIdName'),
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
      label: $t('erp.receipt.field.no'),
      component: 'Input',
      componentProps: {
        disabled: true,
      },
    },
    {
      fieldName: 'receiptTime',
      label: $t('erp.receipt.field.receiptTime'),
      component: 'DatePicker',
      componentProps: {
        disabled: formType === 'detail',
        placeholder: $t('ui.placeholder.date', [
          $t('erp.receipt.field.receiptTime'),
        ]),
        showTime: true,
        format: 'YYYY-MM-DD HH:mm:ss',
        valueFormat: 'x',
      },
      rules: 'required',
    },
    {
      fieldName: 'customerId',
      label: $t('erp.receipt.field.customerIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useCustomerSelectProps(),
        disabled: formType === 'detail',
      },
    },
    {
      fieldName: 'financeUserId',
      label: $t('erp.receipt.field.financeUserIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [
            $t('erp.receipt.field.financeUserIdName'),
          ]),
        ),
      },
    },
    {
      fieldName: 'remark',
      label: $t('erp.receipt.field.remark'),
      component: 'Textarea',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.receipt.field.remark'),
        ]),
        autoSize: { minRows: 1, maxRows: 1 },
        disabled: formType === 'detail',
      },
      formItemClass: 'col-span-2',
    },
    {
      fieldName: 'fileUrl',
      label: $t('erp.receipt.field.fileUrl'),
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
      fieldName: 'receivables',
      label: $t('erp.receipt.field.receivables'),
      component: 'Input',
      formItemClass: 'col-span-3',
    },
    {
      fieldName: 'accountId',
      label: $t('erp.receipt.field.accountIdName'),
      component: 'SearchSelect',
      componentProps: useAccountSelectProps(),
    },
    {
      fieldName: 'totalPrice',
      label: $t('erp.receipt.field.totalPrice'),
      component: 'InputNumber',
      componentProps: {
        precision: 2,
        formatter: erpPriceInputFormatter,
        disabled: true,
      },
    },
    {
      fieldName: 'discountPrice',
      label: $t('erp.receipt.field.discountPrice'),
      component: 'InputNumber',
      rules: 'required',
      componentProps: {
        disabled: formType === 'detail',
        placeholder: $t('ui.placeholder.input', [
          $t('erp.receipt.field.discountPrice'),
        ]),
        precision: 2,
      },
      defaultValue: 0,
    },
    {
      fieldName: 'receiptPrice',
      label: $t('erp.receipt.field.receiptPrice'),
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
          values.receiptPrice = totalPrice - discountPrice;
          return {};
        },
      },
    },
  ];
}

/** 表单的明细表格列（应收单） */
export function useFormItemColumns(
  disabled: boolean,
): VxeTableGridOptions['columns'] {
  return [
    {
      type: 'seq',
      title: $t('erp.receipt.field.seq'),
      minWidth: 50,
      fixed: 'left',
    },
    {
      field: 'no',
      title: $t('erp.receipt.field.receivableNo'),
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
      formatter: 'formatAmount2',
    },
    {
      field: 'actualPrice',
      title: $t('erp.financeReceivable.field.actualPrice'),
      minWidth: 110,
      formatter: 'formatAmount2',
    },
    {
      field: 'remark',
      title: $t('erp.receipt.field.remark'),
      minWidth: 150,
      slots: { default: 'remark' },
    },
    {
      field: 'verificationRemark',
      title: $t('erp.receipt.field.verificationRemark'),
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
      label: $t('erp.receipt.field.no'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [$t('erp.receipt.field.no')]),
        allowClear: true,
      },
    },
    {
      fieldName: 'receiptTime',
      label: $t('erp.receipt.field.receiptTime'),
      component: 'RangePicker',
      componentProps: {
        ...getRangePickerDefaultProps(),
        allowClear: true,
      },
    },
    {
      fieldName: 'customerId',
      label: $t('erp.receipt.field.customerIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useCustomerSelectProps(),
      },
    },
    {
      fieldName: 'creator',
      label: $t('erp.receipt.field.creatorName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [$t('erp.receipt.field.creatorName')]),
        ),
      },
    },
    {
      fieldName: 'financeUserId',
      label: $t('erp.receipt.field.financeUserIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useUserSelectProps(
          $t('ui.placeholder.select', [
            $t('erp.receipt.field.financeUserIdName'),
          ]),
        ),
      },
    },
    {
      fieldName: 'accountId',
      label: $t('erp.receipt.field.accountIdName'),
      component: 'SearchSelect',
      componentProps: {
        ...useAccountSelectProps(),
      },
    },
    {
      fieldName: 'status',
      label: $t('erp.receipt.field.status'),
      component: 'I18nSelect',
      componentProps: {
        options: getDictOptions(DICT_TYPE.COMMON_AUDIT_STATUS, 'number'),
        placeholder: $t('ui.placeholder.select', [
          $t('erp.receipt.field.status'),
        ]),
        allowClear: true,
      },
    },
    {
      fieldName: 'remark',
      label: $t('erp.receipt.field.remark'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.receipt.field.remark'),
        ]),
        allowClear: true,
      },
    },
    {
      fieldName: 'bizNo',
      label: $t('erp.receipt.field.bizNo'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.receipt.field.bizNo'),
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
      title: $t('erp.receipt.field.no'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'customerName',
      title: $t('erp.receipt.field.customerIdName'),
      minWidth: 120,
    },
    {
      field: 'receiptTime',
      title: $t('erp.receipt.field.receiptTime'),
      width: 160,
      formatter: 'formatDate',
    },
    {
      field: 'creatorName',
      title: $t('erp.receipt.field.creatorName'),
      minWidth: 120,
    },
    {
      field: 'financeUserName',
      title: $t('erp.receipt.field.financeUserIdName'),
      minWidth: 120,
    },
    {
      field: 'accountName',
      title: $t('erp.receipt.field.accountIdName'),
      minWidth: 120,
    },
    {
      field: 'totalPrice',
      title: $t('erp.receipt.field.totalPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'discountPrice',
      title: $t('erp.receipt.field.discountPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'receiptPrice',
      title: $t('erp.receipt.field.receiptPrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'status',
      title: $t('erp.receipt.field.status'),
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

/** 应收单选择表单的配置项 */
/**
 * 应收单选择列表的搜索表单
 *
 * <p>说明：客户已由收款单表单确定，此处不再提供客户搜索条件。
 */
export function useReceivableGridFormSchema(): VbenFormSchema[] {
  return [
    {
      fieldName: 'no',
      label: $t('erp.receipt.field.receivableNo'),
      component: 'Input',
      componentProps: {
        placeholder: $t('ui.placeholder.input', [
          $t('erp.receipt.field.receivableNo'),
        ]),
        allowClear: true,
      },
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
      title: $t('erp.receipt.field.receivableNo'),
      width: 180,
      fixed: 'left',
    },
    {
      field: 'customerName',
      title: $t('erp.receipt.field.customerIdName'),
      minWidth: 120,
    },
    {
      field: 'bizNo',
      title: $t('erp.financeReceivable.field.bizNo'),
      minWidth: 160,
    },
    {
      field: 'receiptPrice',
      title: $t('erp.receipt.message.totalReceivablePrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'actualPrice',
      title: $t('erp.receipt.message.actualReceivablePrice'),
      formatter: 'formatAmount2',
      minWidth: 120,
    },
    {
      field: 'type',
      title: $t('erp.receipt.field.receivableType'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.ERP_FINANCE_TYPE },
      },
    },
    {
      field: 'status',
      title: $t('erp.receipt.field.status'),
      minWidth: 100,
      cellRender: {
        name: 'CellI18nDict',
        props: { type: DICT_TYPE.COMMON_AUDIT_STATUS },
      },
    },
  ];
}
